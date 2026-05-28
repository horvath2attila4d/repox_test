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
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class CacheHeaderInterceptorTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var okHttpClient: OkHttpClient

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        // Build OkHttpClient with CacheInterceptor
        val cacheInterceptor = CacheHeaderInterceptor()
        okHttpClient = OkHttpClient
            .Builder()
            .addInterceptor(cacheInterceptor)
            .build()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun doesNotAddCacheControlHeaderIfNoCacheIsSpecified() {
        // Enqueue a mock response
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Create a request with Cache-Control set to no-cache
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .header(CacheHeaderInterceptor.CACHE_CONTROL_HEADER, CacheHeaderInterceptor.CACHE_CONTROL_NO_CACHE)
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val recordedRequest = mockWebServer.takeRequest()
        val cacheControlHeader = recordedRequest.getHeader(CacheHeaderInterceptor.CACHE_CONTROL_HEADER)

        // Assertions
        assertEquals(200, response.code)
        assertEquals("no-cache", cacheControlHeader)
    }

    @Test
    fun addsCacheControlHeaderIfCachingIsAllowed() {
        // Enqueue a mock response
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Create a request without the no-cache header
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val recordedRequest = mockWebServer.takeRequest()
        val cacheControlHeader = recordedRequest.getHeader(CacheHeaderInterceptor.CACHE_CONTROL_HEADER)

        // Build the expected Cache-Control header value
        val expectedCacheControl = CacheControl
            .Builder()
            .maxAge(10, TimeUnit.MINUTES)
            .build()
            .toString()

        // Assertions
        assertEquals(200, response.code)
        assertEquals(expectedCacheControl, cacheControlHeader)
    }
}
