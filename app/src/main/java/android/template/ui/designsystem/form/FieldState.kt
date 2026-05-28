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

import android.template.validators.Validator
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.focus.FocusRequester

@Suppress("LongParameterList")
class FieldState<T>(
    val state: MutableState<T>,
    val validators: MutableList<Validator<T>> = mutableListOf(),
    val errorText: MutableList<Int> = mutableListOf(),
    val isValid: MutableState<Boolean?> = mutableStateOf(false),
    val isVisible: () -> Boolean = { true },
    val hasChanges: MutableState<Boolean?> = mutableStateOf(false),
    var options: MutableList<T> = mutableListOf(),
    val optionItemFormatter: ((T?) -> String)? = null,
    val isFocused: MutableState<Boolean> = mutableStateOf(false),
    val focusRequester: FocusRequester = FocusRequester(),
) {
    fun hasError(): Boolean = isVisible() && isValid.value == false && hasChanges.value == true

    fun selectedOption(): T? = options.firstOrNull { it == state.value }

    fun selectedOptionText(): String? {
        val selectedOption = selectedOption() ?: return null
        return optionItemFormatter?.invoke(selectedOption) ?: selectedOption.toString()
    }

    fun requestFocus() {
        isFocused.value = true
    }
}
