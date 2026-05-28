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
import android.template.core.error.ErrorManager
import android.template.data.model.models.ApiErrorResponse
import android.template.domain.IResourceProvider
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NetworkExceptionExtensionsTest {
    private lateinit var errorManager: ErrorManager
    private lateinit var resourceProvider: IResourceProvider

    @Before
    fun setup() {
        resourceProvider = mockk()
        errorManager = mockk()

        // Set up default mocks
        every { errorManager.getErrorMessage(any()) } returns "Localized API error message"
        every { errorManager.getFieldErrors(any()) } returns mapOf("email" to "Invalid email format")

        // Resource strings
        every { resourceProvider.getString(R.string.error_network_connection) } returns "Network error occurred"
        every { resourceProvider.getString(R.string.error_parsing) } returns "Failed to parse response"
        every { resourceProvider.getString(R.string.error_timeout) } returns "Request timed out"
        every { resourceProvider.getString(R.string.error_unknown) } returns "Unknown error occurred"
        every { resourceProvider.getString(R.string.error_http, any()) } returns "HTTP error"
        every { resourceProvider.getString(R.string.error_server) } returns "Server error"
        every { resourceProvider.getString(R.string.error_api) } returns "API error"

        // Set up resourceProvider access from errorManager
        every { errorManager.resourceProvider } returns resourceProvider
    }

    @Test
    fun `getLocalizedMessage returns translated message for HttpException`() {
        val exception = NetworkException.HttpException(
            code = 400,
            url = "https://example.com",
            method = "GET",
            apiErrorResponse = ApiErrorResponse(
                path = "/test",
                message = "error.validation",
                errors = setOf("field.email.invalid"),
            ),
        )

        val result = exception.getLocalizedMessage(errorManager)

        assertEquals("Localized API error message", result)
    }

    @Test
    fun `getLocalizedMessage returns translated message for ConnectionException`() {
        val exception = NetworkException.ConnectionException(
            cause = Exception("Connection error"),
        )

        val result = exception.getLocalizedMessage(errorManager)

        assertEquals("Network error occurred", result)
    }

    @Test
    fun `getLocalizedMessage returns translated message for ApiException`() {
        val exception = NetworkException.ApiException(
            code = 500,
            apiErrorResponse = null,
        )

        val result = exception.getLocalizedMessage(errorManager)

        assertEquals("Server error", result)
    }

    @Test
    fun `getLocalizedMessage returns translated message for ClientException`() {
        val exception = NetworkException.ClientException(
            code = 400,
            apiErrorResponse = null,
        )

        val result = exception.getLocalizedMessage(errorManager)

        assertEquals("API error", result)
    }

    @Test
    fun `getLocalizedMessage returns translated message for ParseException`() {
        val exception = NetworkException.ParseException(
            cause = Exception("Parse error"),
        )

        val result = exception.getLocalizedMessage(errorManager)

        assertEquals("Failed to parse response", result)
    }

    @Test
    fun `getLocalizedMessage returns translated message for Timeout`() {
        val exception = NetworkException.Timeout(null)

        val result = exception.getLocalizedMessage(errorManager)

        assertEquals("Request timed out", result)
    }

    @Test
    fun `getLocalizedMessage returns translated message for UnknownError`() {
        val exception = NetworkException.UnknownError(
            cause = Exception("Unknown error occurred"),
        )

        val result = exception.getLocalizedMessage(errorManager)

        assertEquals("Unknown error occurred", result)
    }

    @Test
    fun `getFieldErrors returns field errors for HttpException`() {
        val exception = NetworkException.HttpException(
            code = 400,
            apiErrorResponse = ApiErrorResponse(
                path = "/test",
                message = "error.validation",
                errors = setOf("field.email.invalid"),
            ),
        )

        val result = exception.getFieldErrors(errorManager)

        assertEquals(1, result.size)
        assertEquals("Invalid email format", result["email"])
    }

    @Test
    fun `withLocalizedMessage creates a new exception with localized message`() {
        val originalException = NetworkException.HttpException(
            code = 400,
            apiErrorResponse = ApiErrorResponse(
                path = "/test",
                message = "error.validation",
                errors = setOf("field.email.invalid"),
            ),
        )

        val localizedEx = originalException.withLocalizedMessage(errorManager)

        // Should be a new instance
        assertNotEquals(originalException, localizedEx)

        // Should have the same properties except for the message
        assertTrue(localizedEx is NetworkException.HttpException)
        assertEquals(400, (localizedEx as NetworkException.HttpException).code)
        assertEquals("Localized API error message", localizedEx.message)
        assertEquals(originalException.apiError, localizedEx.apiError)
    }
}
