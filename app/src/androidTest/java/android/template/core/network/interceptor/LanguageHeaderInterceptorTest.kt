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
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LanguageHeaderInterceptorTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var languageProvider: ILanguageProvider
    private lateinit var okHttpClient: OkHttpClient

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        // Mocking the language provider to return a test language code
        languageProvider = object : ILanguageProvider {
            override fun getLanguageCode(): String = "en-US"
        }

        // Building an OkHttpClient with LanguageHeaderInterceptor
        okHttpClient = OkHttpClient
            .Builder()
            .addInterceptor(LanguageHeaderInterceptor(languageProvider))
            .build()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun languageHeaderInterceptorAddsAcceptLanguageHeader() {
        // Enqueue a mock response
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Make a request
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val recordedRequest = mockWebServer.takeRequest()
        val languageHeader = recordedRequest.getHeader("Accept-Language")

        // Assertions
        assertEquals(200, response.code)
        assertEquals("en-US", languageHeader)
    }

    @Test
    fun languageHeaderInterceptorDoesNotOverwriteExistingAcceptLanguageHeader() {
        // Enqueue a mock response
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Create a request with an existing Accept-Language header
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .header("Accept-Language", "fr-FR")
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val recordedRequest = mockWebServer.takeRequest()
        val languageHeader = recordedRequest.getHeader("Accept-Language")

        // Assertions
        assertEquals(200, response.code)
        assertEquals("fr-FR", languageHeader) // Existing header should remain unchanged
    }
}
