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
import android.template.mock.MockTokenProvider
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthorizationHeaderInterceptorTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var tokenProvider: ITokenProvider
    private lateinit var interceptor: AuthorizationHeaderInterceptor
    private lateinit var okHttpClient: OkHttpClient

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        // Mock token provider
        tokenProvider = MockTokenProvider().apply {
            setToken("initial_token") // Set the initial token for testing
        }

        // Mock refreshToken function
        val refreshToken: suspend () -> TokenRefreshResult = {
            (tokenProvider as MockTokenProvider).setToken("refreshed_token")
            TokenRefreshResult.Success
        }

        // Build the interceptor
        interceptor = AuthorizationHeaderInterceptor(tokenProvider, refreshToken)

        // Build OkHttpClient with the interceptor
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
    fun addsAuthorizationHeaderIfTokenIsAvailable() {
        // Enqueue a mock response
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Create a request
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val recordedRequest = mockWebServer.takeRequest()
        val authHeader = recordedRequest.getHeader("Authorization")

        // Assertions
        assertEquals(200, response.code)
        assertEquals("Bearer initial_token", authHeader)
    }

    @Test
    fun refreshesTokenAndRetriesRequestOnHTTP401() {
        // Enqueue a 401 response and a successful response after refresh
        mockWebServer.enqueue(MockResponse().setResponseCode(401))
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Create a request
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val firstRequest = mockWebServer.takeRequest() // First request
        val secondRequest = mockWebServer.takeRequest() // Retried request

        // Assertions
        assertEquals(200, response.code) // Final response should be successful
        assertEquals("Bearer initial_token", firstRequest.getHeader("Authorization"))
        assertEquals("Bearer refreshed_token", secondRequest.getHeader("Authorization"))
    }

    @Test
    fun handlesForcedLogoutOnTokenRefreshFailure() {
        // Mock refreshToken to return ForcedLogout
        val refreshToken: suspend () -> TokenRefreshResult = { TokenRefreshResult.ForcedLogout }
        interceptor = AuthorizationHeaderInterceptor(tokenProvider, refreshToken)
        okHttpClient = OkHttpClient.Builder().addInterceptor(interceptor).build()

        // Enqueue a 401 response
        mockWebServer.enqueue(MockResponse().setResponseCode(401))

        // Create a request
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Assertions
        assertEquals(401, response.code) // Response code remains 401
        assertTrue(response.body?.string()?.contains("Forced logout") == true) // Custom body message
    }

    @Test
    fun proceedsWithoutAuthorizationHeaderIfNoTokenIsAvailable() {
        // Clear the token
        (tokenProvider as MockTokenProvider).setToken(null)

        // Enqueue a mock response
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        // Create a request
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Verify the request sent to the server
        val recordedRequest = mockWebServer.takeRequest()
        val authHeader = recordedRequest.getHeader("Authorization")

        // Assertions
        assertEquals(200, response.code)
        assertEquals(null, authHeader) // No Authorization header should be present
    }

    @Test
    fun doesNotRetryRequestIfTokenRefreshFails() {
        // Mock refreshToken to return Failure
        val refreshToken: suspend () -> TokenRefreshResult = { TokenRefreshResult.Failure("failed to refresh token") }
        interceptor = AuthorizationHeaderInterceptor(tokenProvider, refreshToken)
        okHttpClient = OkHttpClient.Builder().addInterceptor(interceptor).build()

        // Enqueue a 401 response
        mockWebServer.enqueue(MockResponse().setResponseCode(401))

        // Create a request
        val request = Request
            .Builder()
            .url(mockWebServer.url("/test"))
            .build()

        val response: Response = okHttpClient.newCall(request).execute()

        // Assertions
        assertEquals(401, response.code) // Response code remains 401
    }
}
