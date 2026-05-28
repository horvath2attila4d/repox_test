/*
 * Copyright 2025 4DSOFT
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package android.template.core.network

import android.template.core.logging.error
import android.template.data.model.PaginatedResponse
import android.template.data.model.models.ApiErrorResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.CoroutineContext
import kotlin.math.pow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * A utility object for parsing API responses and mapping errors to `NetworkException`.
 */
@Suppress("MaxLineLength")
class ResponseParser private constructor(
    private val json: Json,
    private val config: Config,
) {
    /**
     * Configuration for `ResponseParser` including retry settings and timeouts.
     */
    data class Config(
        val retryableHttpCodes: Set<Int> = setOf(
            HttpStatusCode.REQUEST_TIMEOUT,
            HttpStatusCode.TOO_MANY_REQUESTS,
            HttpStatusCode.BAD_GATEWAY,
            HttpStatusCode.SERVICE_UNAVAILABLE,
            HttpStatusCode.GATEWAY_TIMEOUT,
        ),
        val defaultTimeout: Duration = 30.seconds,
        val maxRetries: Int = 3,
    )

    companion object {
        const val TAG = "ResponseParser"

        /**
         * Factory method to create an instance of `ResponseParser` with default or custom configuration.
         */
        fun create(
            json: Json = Json { ignoreUnknownKeys = true },
            config: Config = Config(),
        ): ResponseParser =
            ResponseParser(
                json = json,
                config = config,
            )
    }

    /**
     * Parses API responses, handles errors, and applies retries if configured.
     *
     * @param apiCall The API call to execute.
     * @param context Coroutine context (defaults to `Dispatchers.IO`).
     * @param retryPolicy Custom retry strategy (optional).
     */
    @Suppress("TooGenericExceptionCaught")
    suspend fun <T> parseResponse(
        apiCall: suspend () -> ApiSuccessResponse<T>,
        coroutineContext: CoroutineContext = Dispatchers.IO,
        retryPolicy: RetryPolicy? = null,
    ): ApiResponse<T> =
        withContext(coroutineContext) {
            try {
                retryPolicy?.let {
                    retry(it) { executeCall(apiCall) }
                } ?: executeCall(apiCall)
            } catch (e: Exception) {
                mapToApiResponse(e)
            }
        }

    @Suppress("TooGenericExceptionCaught")
    /**
     * Parses a paginated API response, handles errors, and applies retries if configured.
     *
     * @param apiCall The suspend function that executes the API call, returning a [PaginatedResponse].
     * @param context The coroutine context to run the operation in (default: [Dispatchers.IO]).
     * @param retryPolicy An optional retry policy to automatically retry transient failures.
     * @return An [ApiResponse] containing the paginated response data or an error.
     */
    suspend fun <T> parsePaginatedResponse(
        apiCall: suspend () -> ApiSuccessResponse<PaginatedResponse<T>>,
        coroutineContext: CoroutineContext = Dispatchers.IO,
        retryPolicy: RetryPolicy? = null,
    ): ApiResponse<PaginatedResponse<T>> =
        withContext(coroutineContext) {
            try {
                retryPolicy?.let {
                    retry(it) { executePaginatedCall(apiCall) }
                } ?: executePaginatedCall(apiCall)
            } catch (e: Exception) {
                mapToApiResponse(e)
            }
        }

    /**
     * Executes an API call that returns a paginated response.
     *
     * @param apiCall The suspend function that performs the API call, returning a [PaginatedResponse].
     * @return An [ApiResponse.Success] containing the paginated data from the API response.
     */
    private suspend fun <T> executePaginatedCall(apiCall: suspend () -> ApiSuccessResponse<PaginatedResponse<T>>): ApiResponse<PaginatedResponse<T>> {
        val response = apiCall()
        return ApiResponse.Success(
            status = response.status,
            message = response.message,
            data = response.data,
        )
    }

    /**
     * Executes the API call and wraps the response in `ApiResponse.Success`.
     */
    private suspend fun <T> executeCall(apiCall: suspend () -> ApiSuccessResponse<T>): ApiResponse<T> {
        val response = apiCall()
        return ApiResponse.Success(
            status = response.status,
            message = response.message,
            data = response.data,
        )
    }

    /**
     * Maps an exception to a structured `ApiResponse.Error`.
     */
    fun <T> mapToApiResponse(throwable: Throwable): ApiResponse<T> {
        val networkException = throwable.toNetworkException()
        return ApiResponse.Error(
            networkException,
        )
    }

    /**
     * Retry mechanism using exponential backoff.
     */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun <T> retry(
        policy: RetryPolicy,
        block: suspend () -> T,
    ): T {
        var lastException: Exception? = null
        repeat(policy.maxAttempts) { attempt ->
            try {
                return block()
            } catch (e: Exception) {
                lastException = e
                if (!shouldRetry(e, attempt, policy)) throw e
                delay(policy.getBackoffDelay(attempt))
            }
        }
        throw lastException ?: error("Retry failed")
    }

    /**
     * Determines if an exception should trigger a retry.
     */
    private fun shouldRetry(
        exception: Exception,
        attempt: Int,
        policy: RetryPolicy,
    ): Boolean =
        when {
            attempt >= policy.maxAttempts -> false
            exception is NetworkException -> exception.retryable
            exception is HttpException -> exception.code() in config.retryableHttpCodes
            else -> false
        }

    /**
     * Parses an error response body into a structured `ApiErrorResponse`.
     */
    @Suppress("TooGenericExceptionCaught")
    private fun parseErrorBody(errorBody: String?): ApiErrorResponse? =
        errorBody?.let { body ->
            try {
                json.decodeFromString<ApiErrorResponse>(body)
            } catch (e: Exception) {
                Timber.error(
                    tag = ResponseParser.TAG,
                    message = "Failed to parse API error response ${e.message}",
                    throwable = e,
                )
                null
            }
        }

    /**
     * Extension function to convert `HttpException` into `NetworkException`.
     */
    private fun Throwable.toNetworkException(): NetworkException =
        when (this) {
            is HttpException -> {
                val code = code()
                val errorBody = response()?.errorBody()?.string()
                val parsedError = parseErrorBody(errorBody)

                when (code) {
                    in HttpStatusCode.CLIENT_ERROR -> NetworkException.ClientException(code = code, apiErrorResponse = parsedError)
                    in HttpStatusCode.SERVER_ERROR -> NetworkException.ApiException(code = code, apiErrorResponse = parsedError)
                    else -> NetworkException.HttpException(code = code, apiErrorResponse = parsedError)
                }
            }
            is SocketTimeoutException -> NetworkException.Timeout()
            is IOException -> NetworkException.ConnectionException(this)
            else -> NetworkException.UnknownError(this)
        }
}

/**
 * Defines retry behavior including exponential backoff.
 */
data class RetryPolicy(
    val maxAttempts: Int,
    val initialDelay: Duration = 1.seconds,
    val maxDelay: Duration = 30.seconds,
    val multiplier: Double = 2.0,
) {
    fun getBackoffDelay(attempt: Int): Duration {
        val delay = initialDelay * multiplier.pow(attempt)
        return minOf(delay, maxDelay)
    }
}
