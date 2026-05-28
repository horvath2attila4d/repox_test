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

package android.template.ui.screens.registration

import android.template.core.logging.debug
import android.template.ui.designsystem.form.RegistrationForm
import android.template.ui.designsystem.form.fields.RepoxTextField
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import timber.log.Timber

private const val TAG = "RegistrationScreen"

@Suppress("UnusedParameter")
@Composable
fun RegistrationRoute(
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
    viewModel: RegistrationViewModel = hiltViewModel(),
) {
    RegistrationScreen(
        form = viewModel.form as RegistrationForm,
    )
}

@Suppress("LongMethod")
@Composable
fun RegistrationScreen(
    modifier: Modifier = Modifier,
    form: RegistrationForm,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
    ) {
        RepoxTextField(
            label = "Firstname",
            form = form,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            fieldState = form.firstname,
            isEnabled = true,
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Text,
            visualTransformation = VisualTransformation.None,
            changed = {
                Timber.debug(tag = TAG, message = "RegistrationForm: firstname changed to $it")
            },
        ).field()

        RepoxTextField(
            label = "Lastname",
            form = form,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            fieldState = form.lastname,
            isEnabled = true,
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Text,
            visualTransformation = VisualTransformation.None,
            changed = {
                Timber.debug(tag = TAG, message = "RegistrationForm: lastname changed to $it")
            },
        ).field()

        RepoxTextField(
            label = "Email",
            form = form,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            fieldState = form.email,
            isEnabled = true,
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Text,
            visualTransformation = VisualTransformation.None,
            changed = {
                Timber.debug(tag = TAG, message = "RegistrationForm: email changed to $it")
            },
        ).field()

        RepoxTextField(
            label = "Password",
            form = form,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            fieldState = form.password,
            isEnabled = true,
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Text,
            visualTransformation = PasswordVisualTransformation(),
            changed = {
            },
        ).field()

        RepoxTextField(
            label = "Password again",
            form = form,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            fieldState = form.passwordConfirm,
            isEnabled = true,
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Text,
            visualTransformation = PasswordVisualTransformation(),
            changed = {
            },
        ).field()
    }
}

@Composable
@Preview
fun PreviewRegistrationScreen() {
    RegistrationScreen(
        modifier = Modifier.fillMaxSize(),
        RegistrationForm(),
    )
}
