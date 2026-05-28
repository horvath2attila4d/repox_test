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

package android.template.ui.screens.auth

import android.content.Intent
import android.net.Uri
import android.template.ui.designsystem.theme.md_theme_light_error
import android.template.ui.designsystem.theme.md_theme_light_onSurface
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Suppress("UnusedParameter")
@Composable
fun AuthRoute(
    deepLink: Uri?,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val authIntent = viewModel.authIntent.collectAsStateWithLifecycle()

    LaunchedEffect(deepLink) {
        if (deepLink != null) {
            viewModel.handleAuthResponse(Intent().apply { data = deepLink })
        }
    }

    LaunchedEffect(authIntent.value) {
        authIntent.value?.let {
            context.startActivity(it)
        }
    }

    AuthScreen(
        modifier = Modifier,
        uiState = uiState.value,
        onLogin = {
            viewModel.login()
        },
        onLogout = {
            viewModel.logout()
        },
    )
}

@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
    uiState: AuthUIState,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
) {
    val isAuthenticated by remember(uiState) { derivedStateOf { uiState is AuthUIState.Success } }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (uiState) {
            is AuthUIState.Idle -> {
                // Idle state
            }
            is AuthUIState.Success -> {
                Text(text = "Authenticated!", color = md_theme_light_onSurface)
            }
            is AuthUIState.Error -> {
                Text("Authentication Failed", color = md_theme_light_error)
            }
        }

        if (!isAuthenticated) {
            Button(onClick = { onLogin() }) {
                Text("Login with Keycloak")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isAuthenticated) {
            Button(onClick = { onLogout() }) {
                Text("Logout")
            }
        }
    }
}

@Composable
@Preview
fun PreviewAuthScreen() {
    AuthScreen(
        modifier = Modifier.fillMaxSize(),
        uiState = AuthUIState.Idle,
        onLogin = {},
        onLogout = {},
    )
}
