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

package android.template.ui.designsystem.component

import android.content.res.Configuration
import android.template.ui.designsystem.theme.RepoxShapes
import android.template.ui.designsystem.theme.RepoxTheme
import android.template.ui.designsystem.theme.md_theme_light_error
import android.template.ui.designsystem.theme.md_theme_light_errorContainer
import android.template.ui.designsystem.theme.md_theme_light_onSurface
import android.template.ui.designsystem.theme.md_theme_light_onSurfaceVariant
import android.template.ui.designsystem.theme.md_theme_light_primary
import android.template.ui.designsystem.theme.md_theme_light_surface
import android.template.ui.designsystem.theme.md_theme_light_surfaceVariant
import android.template.utils.TestTags
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.reflect.KClass

@Suppress("LongParameterList", "LongMethod", "CyclomaticComplexMethod", "UnusedParameter")
@Composable
fun <T : Any> RepoxInputField(
    modifier: Modifier = Modifier,
    label: String,
    value: T?,
    onValueChange: (T?) -> Unit,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge.copy(color = md_theme_light_onSurface),
    type: KClass<T>,
    isEnabled: Boolean = true,
    hasError: Boolean = false,
    errorText: MutableList<Int> = mutableListOf(),
    errorTextColor: Color = md_theme_light_error,
    defaultValue: T? = null,
    testTag: String? = null,
    onFocusChange: (Boolean) -> Unit = {},
    focusRequester: FocusRequester = remember { FocusRequester() },
    interactionSource: MutableInteractionSource? = null,
    textFieldColors: TextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = if (hasError) md_theme_light_error else md_theme_light_primary,
        unfocusedBorderColor = md_theme_light_onSurfaceVariant,
        focusedContainerColor = md_theme_light_surface,
        unfocusedContainerColor = md_theme_light_surfaceVariant,
        disabledContainerColor = md_theme_light_surfaceVariant,
        errorContainerColor = md_theme_light_errorContainer,
        errorBorderColor = md_theme_light_error,
        cursorColor = md_theme_light_primary,
    ),
    imeAction: ImeAction = ImeAction.Next,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    var text by remember { mutableStateOf(value?.toString() ?: defaultValue?.toString() ?: "") }
    var isFocused by remember { mutableStateOf(false) }

    val inputInteractionSource = interactionSource ?: remember { MutableInteractionSource() }

    val context = LocalContext.current

    // Handle focus changes and validation
    LaunchedEffect(interactionSource) {
        interactionSource?.interactions?.collect { interaction ->
            when (interaction) {
                is FocusInteraction.Focus -> {
                    isFocused = true
                    onFocusChange(true)
                }
                is FocusInteraction.Unfocus -> {
                    isFocused = false
                    onFocusChange(false)
                    onValueChange(parseValue(text, type))
                }
            }
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = { newValue ->
            text = newValue
            onValueChange(parseValue(newValue, type))
        },
        interactionSource = inputInteractionSource,
        enabled = isEnabled,
        isError = hasError,
        shape = RepoxShapes.medium,
        colors = textFieldColors,
        textStyle = textStyle,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        singleLine = true,
        label = { Text(label) },
        supportingText = {
            if (hasError) {
                val errors = errorText.joinToString("\n") { context.resources.getString(it) }
                Text(text = errors, color = errorTextColor)
            }
        },
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(
            keyboardType = when (type) {
                String::class -> KeyboardType.Text
                Int::class, Double::class -> KeyboardType.Number
                Boolean::class -> KeyboardType.Text
                else -> KeyboardType.Text
            },
            imeAction = imeAction,
        ),
    )
}

@Suppress("LongParameterList", "UnusedParameter")
@Composable
fun StringInputField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onValueChange: (String?) -> Unit,
    isError: Boolean = false,
    errorText: MutableList<Int> = mutableListOf(),
    isEnabled: Boolean = true,
    visualTransformation: VisualTransformation,
) {
    RepoxInputField(
        modifier = modifier,
        label = label,
        value = value,
        onValueChange = onValueChange,
        type = String::class,
        isEnabled = isEnabled,
        hasError = isError,
        errorText = errorText,
        visualTransformation = visualTransformation,
    )
}

@Suppress("LongParameterList", "UnusedParameter")
@Composable
fun <T : Number> NumericInputField(
    modifier: Modifier = Modifier,
    label: String,
    value: T?,
    onValueChange: (T?) -> Unit,
    type: KClass<T>,
    isEnabled: Boolean = true,
) {
    RepoxInputField(
        modifier = modifier,
        label = label,
        value = value,
        onValueChange = onValueChange,
        type = type,
        isEnabled = isEnabled,
    )
}

@Composable
fun DateInputField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onDateSelected: (String) -> Unit,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        isError = isError,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = md_theme_light_primary,
            unfocusedBorderColor = md_theme_light_onSurfaceVariant,
            focusedContainerColor = md_theme_light_surface,
            unfocusedContainerColor = md_theme_light_surfaceVariant,
            disabledContainerColor = md_theme_light_surfaceVariant,
            errorContainerColor = md_theme_light_errorContainer,
            errorBorderColor = md_theme_light_error,
            cursorColor = md_theme_light_primary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onDateSelected(value) },
        singleLine = true,
        label = { Text(label) },
    )
}

@Suppress("UNCHECKED_CAST")
private fun <T : Any> parseValue(
    input: String,
    type: KClass<T>,
): T? =
    when (type) {
        String::class -> input as? T
        Int::class -> input.toIntOrNull() as? T
        Double::class -> input.toDoubleOrNull() as? T
        Boolean::class -> input.toBooleanStrictOrNull() as? T
        else -> null
    }

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO, name = "Light theme String Input Field")
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark theme String Input Field")
@Composable
fun PreviewStringInputField() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.size(200.dp, 80.dp)) {
            StringInputField(
                label = "Name",
                value = "John Doe",
                visualTransformation = VisualTransformation.None,
                onValueChange = {},
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO, name = "Light theme String Empty Input Field")
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark theme String Empty Input Field")
@Composable
fun PreviewEmptyStringInputField() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.size(200.dp, 80.dp)) {
            RepoxInputField(
                label = "Email",
                value = "",
                onValueChange = {},
                type = String::class,
                testTag = TestTags.EMAIL_INPUT,
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO, name = "Light theme Numeric Input Field")
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark theme Numeric Input Field")
@Composable
fun PreviewNumericInputField() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.size(200.dp, 80.dp)) {
            NumericInputField(
                label = "Age",
                value = 25,
                onValueChange = {},
                type = Int::class,
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO, name = "Light theme Invalid Numeric Input Field")
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark theme Invalid Numeric Input Field")
@Composable
fun PreviewInvalidNumericInputField() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.size(200.dp, 80.dp)) {
            RepoxInputField(
                label = "Temperature",
                value = 150,
                onValueChange = {},
                type = Int::class,
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO, name = "Light theme date input field")
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark theme date input field")
@Composable
fun PreviewDateInputField() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.size(200.dp, 80.dp)) {
            DateInputField(
                label = "Birthdate",
                value = "1990-01-01",
                onDateSelected = {},
            )
        }
    }
}
