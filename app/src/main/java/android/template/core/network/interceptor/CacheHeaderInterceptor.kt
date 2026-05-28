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

import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit

/**
 * Interceptor to control caching behavior for HTTP requests.
 *
 * This interceptor checks the `Cache-Control` header in the request and determines whether
 * to allow caching or bypass it. If caching is allowed, it adds a `Cache-Control` header with
 * a maximum age to the request.
 */
class CacheHeaderInterceptor : Interceptor {
    /**
     * Intercepts and modifies outgoing requests based on caching rules.
     *
     * @param chain The interceptor chain that processes the request and response.
     * @return The response, either cached or retrieved from the network.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val builder = request.newBuilder()

        val shouldUseCache = request.header(CACHE_CONTROL_HEADER) != CACHE_CONTROL_NO_CACHE
        return if (!shouldUseCache) {
            chain.proceed(request)
        } else {
            val cacheControl = CacheControl
                .Builder()
                .maxAge(CACHE_MAX_AGE_IN_MINS, TimeUnit.MINUTES)
                .build()
            chain.proceed(
                builder.header(CACHE_CONTROL_HEADER, cacheControl.toString()).build(),
            )
        }
    }

    companion object {
        const val CACHE_CONTROL_HEADER = "Cache-Control"
        const val CACHE_CONTROL_NO_CACHE = "no-cache"
        private const val CACHE_MAX_AGE_IN_MINS = 10
    }
}
