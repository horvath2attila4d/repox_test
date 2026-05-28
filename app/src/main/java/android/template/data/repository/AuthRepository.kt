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

@file:Suppress("MaxLineLength")

package android.template.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.template.BuildConfig
import android.template.core.common.AppDispatchers
import android.template.core.common.Dispatcher
import android.template.core.logging.debug
import android.template.core.logging.error
import android.template.core.logging.info
import android.template.core.network.InsecureConnectionBuilder
import android.template.data.local.datastore.ITokenProvider
import android.template.domain.IAuthRepository
import android.template.utils.PKCEUtil
import androidx.browser.customtabs.CustomTabsIntent
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import net.openid.appauth.AppAuthConfiguration
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.GrantTypeValues
import net.openid.appauth.ResponseTypeValues
import net.openid.appauth.TokenRequest
import net.openid.appauth.TokenResponse
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Repository implementation handling authentication using AppAuth and Keycloak.
 *
 * @param tokenProvider Interface for securely storing and retrieving tokens.
 * @param context Application context.
 * @param ioDispatcher Dispatcher for offloading IO operations.
 */
class AuthRepository
    @Inject
    constructor(
        private val tokenProvider: ITokenProvider,
        @ApplicationContext private val context: Context,
        @Dispatcher(AppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    ) : IAuthRepository {
        /**
         * AppAuth service configured to allow HTTP (for development) and skip issuer HTTPS checks.
         */
        private val authService by lazy {
            val appAuthConfiguration = AppAuthConfiguration
                .Builder()
                .setConnectionBuilder(InsecureConnectionBuilder)
                .setSkipIssuerHttpsCheck(true)
                .build()
            AuthorizationService(context, appAuthConfiguration)
        }

        /**
         * Holds the PKCE code verifier used in the login flow.
         */
        private var codeVerifier: String? = null

        /**
         * Returns a flow emitting the stored access token or null.
         */
        override fun getToken(): Flow<String?> = tokenProvider.getToken()

        /**
         * Initiates the login flow by building the authorization request and launching the browser.
         *
         * @param onAuthIntent Called with the intent to launch the auth UI.
         * @param onError Called if an error occurs during setup.
         */
        override suspend fun login(
            onAuthIntent: (Intent) -> Unit,
            onError: (Exception?) -> Unit,
        ) = withContext(ioDispatcher) {
            try {
                AuthorizationServiceConfiguration.fetchFromIssuer(
                    Uri.parse(KEYCLOAK_ISSUER),
                    { config, error ->
                        if (error != null) {
                            Timber.error(tag = TAG, message = error.message.toString(), throwable = error)
                            onError(error)
                            return@fetchFromIssuer
                        }

                        codeVerifier = PKCEUtil.generateCodeVerifier()
                        val codeChallenge = PKCEUtil.generateCodeChallenge(codeVerifier!!)

                        val authRequest = AuthorizationRequest
                            .Builder(
                                config!!,
                                CLIENT_ID,
                                ResponseTypeValues.CODE,
                                Uri.parse(REDIRECT_URI),
                            ).setCodeVerifier(codeVerifier, codeChallenge, "S256")
                            .build()

                        val customTabsIntent = CustomTabsIntent.Builder().build()
                        onAuthIntent(authService.getAuthorizationRequestIntent(authRequest, customTabsIntent))
                    },
                    InsecureConnectionBuilder,
                )
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                Timber.error(tag = TAG, message = "Error during login process", throwable = e)
                onError(e)
            }
        }

        /**
         * Handles the authorization response after redirection from Keycloak.
         * Extracts the code and performs token exchange.
         *
         * @param data Intent containing the redirect URI and authorization code.
         * @param onSuccess Called with access and refresh tokens if successful.
         * @param onError Called with an exception if any step fails.
         */
        override suspend fun handleAuthResponse(
            data: Intent?,
            onSuccess: (String?, String?) -> Unit,
            onError: (Exception?) -> Unit,
        ) = withContext(ioDispatcher) {
            val response = data?.let { AuthorizationResponse.fromIntent(it) }
            val ex = data?.let { AuthorizationException.fromIntent(data) }

            if (ex != null) {
                Timber.error(tag = TAG, message = ex.message.toString(), throwable = ex)
                onError(ex)
            }

            if (response == null) {
                if (data == null || data.data == null) {
                    val rex = RuntimeException("Empty Intent data")
                    Timber.error(tag = TAG, message = rex.message.toString(), throwable = rex)
                    onError(rex)
                    return@withContext
                }

                val uri = data.data!!
                val code = uri.getQueryParameter("code")
                if (code != null) {
                    exchangeAuthorizationCodeForToken(code, onSuccess, onError)
                } else {
                    val ex = RuntimeException("Authorization code not found in URI")
                    Timber.error(tag = TAG, message = ex.message.toString(), throwable = ex)
                    onError(ex)
                    return@withContext
                }
            }

            if (response != null) {
                val tokenRequest = response.createTokenExchangeRequest()
                try {
                    val tokenResponse = performTokenRequest(tokenRequest)
                    tokenProvider.saveToken(tokenResponse.accessToken!!)
                    tokenProvider.saveToken(tokenResponse.refreshToken!!)
                    Timber.debug(tag = TAG, message = "Token: ${tokenResponse.accessToken}")
                    onSuccess(tokenResponse.accessToken, tokenResponse.refreshToken)
                } catch (
                    @Suppress("TooGenericExceptionCaught") tokenException: Exception,
                ) {
                    Timber.error(tag = TAG, message = "$TAG Empty tokenResponse in refreshToken", throwable = tokenException)
                    onError(tokenException)
                }
            }
        }

        /**
         * Refreshes the access token using the stored refresh token.
         *
         * @param onSuccess Called with the new access token if successful.
         * @param onError Called with an exception if token refresh fails.
         */
        override suspend fun refreshToken(
            onSuccess: (String) -> Unit,
            onError: (Exception?) -> Unit,
        ) = withContext(ioDispatcher) {
            try {
                val refreshToken = tokenProvider.getToken().firstOrNull() ?: return@withContext

                val tokenRequest = TokenRequest
                    .Builder(
                        AuthorizationServiceConfiguration(
                            Uri.parse(KEYCLOAK_ISSUER),
                            Uri.parse(TOKEN_ENDPOINT),
                            null,
                            null,
                        ),
                        CLIENT_ID,
                    ).setGrantType(GrantTypeValues.REFRESH_TOKEN)
                    .setRefreshToken(refreshToken)
                    .build()

                try {
                    val tokenResponse = performTokenRequest(tokenRequest)
                    tokenProvider.saveToken(tokenResponse.accessToken!!)
                    Timber.info(tag = TAG, message = "$TAG Token: ${tokenResponse.accessToken}")
                    onSuccess(tokenResponse.accessToken!!)
                } catch (
                    @Suppress("TooGenericExceptionCaught") tokenException: Exception,
                ) {
                    Timber.error(tag = TAG, message = "$TAG Empty tokenResponse in refreshToken", throwable = tokenException)
                    onError(tokenException)
                }
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                Timber.error(tag = TAG, message = "$TAG Error during refresh token process", throwable = e)
                onError(e)
            }
        }

        /**
         * Logs out the user by clearing local tokens and launching a browser logout intent.
         *
         * @param onLogoutIntent Called with the intent to trigger Keycloak logout.
         */
        override suspend fun logout(onLogoutIntent: (Intent) -> Unit) =
            withContext(ioDispatcher) {
                tokenProvider.clearToken()
                val logoutUri = Uri
                    .parse(KEYCLOAK_ISSUER)
                    .buildUpon()
                    .appendPath("protocol")
                    .appendPath("openid-connect")
                    .appendPath("logout")
                    .appendQueryParameter("redirect_uri", REDIRECT_URI)
                    .build()

                val logoutIntent = CustomTabsIntent.Builder().build().intent
                logoutIntent.data = logoutUri
                onLogoutIntent(logoutIntent)
            }

        /**
         * Exchanges an authorization code manually for access and refresh tokens.
         *
         * @param authCode The authorization code received from Keycloak.
         * @param onSuccess Called with the access and refresh tokens if successful.
         * @param onError Called with an exception if token exchange fails.
         */
        private suspend fun exchangeAuthorizationCodeForToken(
            authCode: String,
            onSuccess: (String?, String?) -> Unit,
            onError: (Exception?) -> Unit,
        ) = withContext(ioDispatcher) {
            val tokenRequest = TokenRequest
                .Builder(
                    AuthorizationServiceConfiguration(
                        Uri.parse(AUTH_ENDPOINT),
                        Uri.parse(TOKEN_ENDPOINT),
                    ),
                    CLIENT_ID,
                ).setAuthorizationCode(authCode)
                .setRedirectUri(Uri.parse(REDIRECT_URI))
                .setCodeVerifier(codeVerifier)
                .build()

            try {
                val tokenResponse = performTokenRequest(tokenRequest)
                tokenProvider.saveToken(tokenResponse.accessToken!!)
                tokenProvider.saveToken(tokenResponse.refreshToken!!)
                Timber.info(tag = TAG, message = "$TAG Token: ${tokenResponse.accessToken}")
                onSuccess(tokenResponse.accessToken, tokenResponse.refreshToken)
            } catch (
                @Suppress("TooGenericExceptionCaught") tokenException: Exception,
            ) {
                Timber.error(tag = TAG, message = "$TAG Empty tokenResponse in exchangeAuthorizationCodeForToken", throwable = tokenException)
                onError(tokenException)
            }
        }

        /**
         * Suspends until the token request completes, or fails.
         *
         * @param tokenRequest The token request to be executed.
         * @return TokenResponse if successful, otherwise throws exception.
         */
        private suspend fun performTokenRequest(tokenRequest: TokenRequest): TokenResponse =
            suspendCancellableCoroutine { cont ->
                authService.performTokenRequest(tokenRequest) { response, ex ->
                    if (response != null) {
                        cont.resume(response)
                    } else {
                        cont.resumeWithException(ex ?: Exception("Token request failed"))
                    }
                }
            }

        companion object {
            private const val KEYCLOAK_ISSUER = BuildConfig.KEYCLOAK_ISSUER
            private const val CLIENT_ID = BuildConfig.KEYCLOAK_CLIENT_ID
            private const val REDIRECT_URI = "repox://oauth2redirect"
            private const val TOKEN_ENDPOINT = "${BuildConfig.KEYCLOAK_ISSUER}/protocol/openid-connect/token"
            private const val AUTH_ENDPOINT = "${BuildConfig.KEYCLOAK_ISSUER}/protocol/openid-connect/auth"

            const val TAG = "AuthRepository"
        }
    }
