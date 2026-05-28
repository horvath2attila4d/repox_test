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

import android.template.core.logging.debug
import android.template.core.logging.error
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import timber.log.Timber

abstract class Form {
    companion object {
        const val TAG = "Form"
    }

    var isValid by mutableStateOf(true)

    abstract fun self(): Form

    /**
     * Returns a list of all fields in the form.
     */
    private fun getFormFields(): List<Pair<String, FormField?>> =
        this::class.java.declaredFields
            .map {
                Pair(it.name, it.getAnnotation(FormField::class.java))
            }.filter { it.second != null }

    fun logRawValue() {
        getFormFields().forEach { pair ->
            val name = pair.first
            val f = this::class.java.getDeclaredField(name)
            f.isAccessible = true

            try {
                val fieldState = (f.get(this) as FieldState<*>)
                val value = fieldState.state.value
                val isVisible = fieldState.isVisible()
                Timber.debug(tag = TAG, "$name:$value (isVisible: $isVisible)")
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                Timber.error(tag = TAG, message = e.message.toString(), throwable = e)
            }
        }
    }

    /**
     * Triggers validation for all fields in the form.
     * @param markAsChanged If true, all fields will be marked as changed.
     * @param ignoreInvisible If true, invisible fields will be ignored during validation.
     */
    @Suppress("TooGenericExceptionCaught", "NestedBlockDepth", "UNCHECKED_CAST")
    fun validate(
        markAsChanged: Boolean = false,
        ignoreInvisible: Boolean = true,
        formFields: List<Pair<String, FormField?>> = getFormFields(),
    ) {
        var isValid = true

        formFields.forEach { pair ->
            val name = pair.first
            val f = this::class.java.getDeclaredField(name)
            f.isAccessible = true

            try {
                val fieldState = (f.get(this) as FieldState<Any>)

                // if we should ignore invisible fields, skip validation
                if (ignoreInvisible && !fieldState.isVisible()) {
                    return@forEach
                }

                val value = fieldState.state?.value
                val validators = fieldState.validators

                println("$name:$value")
                var isFieldValid = true

                // first clear all error text before validation
                fieldState.errorText.clear()

                validators.forEach {
                    if (!it.validate(value)) {
                        isValid = false
                        isFieldValid = false
                        // add error text to fieldState
                        fieldState.errorText.add(it.errorMessageResId)
                    }
                }
                Timber.debug(tag = TAG, message = "Field Validation ($name): $isFieldValid")
                fieldState.isValid.value = isFieldValid

                // if we should ignore untouched fields, every field should be marked as changed
                if (markAsChanged) {
                    fieldState.hasChanges.value = true
                }
            } catch (e: Exception) {
                Timber.error(tag = TAG, message = e.message.toString(), throwable = e)
            }
        }

        Timber.debug(tag = TAG, message = "Form Validation: $isValid")

        this.isValid = isValid
    }
}
