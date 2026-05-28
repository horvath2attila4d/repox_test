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

import android.template.ui.designsystem.theme.RepoxTheme
import android.template.ui.designsystem.theme.md_theme_light_onSurface
import android.template.ui.designsystem.theme.md_theme_light_primary
import android.template.ui.designsystem.theme.md_theme_light_surfaceVariant
import android.template.utils.TestTags
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Suppress("LongParameterList")
@Composable
fun RepoxCircularLoader(
    modifier: Modifier = Modifier,
    progress: Float? = null, // null means indeterminate, 0f to 1f means determinate
    size: Dp = 48.dp,
    strokeWidth: Dp = 4.dp,
    strokeCap: StrokeCap = StrokeCap.Round,
    color: Color = md_theme_light_primary,
    trackColor: Color = md_theme_light_surfaceVariant,
    animationDuration: Int = 1000, // Milliseconds
    label: String? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(color = md_theme_light_onSurface),
    testTag: String? = null,
) {
    val animatedProgress = animateFloatAsState(
        targetValue = progress ?: 1f,
        animationSpec = tween(durationMillis = animationDuration, easing = LinearEasing),
        label = "progress_animation",
    )

    Column(
        modifier = modifier.then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (progress != null) {
            CircularProgressIndicator(
                progress = { animatedProgress.value },
                modifier = Modifier.size(size),
                strokeWidth = strokeWidth,
                strokeCap = strokeCap,
                trackColor = trackColor,
                color = color,
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(size),
                strokeWidth = strokeWidth,
                strokeCap = strokeCap,
                trackColor = trackColor,
                color = color,
            )
        }
        label?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it, style = textStyle, textAlign = TextAlign.Center)
        }
    }
}

@Suppress("LongParameterList")
@Composable
fun RepoxLinearLoader(
    modifier: Modifier = Modifier,
    progress: Float? = null, // null means indeterminate, 0f to 1f means determinate
    strokeWidth: Dp = 4.dp,
    strokeCap: StrokeCap = StrokeCap.Round,
    color: Color = md_theme_light_primary,
    trackColor: Color = md_theme_light_surfaceVariant,
    animationDuration: Int = 1000, // Milliseconds
    clipShape: RoundedCornerShape = RoundedCornerShape(50.dp),
    label: String? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(color = md_theme_light_onSurface),
    testTag: String? = null,
) {
    val animatedProgress = animateFloatAsState(
        targetValue = progress ?: 1f,
        animationSpec = tween(durationMillis = animationDuration, easing = LinearEasing),
        label = "progress_animation",
    )

    Column(
        modifier = modifier.then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(strokeWidth)
                .clip(clipShape)
                .background(trackColor),
            contentAlignment = Alignment.Center,
        ) {
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { animatedProgress.value },
                    modifier = Modifier.fillMaxSize(),
                    strokeCap = strokeCap,
                    color = color,
                    trackColor = trackColor,
                )
            } else {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxSize(),
                    strokeCap = strokeCap,
                    color = color,
                    trackColor = trackColor,
                )
            }
        }

        // Optional Label Below Loader
        label?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it, style = textStyle, textAlign = TextAlign.Center)
        }
    }
}

@Preview
@Composable
fun PreviewRepoxCircularLoader() {
    RepoxTheme {
        RepoxBackground(modifier = Modifier.size(200.dp, 100.dp)) {
            RepoxCircularLoader(
                modifier = Modifier
                    .fillMaxSize(),
                progress = 0.75f,
                label = "This progressbar is at 75%",
                testTag = TestTags.PROGRESS_CIRCULAR,
            )
        }
    }
}

@Preview
@Composable
fun PreviewRepoxLinearLoader() {
    RepoxLinearLoader(
        modifier = Modifier.width(200.dp),
        progress = 0.75f,
        label = "This progressbar is at 75%",
        testTag = TestTags.PROGRESS_LINEAR,
    )
}
