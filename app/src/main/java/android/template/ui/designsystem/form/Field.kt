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

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation

@Suppress("LongParameterList")
abstract class Field<T>(
    open val fieldState: FieldState<T?>,
    open val label: String,
    open val form: Form,
    open val keyboardType: KeyboardType = KeyboardType.Text,
    open val visualTransformation: VisualTransformation = VisualTransformation.None,
    open val isEnabled: Boolean = true,
    open val modifier: Modifier? = Modifier,
    open val imeAction: ImeAction? = ImeAction.Next,
    open val formatter: ((raw: T?) -> String)? = null,
    open var changed: ((v: T?) -> Unit)? = null,
) {
    var value: MutableState<T?> = mutableStateOf(null)

    @SuppressLint("NotConstructor")
    @Suppress("MemberNameEqualsClassName")
    @Composable
    abstract fun field()

    fun onChange(
        v: Any?,
        form: Form,
    ) {
        @Suppress("UNCHECKED_CAST")
        this.value.value = v as T?
        updateFormValue()
        form.validate()
        changed?.invoke(v)
    }

    fun updateComposableValue() {
        this.value.value = fieldState.state.value
    }

    private fun updateFormValue() {
        fieldState.state.value = value.value
        fieldState.hasChanges.value = true
    }
}
