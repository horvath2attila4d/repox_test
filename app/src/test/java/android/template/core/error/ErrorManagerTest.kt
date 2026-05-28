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

@file:Suppress("MaxLineLength")

package android.template.core.error

import android.template.R
import android.template.data.model.models.ApiErrorResponse
import android.template.domain.IResourceProvider
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ErrorManagerTest {
    private lateinit var errorManager: ErrorManager
    private lateinit var resourceProvider: IResourceProvider

    @Before
    fun setup() {
        resourceProvider = mockk()
        errorManager = ErrorManager(resourceProvider)

        // Set up default resource provider behavior
        every { resourceProvider.getString(R.string.error_unknown) } returns "Unknown error"
        every { resourceProvider.getString(R.string.error_validation) } returns "Validation error"
        every { resourceProvider.getString(R.string.error_business) } returns "Business rule violation"
        every { resourceProvider.getString(R.string.field_email_invalid) } returns "Invalid email"
        every { resourceProvider.getString(R.string.error_field_validation) } returns "Field validation error"

        // Set up resource identifier lookups
        every { resourceProvider.getIdentifier("error_validation", "string") } returns R.string.error_validation
        every { resourceProvider.getIdentifier("error_business", "string") } returns R.string.error_business
        every { resourceProvider.getIdentifier("error_nonexistent", "string") } returns 0 // Not found
        every { resourceProvider.getIdentifier("field_email_invalid", "string") } returns R.string.field_email_invalid
    }

    @Test
    fun `getErrorMessage returns translated error for known error code`() {
        val apiError = ApiErrorResponse(
            path = "/api/user",
            message = "error.validation",
            errors = setOf(),
        )

        val result = errorManager.getErrorMessage(apiError)

        assertEquals("Validation error", result)
    }

    @Test
    fun `getErrorMessage returns null for null error response`() {
        val result = errorManager.getErrorMessage(null)

        assertEquals("Unknown error", result)
    }

    @Test
    fun `getErrorMessage returns unknown error for non-existent error code`() {
        val apiError = ApiErrorResponse(
            path = "/api/user",
            message = "error.nonexistent",
            errors = setOf(),
        )

        val result = errorManager.getErrorMessage(apiError)

        assertEquals("Unknown error", result)
    }

    @Test
    fun `getFieldErrors returns field error messages for valid field error codes`() {
        val apiError = ApiErrorResponse(
            path = "/api/user",
            message = "error.validation",
            errors = setOf("field.email.invalid", "field.password.too_weak"),
        )

        // Set up additional mocks for field lookups
        every { resourceProvider.getIdentifier("field_email_invalid", "string") } returns R.string.field_email_invalid
        every { resourceProvider.getIdentifier("field_password_too_weak", "string") } returns R.string.field_password_too_weak
        every { resourceProvider.getString(R.string.field_password_too_weak) } returns "Password is too weak"

        val fieldErrors = errorManager.getFieldErrors(apiError)

        assertEquals(2, fieldErrors.size)
        assertEquals("Invalid email", fieldErrors["email"])
        assertEquals("Password is too weak", fieldErrors["password"])
    }

    @Test
    fun `getFieldErrors returns empty map for null error response`() {
        val fieldErrors = errorManager.getFieldErrors(null)

        assertEquals(0, fieldErrors.size)
    }

    @Test
    fun `getFieldErrors returns empty map for error response with no field errors`() {
        val apiError = ApiErrorResponse(
            path = "/api/user",
            message = "error.business",
            errors = setOf("general.error"),
        )

        val fieldErrors = errorManager.getFieldErrors(apiError)

        assertEquals(0, fieldErrors.size)
    }

    @Test
    fun `getFieldErrors uses fallback message for unknown field error codes`() {
        val apiError = ApiErrorResponse(
            path = "/api/user",
            message = "error.validation",
            errors = setOf("field.unknown.error"),
        )

        // Set up mock for non-existent resource lookup
        every { resourceProvider.getIdentifier("field_unknown_error", "string") } returns 0

        val fieldErrors = errorManager.getFieldErrors(apiError)

        assertEquals(1, fieldErrors.size)
        assertEquals("Field validation error", fieldErrors["unknown"])
    }
}
