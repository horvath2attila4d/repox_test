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

import android.template.ui.LoaderManager
import android.template.ui.designsystem.theme.RepoxTheme
import android.template.ui.designsystem.theme.md_theme_light_primary
import android.template.utils.TestTags
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoadingOverlay(
    loaderManager: LoaderManager = hiltViewModel(),
    label: String,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
    color: Color = md_theme_light_primary,
    trackColor: Color = Color.Gray.copy(alpha = 0.3f),
) {
    val isLoading = loaderManager.isLoading.collectAsStateWithLifecycle()

    LoadingOverlayUI(
        isLoading = isLoading.value,
        label = label,
        textStyle = textStyle,
        color = color,
        trackColor = trackColor,
    )
}

@Composable
fun LoadingOverlayUI(
    isLoading: Boolean,
    label: String,
    textStyle: TextStyle,
    color: Color,
    trackColor: Color,
) {
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .testTag(TestTags.FULL_SCREEN_LOADER),
            contentAlignment = Alignment.Center,
        ) {
            RepoxCircularLoader(
                progress = null,
                size = 64.dp,
                strokeWidth = 6.dp,
                label = label,
                textStyle = textStyle,
                color = color,
                trackColor = trackColor,
                testTag = TestTags.PROGRESS_CIRCULAR,
            )
        }
    }
}

@Preview
@Composable
fun PreviewLoadingOverlay() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.fillMaxSize()) {
            LoadingOverlayUI(
                isLoading = true,
                label = "Loading...",
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                color = md_theme_light_primary,
                trackColor = Color.Gray.copy(alpha = 0.3f),
            )
        }
    }
}
