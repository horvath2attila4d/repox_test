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

import android.template.data.model.models.ApiErrorResponse

/**
 * Represents different types of network-related exceptions that can occur.
 * Provides a `retryable` property to indicate if the operation can be retried.
 */
sealed class NetworkException(
    override val message: String?,
    override val cause: Throwable? = null,
    val info: String? = null,
    val retryable: Boolean = false,
    val apiError: ApiErrorResponse? = null,
) : Exception(message, cause) {
    /**
     * Represents an HTTP error with additional metadata like HTTP status code, error details, URL, and method.
     * Retryable for server-side errors (5xx).
     */
    data class HttpException(
        val code: Int,
        val url: String? = null,
        val method: String? = null,
        val apiErrorResponse: ApiErrorResponse? = null,
        override val message: String? = apiErrorResponse?.message ?: "error.http",
    ) : NetworkException(
            message = message,
            info = "$code $method $url",
            retryable = code in HttpStatusCode.SERVER_ERROR,
            apiError = apiErrorResponse,
        )

    /**
     * Represents an error indicating that the network is unavailable.
     * This type of error is retryable as it might succeed once the network is restored.
     */
    data class ConnectionException(
        override val cause: Throwable,
        override val message: String? = "error.network",
    ) : NetworkException(
            message = message,
            cause = cause,
            retryable = true,
        )

    /**
     * Represents server-side errors (e.g., API-defined server errors).
     * Retryable by default.
     */
    data class ApiException(
        val code: Int,
        val apiErrorResponse: ApiErrorResponse? = null,
        override val message: String? = apiErrorResponse?.message ?: "error.server",
    ) : NetworkException(
            message = message,
            info = "$code",
            retryable = true,
            apiError = apiErrorResponse,
        )

    /**
     * Represents client-side errors (e.g., validation errors or bad requests).
     * These errors are not retryable as the issue is on the client-side.
     */
    data class ClientException(
        val code: Int,
        val apiErrorResponse: ApiErrorResponse? = null,
        override val message: String? = apiErrorResponse?.message ?: "error.client",
    ) : NetworkException(
            message = message,
            info = "$code",
            retryable = false,
            apiError = apiErrorResponse,
        )

    /**
     * Represents errors that occur during response parsing (e.g., invalid JSON structure).
     * These errors are not retryable as the response itself is malformed.
     */
    data class ParseException(
        override val cause: Throwable,
        override val message: String? = "error.parse",
    ) : NetworkException(
            message = message,
            cause = cause,
            retryable = false,
        )

    /**
     * Represents a timeout error, which is retryable as the issue might be temporary.
     */
    data class Timeout(
        override val message: String? = "error.timeout",
    ) : NetworkException(
            message = message,
            retryable = true,
        )

    /**
     * Represents an unknown or unexpected error.
     * Not retryable by default as the cause is unclear.
     */
    data class UnknownError(
        override val cause: Throwable,
        override val message: String? = "error.unknown",
    ) : NetworkException(
            message = message,
            cause = cause,
            retryable = false,
        )
}

/**
 * Returns an error code based on the type of `NetworkException`.
 *
 * @param exception The `NetworkException` to retrieve the error code from.
 * @return An integer error code specific to the exception type.
 */
fun NetworkException.getErrorCode(): Int =
    when (this) {
        is NetworkException.HttpException -> this.code
        is NetworkException.ApiException -> this.code
        is NetworkException.ClientException -> this.code
        is NetworkException.ConnectionException -> HttpStatusCode.AppErrorCodes.NETWORK_ERROR
        is NetworkException.ParseException -> HttpStatusCode.AppErrorCodes.PARSING_ERROR
        is NetworkException.Timeout -> HttpStatusCode.AppErrorCodes.TIMEOUT_ERROR
        is NetworkException.UnknownError -> HttpStatusCode.AppErrorCodes.UNKNOWN_ERROR
    }
