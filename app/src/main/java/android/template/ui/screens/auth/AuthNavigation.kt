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

@file:Suppress("MatchingDeclarationName")

package android.template.ui.screens.auth

import android.net.Uri
import android.template.core.logging.debug
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import timber.log.Timber

private const val TAG = "AuthNavigation"

@Serializable
object AuthRoute

fun NavController.navigateToAuth(navOptions: NavOptions) {
    Timber.debug(tag = TAG, message = "Navigation: Auth")
    navigate(route = AuthRoute, navOptions = navOptions)
}

fun NavGraphBuilder.authScreen(
    deepLink: Uri?,
    onShowSnackbar: suspend (String, String?) -> Boolean,
) {
    composable<AuthRoute> {
        AuthRoute(deepLink, onShowSnackbar)
    }
}
