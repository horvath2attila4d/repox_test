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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkExceptionTest {
    @Test
    fun `test HttpException with retryable server error`() {
        val apiErrorResponse = ApiErrorResponse(
            path = "/login",
            message = "error.validation",
            errors = setOf("field.email", "field.resourcid.notexists"),
        )

        val exception = NetworkException.HttpException(
            code = 503,
            url = "https://api.example.com",
            method = "GET",
            apiErrorResponse = apiErrorResponse,
        )

        assertEquals(503, exception.code)
        assertEquals("https://api.example.com", exception.url)
        assertEquals("GET", exception.method)
        assertEquals("error.validation", exception.message)
        assertEquals(setOf("field.email", "field.resourcid.notexists"), exception.apiError?.errors)
        assertTrue(exception.retryable)
    }

    @Test
    fun `test HttpException with non-retryable client error`() {
        val apiErrorResponse = ApiErrorResponse(
            path = "/login",
            message = "error.validation",
            errors = setOf("field.email", "field.email.invalid"),
        )

        val exception = NetworkException.HttpException(
            code = 400,
            url = "https://api.example.com",
            method = "POST",
            apiErrorResponse = apiErrorResponse,
        )

        assertEquals(400, exception.code)
        assertEquals("https://api.example.com", exception.url)
        assertEquals("POST", exception.method)
        assertEquals(setOf("field.email", "field.email.invalid"), exception.apiError?.errors)
        assertFalse(exception.retryable)
    }

    @Test
    fun `test NetworkUnavailable exception`() {
        val cause = Throwable("No internet connection")
        val exception = NetworkException.ConnectionException(cause = cause)

        assertEquals("error.network", exception.message)
        assertEquals(cause, exception.cause)
        assertTrue(exception.retryable)
    }

    @Test
    fun `test ParseError exception`() {
        val cause = Throwable("Unexpected JSON structure")
        val exception = NetworkException.ParseException(cause = cause)

        assertEquals("error.parse", exception.message)
        assertEquals(cause, exception.cause)
        assertFalse(exception.retryable)
    }

    @Test
    fun `test Timeout exception`() {
        val exception = NetworkException.Timeout()

        assertEquals("error.timeout", exception.message)
        assertTrue(exception.retryable)
    }

    @Test
    fun `test UnknownError exception`() {
        val cause = Throwable("Something went wrong")
        val exception = NetworkException.UnknownError(cause = cause)

        assertEquals("error.unknown", exception.message)
        assertEquals(cause, exception.cause)
        assertFalse(exception.retryable)
    }
}
