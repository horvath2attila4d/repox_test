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
import android.template.ui.designsystem.theme.RepoxTypography
import android.template.ui.designsystem.theme.md_theme_dark_error
import android.template.ui.designsystem.theme.md_theme_dark_errorContainer
import android.template.ui.designsystem.theme.md_theme_dark_onSurface
import android.template.ui.designsystem.theme.md_theme_dark_outline
import android.template.ui.designsystem.theme.md_theme_dark_primary
import android.template.ui.designsystem.theme.md_theme_dark_surface
import android.template.ui.designsystem.theme.md_theme_dark_surfaceVariant
import android.template.ui.designsystem.theme.md_theme_light_error
import android.template.ui.designsystem.theme.md_theme_light_errorContainer
import android.template.ui.designsystem.theme.md_theme_light_onSurface
import android.template.ui.designsystem.theme.md_theme_light_outline
import android.template.ui.designsystem.theme.md_theme_light_primary
import android.template.ui.designsystem.theme.md_theme_light_surface
import android.template.ui.designsystem.theme.md_theme_light_surfaceVariant
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Suppress("LongParameterList", "LongMethod", "MaxLineLength", "CyclomaticComplexMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> RepoxDropdown(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    dropDownItems: List<T> = emptyList(),
    dropDownText: @Composable (T) -> Unit,
    onItemSelection: (T) -> Unit,
    enabled: Boolean = true,
    errorMessage: String? = null,
) {
    val isDarkMode = isSystemInDarkTheme()

    // Theme-based colors
    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = if (isDarkMode) md_theme_dark_primary else md_theme_light_primary,
        unfocusedBorderColor = if (isDarkMode) md_theme_dark_outline else md_theme_light_outline,
        focusedContainerColor = if (isDarkMode) md_theme_dark_surface else md_theme_light_surface,
        unfocusedContainerColor = if (isDarkMode) md_theme_dark_surfaceVariant else md_theme_light_surfaceVariant,
        disabledContainerColor = if (isDarkMode) md_theme_dark_onSurface else md_theme_light_onSurface,
        errorContainerColor = if (isDarkMode) md_theme_dark_errorContainer else md_theme_light_errorContainer,
        errorBorderColor = if (isDarkMode) md_theme_dark_error else md_theme_light_error,
        cursorColor = if (isDarkMode) md_theme_dark_primary else md_theme_light_primary,
    )

    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier,
    ) {
        Column {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                label = { Text(text = label, style = RepoxTypography.bodySmall) },
                modifier = modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true),
                shape = RepoxShapes.medium,
                colors = colors,
                textStyle = RepoxTypography.bodyLarge.copy(
                    color = if (isDarkMode) md_theme_dark_onSurface else md_theme_light_onSurface,
                ),
                isError = errorMessage != null,
            )
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = if (isDarkMode) md_theme_dark_error else md_theme_light_error,
                    style = RepoxTypography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(if (isDarkMode) md_theme_dark_surfaceVariant else md_theme_light_surfaceVariant),
        ) {
            dropDownItems.forEach { item ->
                DropdownMenuItem(
                    text = { dropDownText(item) },
                    onClick = {
                        expanded = false
                        onItemSelection(item)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewRepoxDropdown_Light() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.size(200.dp, 80.dp)) {
            RepoxDropdown(
                value = "Option 1",
                label = "Select an Option",
                dropDownItems = listOf("Option 1", "Option 2", "Option 3"),
                dropDownText = { Text(it) },
                onItemSelection = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewRepoxDropdown_Dark() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.size(200.dp, 80.dp)) {
            RepoxDropdown(
                value = "Option 1",
                label = "Select an Option",
                dropDownItems = listOf("Option 1", "Option 2", "Option 3"),
                dropDownText = { Text(it) },
                onItemSelection = {},
            )
        }
    }
}
