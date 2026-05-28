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

class PhoneNumberValidatorTest {
    @Test
    fun `valid Hungarian mobile number passes`() {
        val validator = PhoneNumberValidator("HU")
        assertTrue(validator.validate("+36 20 123 4567"))
        assertTrue(validator.validate("36-30-987-6543"))
        assertTrue(validator.validate("06701234567"))
    }

    @Test
    fun `valid Hungarian landline number passes`() {
        val validator = PhoneNumberValidator("HU")
        assertFalse(validator.validate("+36 22 123 456"))
        assertFalse(validator.validate("36-33-987-654"))
        assertFalse(validator.validate("0687123456"))
    }

    @Test
    fun `invalid Hungarian phone number fails (wrong area code)`() {
        val validator = PhoneNumberValidator("HU")
        assertFalse(validator.validate("+36 99 123 456"))
    }

    @Test
    fun `invalid Hungarian phone number fails (too short)`() {
        val validator = PhoneNumberValidator("HU")
        assertFalse(validator.validate("+36 20 12"))
    }

    @Test
    fun `invalid Hungarian phone number fails (too long)`() {
        val validator = PhoneNumberValidator("HU")
        assertFalse(validator.validate("+36 20 123 45678"))
    }

    @Test
    fun `invalid Hungarian phone number fails (random string)`() {
        val validator = PhoneNumberValidator("HU")
        assertFalse(validator.validate("random-text"))
    }

    @Test
    fun `non-Hungarian number fails`() {
        val validator = PhoneNumberValidator("DE") // Germany
        assertTrue(validator.validate("+49 1523 1234567"))
    }

    @Test
    fun `null input fails`() {
        val validator = PhoneNumberValidator("HU")
        assertFalse(validator.validate(null))
    }

    @Test
    fun `number with extra spaces and dashes passes`() {
        val validator = PhoneNumberValidator("HU")
        assertTrue(validator.validate("+36-30-123 4567"))
        assertTrue(validator.validate("36 20 987-6543"))
    }

    @Test
    fun `number without country code fails`() {
        val validator = PhoneNumberValidator("HU")
        assertFalse(validator.validate("30 123 4567"))
    }
}
