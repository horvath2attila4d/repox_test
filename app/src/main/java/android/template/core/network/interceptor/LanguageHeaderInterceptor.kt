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

import android.template.core.locale.ILanguageProvider
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * Interceptor for adding the "Accept-Language" header to outgoing HTTP requests.
 * Ensures the server receives the client's language preference.
 *
 * @param languageProvider Provides the current language code to include in the header.
 */
class LanguageHeaderInterceptor
    @Inject
    constructor(
        private val languageProvider: ILanguageProvider,
    ) : Interceptor {
        /**
         * Intercepts each HTTP request and adds the "Accept-Language" header
         * if it is not already present or if it is empty.
         *
         * @param chain The OkHttp request chain.
         * @return The HTTP response after applying the modifications.
         */
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()

            val builder = request.newBuilder()
            val header = request.header(KEY_ACCEPT_LANGUAGE)
            if (header.isNullOrEmpty()) {
                val (name, value) = getAcceptLanguageHeaderNameAndValue(languageProvider)
                builder.header(name, value)
            }

            return chain.proceed(builder.build())
        }

        companion object {
            const val KEY_ACCEPT_LANGUAGE = "Accept-Language"
            const val HEADER_ACCEPT_LANGUAGE = "$KEY_ACCEPT_LANGUAGE: "

            /**
             * Generates the name and value pair for the "Accept-Language" header.
             *
             * @param languageProvider The provider used to retrieve the language code.
             * @return A pair consisting of the header name and value.
             */
            @Suppress("MaxLineLength")
            fun getAcceptLanguageHeaderNameAndValue(languageProvider: ILanguageProvider) = KEY_ACCEPT_LANGUAGE to languageProvider.getLanguageCode()
        }
    }
