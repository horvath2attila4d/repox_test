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

import android.template.R
import android.template.core.common.result.Result
import android.template.core.error.ErrorManager
import android.template.data.model.models.ApiErrorResponse
import android.template.domain.IResourceProvider
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ApiResponseExtensionsTest {
    private lateinit var errorManager: ErrorManager
    private lateinit var resourceProvider: IResourceProvider

    @Before
    fun setup() {
        resourceProvider = mockk()
        errorManager = mockk()

        // Mock ErrorManager to return the mocked resourceProvider
        every { errorManager.resourceProvider } returns resourceProvider

        every { resourceProvider.getString(R.string.error_network_connection) } returns "Network error occurred"
        every { resourceProvider.getString(R.string.error_parsing) } returns "Failed to parse response"
        every { resourceProvider.getString(R.string.error_timeout) } returns "Request timed out"
        every { resourceProvider.getString(R.string.error_unknown) } returns "Unknown error occurred"
        every { resourceProvider.getString(R.string.error_http, any()) } returns "HTTP error"
        every { resourceProvider.getString(R.string.error_server) } returns "Server error"
        every { resourceProvider.getString(R.string.error_api) } returns "API error"

        // Mock ErrorManager behavior
        every { errorManager.getErrorMessage(any()) } returns "Localized API error message"
        every { errorManager.getErrorMessage(null) } returns "Unknown error"
        every { errorManager.getFieldErrors(any()) } returns mapOf("email" to "Invalid email format")
        every { errorManager.getFieldErrors(null) } returns emptyMap()

        // Ensure `withLocalizedMessage()` returns the same exception instance
        // every { any<NetworkException>().withLocalizedMessage(errorManager) } answers { firstArg() }
    }

    @Test
    fun `toResult maps Success ApiResponse to Success Result`() {
        val apiResponse = ApiResponse.Success(
            status = HttpStatusCode.OK,
            message = "OK",
            data = "Test data",
        )

        val result = apiResponse.toResult(
            mapper = { it.uppercase() },
            errorManager = errorManager,
        )

        assertTrue(result is Result.Success)
        assertEquals("TEST DATA", (result as Result.Success).data)
    }

    @Test
    fun `toResult maps Error ApiResponse to Error Result`() {
        val apiErrorResponse = ApiErrorResponse(
            path = "/test",
            message = "error.validation",
            errors = setOf("field.email.invalid"),
        )

        val apiResponse = ApiResponse.Error(
            exception = NetworkException.ClientException(
                code = 400,
                apiErrorResponse = apiErrorResponse,
            ),
        )

        val result = apiResponse.toResult(
            mapper = { it },
            errorManager = errorManager,
        )

        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).exception is NetworkException.ClientException)
    }

    @Test
    fun `toResult maps Error ApiResponse with null error to Error Result`() {
        val apiResponse = ApiResponse.Error(
            exception = NetworkException.ClientException(
                code = HttpStatusCode.NOT_FOUND,
                apiErrorResponse = null,
            ),
        )

        val result = apiResponse.toResult(
            mapper = { it },
            errorManager = errorManager,
        )

        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).exception is NetworkException.ClientException)
        assertEquals("API error", result.exception.message)
    }

    @Suppress("TooGenericExceptionThrown")
    @Test
    fun `toResult handles exception during mapping`() {
        val apiResponse = ApiResponse.Success(
            status = HttpStatusCode.OK,
            message = "OK",
            data = "Test data",
        )

        val result = apiResponse.toResult<String, Int>(
            mapper = { throw RuntimeException("Mapping error") },
            errorManager = errorManager,
        )

        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).exception is NetworkException.ParseException)
    }

    @Test
    fun `handle calls appropriate lambda based on Result type`() {
        var successCalled = false
        var errorCalled = false
        var loadingCalled = false

        val successResult = Result.Success("test")
        successResult.handle(
            onSuccess = { successCalled = true },
            onError = { errorCalled = true },
            onLoading = { loadingCalled = true },
        )

        assertTrue(successCalled)
        assertTrue(!errorCalled)
        assertTrue(!loadingCalled)

        successCalled = false
        errorCalled = false
        loadingCalled = false

        val errorResult = Result.Error(Exception("test error"))
        errorResult.handle(
            onSuccess = { successCalled = true },
            onError = { errorCalled = true },
            onLoading = { loadingCalled = true },
        )

        assertTrue(!successCalled)
        assertTrue(errorCalled)
        assertTrue(!loadingCalled)

        successCalled = false
        errorCalled = false
        loadingCalled = false

        val loadingResult = Result.Loading
        loadingResult.handle(
            onSuccess = { successCalled = true },
            onError = { errorCalled = true },
            onLoading = { loadingCalled = true },
        )

        assertTrue(!successCalled)
        assertTrue(!errorCalled)
        assertTrue(loadingCalled)
    }

    @Test
    fun `toResult with no mapper works correctly`() {
        val apiResponse = ApiResponse.Success(
            status = HttpStatusCode.OK,
            message = "OK",
            data = "Test data",
        )

        val result = apiResponse.toResult(errorManager)

        assertTrue(result is Result.Success)
        assertEquals("Test data", (result as Result.Success).data)
    }
}
