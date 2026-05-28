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

package android.template.core.network.interceptor

import android.template.data.local.datastore.ITokenProvider
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import javax.inject.Inject

/**
 * Represents the result of a token refresh operation.
 *
 * This sealed interface models the different possible outcomes of a token refresh attempt:
 * - `Success`: The token refresh was successful.
 * - `ForcedLogout`: The user was forcibly logged out during the refresh process.
 * - `Failure`: The token refresh failed, with an optional reason explaining why.
 */
sealed interface TokenRefreshResult {
    data object Success : TokenRefreshResult

    data object ForcedLogout : TokenRefreshResult

    data class Failure(
        val reason: String,
    ) : TokenRefreshResult
}

/**
 * Interceptor that adds an Authorization header to HTTP requests
 * and handles token refresh on authentication failures (HTTP 401).
 *
 * This interceptor:
 * - Retrieves the token from a token provider (`ITokenProvider`).
 * - Adds the `Authorization` header with the format `Bearer <token>` to outgoing requests.
 * - Handles HTTP 401 errors by attempting to refresh the token using a provided suspend function.
 * - Retries the request with the refreshed token if the refresh is successful.
 * - Handles forced logout or refresh failure gracefully by returning an appropriate response.
 *
 * @param tokenProvider An instance of `ITokenProvider` to retrieve the current token.
 * @param refreshToken A suspend function to refresh the token. Returns a `TokenRefreshResult` indicating the outcome.
 */
class AuthorizationHeaderInterceptor
    @Inject
    constructor(
        private val tokenProvider: ITokenProvider,
        private val refreshToken: suspend () -> TokenRefreshResult,
    ) : Interceptor {
        /**
         * Intercepts HTTP requests to add an Authorization header and handle token refresh if necessary.
         *
         * @param chain The interceptor chain that processes the request and response.
         * @return The modified or original response after handling authentication and token refresh logic.
         */
        @Suppress("NestedBlockDepth")
        override fun intercept(chain: Interceptor.Chain): Response {
            val token = runBlocking { tokenProvider.getToken()?.firstOrNull() }

            val request = chain.request()

            val builder = request.newBuilder()

            return if (request.header(KEY_AUTHORIZATION) == null && !token.isNullOrEmpty()) {
                // Add the Authorization header with the current token
                val (name, value) = getAuthorizationHeaderNameAndValue(token)
                builder.header(name, value)

                val response = chain.proceed(builder.build())
                if (response.isAuthError()) {
                    // Handle HTTP 401 (Unauthorized) errors by refreshing the token
                    when (runBlocking { refreshToken() }) {
                        is TokenRefreshResult.Success -> {
                            // Retrieve the refreshed token and retry the request
                            val updateToken = runBlocking { tokenProvider.getToken()?.firstOrNull() }
                            if (updateToken != null) {
                                // Retry with the refreshed token
                                val (headerNameAfterRefresh, headerValueAfterRefresh) =
                                    getAuthorizationHeaderNameAndValue(updateToken)
                                builder.header(headerNameAfterRefresh, headerValueAfterRefresh)
                                response.close()
                                chain.proceed(builder.build())
                            } else {
                                // Token refresh succeeded but no token is available, treat as forced logout
                                response
                                    .newBuilder()
                                    .body("Forced logout".toResponseBody())
                                    .build()
                            }
                        }
                        is TokenRefreshResult.ForcedLogout -> {
                            // Handle forced logout by returning a custom response
                            response
                                .newBuilder()
                                .body("Forced logout".toResponseBody())
                                .build()
                        }
                        is TokenRefreshResult.Failure -> {
                            // Return the original response in case of failure
                            response
                        }
                    }
                } else {
                    // Response does not indicate an authentication error, proceed as is
                    response
                }
            } else {
                // Proceed without modifying the request if no Authorization header is needed
                chain.proceed(builder.build())
            }
        }

        /**
         * Checks if the response failed due to an authentication error (HTTP 401).
         *
         * @return `true` if the response has a status code of 401, `false` otherwise.
         */
        private fun Response.isAuthError(): Boolean = code == AUTH_ERROR_CODE

        companion object {
            private const val KEY_AUTHORIZATION = "Authorization"
            const val HEADER_AUTHORIZATION = "$KEY_AUTHORIZATION: "

            private const val BEARER = "Bearer "
            private const val AUTH_ERROR_CODE = 401

            /**
             * Builds the Authorization header key and value pair using the provided token.
             *
             * @param token The JWT token to be added to the header.
             * @return A pair containing the header name and value in the format `Bearer <token>`.
             */
            @Suppress("MaxLineLength")
            fun getAuthorizationHeaderNameAndValue(token: String): Pair<String, String> = KEY_AUTHORIZATION to BEARER + token
        }
    }
