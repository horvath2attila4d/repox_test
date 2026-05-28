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

import android.template.data.model.PaginatedResponse
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

@Suppress("MaxLineLength")
class ResponseParserTest {
    private val responseParser = ResponseParser.create()

    data class UserModel(
        val id: Int,
        val name: String,
        val email: String,
    )

    @Test
    fun `parseResponse returns Success when apiCall succeeds`() =
        runTest {
            val result: ApiResponse<String> = responseParser.parseResponse(
                apiCall = {
                    ApiSuccessResponse(
                        status = 201,
                        message = "User successfully created",
                        data = "Success response",
                    )
                },
            )

            assertIs<ApiResponse.Success<String>>(result)
            assertEquals(201, result.status)
            assertEquals("User successfully created", result.message)
            assertEquals("Success response", result.data)
        }

    @Test
    fun `parseResponse returns ClientError for HTTP 400`() =
        runTest {
            val errorJson = """
            {
                "path": "/login",
                "message": "error.business",
                "errors": [
                    "field.email","field.password"
                ]
            }
            """.trimIndent()

            val errorResponseBody = errorJson.toResponseBody("application/json".toMediaTypeOrNull())

            val httpException = HttpException(
                Response.error<ResponseBody>(
                    400,
                    errorResponseBody,
                ),
            )

            val result: ApiResponse<Nothing> = responseParser.parseResponse(
                apiCall = {
                    throw httpException
                },
            )

            assertIs<ApiResponse.Error>(result)
            assertEquals(400, result.exception.getErrorCode())
            assertEquals(result.exception.message, "error.business")
            assertNotNull(result.exception.apiError)
            assertEquals("/login", result.exception.apiError?.path)
            assertEquals(setOf<String>("field.email", "field.password"), result.exception.apiError?.errors)
        }

    @Test
    fun `parseResponse returns Timeout for SocketTimeoutException`() =
        runTest {
            val result: ApiResponse<Nothing> = responseParser.parseResponse(
                apiCall = {
                    throw SocketTimeoutException("Timeout occurred")
                },
            )

            assertIs<ApiResponse.Error>(result)
            assertEquals(-3, result.exception.getErrorCode())
            assertEquals("error.timeout", result.exception.message)
        }

    @Test
    fun `parseResponse returns NetworkUnavailable for IOException`() =
        runTest {
            val result: ApiResponse<Nothing> = responseParser.parseResponse(
                apiCall = {
                    throw IOException("No network")
                },
            )

            assertIs<ApiResponse.Error>(result)
            assertEquals(-1, result.exception.getErrorCode())
            assertEquals("error.network", result.exception.message)
        }

    @Test
    fun `parseResponse returns UnknownError for unexpected exception`() =
        runTest {
            val result: ApiResponse<Nothing> = responseParser.parseResponse(
                apiCall = {
                    throw IllegalArgumentException("Unexpected error")
                },
            )

            assertIs<ApiResponse.Error>(result)
            assertEquals(-99, result.exception.getErrorCode())
            assertEquals("error.unknown", result.exception.message)
        }

    @Suppress("MaxLineLength")
    @Test
    fun `parseResponse retries on transient errors`() =
        runTest {
            var attempt = 0

            val result: ApiResponse<String> = responseParser.parseResponse(
                apiCall = {
                    attempt++
                    if (attempt < 3) {
                        throw HttpException(
                            Response.error<String>(503, "Service Unavailable".toResponseBody("text/plain".toMediaTypeOrNull())),
                        )
                    }
                    ApiSuccessResponse(200, "Retried Successfully", "Final Result")
                },
                retryPolicy = RetryPolicy(maxAttempts = 3),
            )

            assertIs<ApiResponse.Success<String>>(result)
            assertEquals(200, result.status)
            assertEquals("Retried Successfully", result.message)
            assertEquals("Final Result", result.data)
        }

    @Suppress("MaxLineLength")
    @Test
    fun `parseResponse fails after max retry attempts`() =
        runTest {
            var attempt = 0

            val result: ApiResponse<Nothing> = responseParser.parseResponse(
                apiCall = {
                    attempt++
                    throw HttpException(
                        Response.error<String>(503, "Service Unavailable".toResponseBody("text/plain".toMediaTypeOrNull())),
                    )
                },
                retryPolicy = RetryPolicy(maxAttempts = 3),
            )

            assertIs<ApiResponse.Error>(result)
            assertEquals(503, result.exception.getErrorCode())
        }

    @Test
    fun `parsePaginatedResponse returns success for valid paginated response`() =
        runTest {
            // Arrange: Mock a successful paginated response
            val apiCall: suspend () -> ApiSuccessResponse<PaginatedResponse<UserModel>> = {
                ApiSuccessResponse(
                    status = 200,
                    message = "Success",
                    data = PaginatedResponse(
                        items = listOf(
                            UserModel(id = 1, name = "John Doe", email = "john@example.com"),
                            UserModel(id = 2, name = "Jane Doe", email = "jane@example.com"),
                        ),
                        page = 1,
                        totalPages = 4,
                        size = 10,
                        totalItems = 50,
                    ),
                )
            }

            // Act
            val result: ApiResponse<PaginatedResponse<UserModel>> = responseParser.parsePaginatedResponse(apiCall)

            // Assert
            assertIs<ApiResponse.Success<PaginatedResponse<UserModel>>>(result)
            assertEquals(200, result.status)
            assertEquals(2, result.data.items.size)
            assertEquals(1, result.data.page)
            assertEquals(10, result.data.size)
            assertEquals(50, result.data.totalItems)
            assertEquals(4, result.data.totalPages) // (totalItems / pageSize) + 1
        }

    @Test
    fun `parsePaginatedResponse returns empty list for empty paginated response`() =
        runTest {
            val apiCall: suspend () -> ApiSuccessResponse<PaginatedResponse<UserModel>> = {
                ApiSuccessResponse(
                    status = 200,
                    message = "Success",
                    data = PaginatedResponse(
                        items = emptyList(),
                        page = 1,
                        size = 10,
                        totalPages = 1,
                        totalItems = 0,
                    ),
                )
            }

            val result: ApiResponse<PaginatedResponse<UserModel>> = responseParser.parsePaginatedResponse(apiCall)

            assertIs<ApiResponse.Success<PaginatedResponse<UserModel>>>(result)
            assertEquals(200, result.status)
            assertEquals(0, result.data.items.size)
            assertEquals(0, result.data.totalItems)
            assertEquals(1, result.data.totalPages) // (0 / 10) + 1
        }

    @Test
    fun `parsePaginatedResponse returns ClientError for HTTP 400`() =
        runTest {
            val errorJson = """
            {
                "path": "/login",
                "message": "error.business",
                "errors": [
                    "field.email","field.password"
                ]
            }
            """.trimIndent()

            val httpException = HttpException(
                Response.error<String>(
                    400,
                    errorJson.toResponseBody("application/json".toMediaTypeOrNull()),
                ),
            )

            val result: ApiResponse<PaginatedResponse<UserModel>> = responseParser.parseResponse(
                apiCall = {
                    throw httpException
                },
            )

            assertIs<ApiResponse.Error>(result)
            assertEquals(400, result.exception.getErrorCode())
            assertEquals("error.business", result.exception.message)
            assertNotNull(result.exception.apiError)
            assertEquals("/login", result.exception.apiError?.path)
            assertEquals(setOf<String>("field.email", "field.password"), result.exception.apiError?.errors)
        }

    @Test
    fun `parsePaginatedResponse returns Timeout for SocketTimeoutException`() =
        runTest {
            val result: ApiResponse<PaginatedResponse<UserModel>> = responseParser.parseResponse(
                apiCall = {
                    throw SocketTimeoutException("Timeout occurred")
                },
            )

            assertIs<ApiResponse.Error>(result)
            assertEquals(-3, result.exception.getErrorCode())
            assertEquals("error.timeout", result.exception.message)
        }

    @Test
    fun `parsePaginatedResponse applies retry and succeeds after retries`() =
        runTest {
            var attempt = 0
            val retryPolicy = RetryPolicy(maxAttempts = 3)

            val result: ApiResponse<PaginatedResponse<UserModel>> = responseParser.parsePaginatedResponse(
                apiCall = {
                    attempt++
                    if (attempt < 3) {
                        throw HttpException(
                            Response.error<String>(
                                503,
                                "Service Unavailable".toResponseBody("text/plain".toMediaTypeOrNull()),
                            ),
                        )
                    }

                    ApiSuccessResponse(
                        status = 200,
                        message = "Retried Successfully",
                        data = PaginatedResponse(
                            items = listOf(UserModel(id = 1, name = "John Doe", email = "john@example.com")),
                            page = 1,
                            size = 10,
                            totalPages = 4,
                            totalItems = 10,
                        ),
                    )
                },
                retryPolicy = retryPolicy,
            )

            assertIs<ApiResponse.Success<PaginatedResponse<UserModel>>>(result)
            assertEquals(200, result.status)
            assertEquals("Retried Successfully", result.message)
            assertEquals(1, result.data.items.size)
        }

    @Test
    fun `parsePaginatedResponse fails after max retry attempts`() =
        runTest {
            var attempt = 0
            val retryPolicy = RetryPolicy(maxAttempts = 3)

            val result: ApiResponse<PaginatedResponse<UserModel>> = responseParser.parsePaginatedResponse(
                apiCall = {
                    attempt++
                    throw HttpException(
                        Response.error<String>(
                            503,
                            "Service Unavailable".toResponseBody("text/plain".toMediaTypeOrNull()),
                        ),
                    )
                },
                retryPolicy = retryPolicy,
            )

            assertIs<ApiResponse.Error>(result)
            assertEquals(503, result.exception.getErrorCode())
            assertEquals("error.server", result.exception.message)
        }
}
