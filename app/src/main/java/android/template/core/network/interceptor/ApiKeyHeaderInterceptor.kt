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

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor for adding an API key to the request headers.
 *
 * This interceptor checks if the request already includes an API key header.
 * If the header is present, it appends the provided API key value to the header.
 *
 * Usage:
 * - Add this interceptor to your OkHttpClient to automatically handle API key injection.
 * Example:
 * ```kotlin
 * val apiKeyInterceptor = ApiKeyHeaderInterceptor("your-api-key")
 * val client = OkHttpClient.Builder()
 *     .addInterceptor(apiKeyInterceptor)
 *     .build()
 * ```
 *
 * @param apiKey The API key value to include in the request headers.
 */
class ApiKeyHeaderInterceptor(
    private val apiKey: String,
) : Interceptor {
    /**
     * Intercepts and modifies the outgoing request to add the API key header if it is present.
     *
     * @param chain The interceptor chain that processes the request and response.
     * @return The modified response after adding the API key header.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val builder = request.newBuilder()
        if (request.header(KEY_API_KEY) == null) {
            builder.header(KEY_API_KEY, apiKey)
        }

        return chain.proceed(builder.build())
    }

    companion object {
        private const val KEY_API_KEY = "apiKey"
        const val HEADER_API_KEY = "$KEY_API_KEY: "
    }
}
