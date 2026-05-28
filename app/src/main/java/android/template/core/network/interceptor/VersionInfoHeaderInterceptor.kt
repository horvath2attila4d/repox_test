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
 * Interceptor for adding version information to the request headers.
 *
 * This interceptor checks if the request includes the `Version-Info` header.
 * If the header is present, it appends version-specific information to the header.
 * The version information includes the platform (`android`) and the app's version.
 *
 * Usage:
 * - Add this interceptor to your OkHttpClient to automatically include version information in requests.
 * Example:
 * ```kotlin
 * val versionInterceptor = VersionInfoHeaderInterceptor("1.0.0")
 * val client = OkHttpClient.Builder()
 *     .addInterceptor(versionInterceptor)
 *     .build()
 * ```
 *
 * @param version The version string of the application (e.g., "1.0.0").
 */
class VersionInfoHeaderInterceptor(
    private val version: String,
) : Interceptor {
    /**
     * Intercepts and modifies the outgoing request to add the version information header if present.
     *
     * @param chain The interceptor chain that processes the request and response.
     * @return The modified response after adding the version information header.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val builder = request.newBuilder()
        if (request.header(KEY_VERSION_INFO) == null) {
            val (name, value) = getVersionInfoHeaderNameAndValue(version)
            builder.header(name, value)
        }
        return chain.proceed(builder.build())
    }

    companion object {
        private const val KEY_VERSION_INFO = "Version-Info"
        private const val VERSION_INFO = "Platform=android; Version="
        const val HEADER_VERSION_INFO = "$KEY_VERSION_INFO: "

        /**
         * Generates the `Version-Info` header name and value.
         *
         * @param version The version string of the application.
         * @return A pair containing the header name and its value with appended version information.
         */
        @Suppress("MaxLineLength")
        fun getVersionInfoHeaderNameAndValue(version: String): Pair<String, String> = KEY_VERSION_INFO to VERSION_INFO + version
    }
}
