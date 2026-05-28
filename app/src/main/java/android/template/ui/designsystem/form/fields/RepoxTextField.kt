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

package android.template.ui.designsystem.form.fields

import android.annotation.SuppressLint
import android.template.ui.designsystem.component.StringInputField
import android.template.ui.designsystem.form.Field
import android.template.ui.designsystem.form.FieldState
import android.template.ui.designsystem.form.Form
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation

@Suppress("LongParameterList")
class RepoxTextField(
    label: String,
    form: Form,
    modifier: Modifier? = Modifier,
    fieldState: FieldState<String?>,
    isEnabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
    formatter: ((raw: String?) -> String)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    changed: ((v: String?) -> Unit)? = null,
) : Field<String>(
        label = label,
        form = form,
        fieldState = fieldState,
        isEnabled = isEnabled,
        modifier = modifier,
        imeAction = imeAction,
        formatter = formatter,
        keyboardType = keyboardType,
        visualTransformation = visualTransformation,
        changed = changed,
    ) {
    @SuppressLint("NotConstructor")
    @Composable
    override fun field() {
        this.updateComposableValue()
        if (!fieldState.isVisible()) {
            return
        }

        val focusRequester = fieldState.focusRequester
        val isFocused = fieldState.isFocused

        LaunchedEffect(isFocused.value) {
            if (isFocused.value) {
                focusRequester.requestFocus()
            }
        }

        StringInputField(
            modifier = modifier?.focusRequester(focusRequester) ?: Modifier.focusRequester(focusRequester),
            isEnabled = isEnabled,
            onValueChange = {
                this.onChange(it, form)
            },
            label = label,
            value = formatter?.invoke(value.value) ?: (value.value ?: ""),
            isError = fieldState.hasError(),
            errorText = fieldState.errorText,
            visualTransformation = visualTransformation,
        )
    }
}
