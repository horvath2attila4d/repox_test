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

package android.template.validators

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class ValidatorsTest {
    @Test
    fun `DateValidator returns true for valid date`() {
        val minDate = System.currentTimeMillis() - 1000
        val validator = DateValidator({ minDate })
        val validDate = Date(minDate + 1000)

        assertTrue(validator.validate(validDate))
    }

    @Test
    fun `DateValidator returns false for invalid date`() {
        val minDate = System.currentTimeMillis()
        val validator = DateValidator({ minDate })
        val invalidDate = Date(minDate - 1000)

        assertFalse(validator.validate(invalidDate))
    }

    @Test
    fun `EmailValidator returns true for valid email`() {
        val validator = EmailValidator()
        assertTrue(validator.validate("test@example.com"))
    }

    @Test
    fun `EmailValidator returns false for invalid email`() {
        val validator = EmailValidator()
        assertFalse(validator.validate("invalid-email"))
    }

    @Test
    fun `MatchValidator returns true for matching values`() {
        val validator = MatchValidator({ "expectedValue" })
        assertTrue(validator.validate("expectedValue"))
    }

    @Test
    fun `MatchValidator returns false for non-matching values`() {
        val validator = MatchValidator({ "expectedValue" })
        assertFalse(validator.validate("wrongValue"))
    }

    @Test
    fun `MaxLengthValidator returns true when within limit`() {
        val validator = MaxLengthValidator(5)
        assertTrue(validator.validate("12345"))
    }

    @Test
    fun `MaxLengthValidator returns false when exceeding limit`() {
        val validator = MaxLengthValidator(5)
        assertFalse(validator.validate("123456"))
    }

    @Test
    fun `MinLengthValidator returns true when above or equal to limit`() {
        val validator = MinLengthValidator(5)
        assertTrue(validator.validate("12345"))
    }

    @Test
    fun `MinLengthValidator returns false when below limit`() {
        val validator = MinLengthValidator(5)
        assertFalse(validator.validate("1234"))
    }

    @Test
    fun `NotEmptyValidator returns true for non-null input`() {
        val validator = NotEmptyValidator<String>()
        assertTrue(validator.validate("value"))
    }

    @Test
    fun `NotEmptyValidator returns false for null input`() {
        val validator = NotEmptyValidator<String?>()
        assertFalse(validator.validate(null))
    }
}
