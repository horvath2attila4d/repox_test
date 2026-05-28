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

package android.template.ui.navigation

import android.net.Uri
import android.template.core.logging.info
import android.template.ui.RepoxAppState
import android.template.ui.screens.auth.authScreen
import android.template.ui.screens.registration.RegistrationRoute
import android.template.ui.screens.registration.registrationScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import timber.log.Timber

private const val TAG = "RepoxNavHost"

@Composable
fun RepoxNavHost(
    appState: RepoxAppState,
    deepLink: Uri?,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val navController = appState.navController
    Timber.info(tag = TAG, message = "Navigation: Navhost loaded")
    NavHost(
        navController = navController,
        startDestination = RegistrationRoute,
        modifier = modifier,
    ) {
        // Implement navigation here
        registrationScreen(
            onShowSnackbar = onShowSnackbar,
        )
        authScreen(
            deepLink = deepLink,
            onShowSnackbar = onShowSnackbar,
        )
    }
}
