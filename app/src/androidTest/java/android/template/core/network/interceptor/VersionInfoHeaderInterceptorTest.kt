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

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class VersionInfoHeaderInterceptorTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var okHttpClient: OkHttpClient
    private val version = "1.0.0" // Example version

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        // Build OkHttpClient with VersionInfoHeaderInterceptor
        val interceptor = VersionInfoHeaderInterceptor(version)
        okHttpClient = OkHttpClient
            .Builder()
            .addInterceptor(interceptor)
            .build()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun addsVersionInfoHeaderIfNotPresent() {
        // Enqueue a mock response
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Create a request without the Version-Info header
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val recordedRequest = mockWebServer.takeRequest()
        val versionInfoHeader = recordedRequest.getHeader("Version-Info")

        // Assertions
        assertEquals(200, response.code)
        assertEquals("Platform=android; Version=1.0.0", versionInfoHeader)
    }

    @Test
    fun doesNotOverwriteExistingVersionInfoHeader() {
        // Enqueue a mock response
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Create a request with an existing Version-Info header
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .header("Version-Info", "Platform=android; Version=2.0.0")
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val recordedRequest = mockWebServer.takeRequest()
        val versionInfoHeader = recordedRequest.getHeader("Version-Info")

        // Assertions
        assertEquals(200, response.code)
        assertEquals("Platform=android; Version=2.0.0", versionInfoHeader) // Existing header should not be overwritten
    }
}
