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

package android.template.ui.designsystem.form

import android.template.R
import android.template.validators.DateValidator
import android.template.validators.EmailValidator
import android.template.validators.MatchValidator
import android.template.validators.MaxLengthValidator
import android.template.validators.MinLengthValidator
import android.template.validators.NotEmptyValidator
import androidx.compose.runtime.mutableStateOf
import java.util.Date

class RegistrationForm : Form() {
    override fun self(): Form = this

    @FormField
    val firstname = FieldState(
        state = mutableStateOf<String?>(null),
        validators = mutableListOf(
            NotEmptyValidator(),
            MinLengthValidator(
                minLength = 10,
                errorMessage = R.string.default_error_message_min_length,
            ),
            MaxLengthValidator(
                maxLength = 100,
                errorMessage = R.string.default_error_message_max_length,
            ),
        ),
        isFocused = mutableStateOf(false),
    )

    @FormField
    val lastname = FieldState(
        state = mutableStateOf<String?>(null),
        validators = mutableListOf(
            NotEmptyValidator(),
            MinLengthValidator(
                minLength = 10,
                errorMessage = R.string.default_error_message_min_length,
            ),
            MaxLengthValidator(
                maxLength = 100,
                errorMessage = R.string.default_error_message_max_length,
            ),
        ),
        isFocused = mutableStateOf(false),
    )

    @FormField
    val email = FieldState(
        state = mutableStateOf<String?>(null),
        validators = mutableListOf(
            NotEmptyValidator(),
            MinLengthValidator(
                minLength = 10,
                errorMessage = R.string.default_error_message_min_length,
            ),
            MaxLengthValidator(
                maxLength = 100,
                errorMessage = R.string.default_error_message_max_length,
            ),
            EmailValidator(),
        ),
        isFocused = mutableStateOf(true),
    )

    @FormField
    val password = FieldState(
        state = mutableStateOf<String?>(null),
        validators = mutableListOf(
            NotEmptyValidator(),
            MinLengthValidator(
                minLength = 8,
                errorMessage = R.string.default_error_message_min_length,
            ),
        ),
        isFocused = mutableStateOf(false),
    )

    @FormField
    val passwordConfirm = FieldState(
        state = mutableStateOf<String?>(null),
        isVisible = { password.state.value != null && password.state.value!!.isNotEmpty() },
        validators = mutableListOf(
            MatchValidator({ password.state.value }),
        ),
    )

    @FormField
    val birthday = FieldState(
        state = mutableStateOf<Date?>(null),
        validators = mutableListOf(
            NotEmptyValidator(),
            DateValidator(
                minDateTime = {
                    System.currentTimeMillis()
                },
                errorMessage = R.string.default_error_message_invalid_date,
            ),
        ),
        isFocused = mutableStateOf(false),
    )

    @FormField
    val agreeTerms = FieldState(
        state = mutableStateOf<Boolean?>(null),
        validators = mutableListOf(
            MatchValidator({ true }),
        ),
        isFocused = mutableStateOf(false),
    )
}
