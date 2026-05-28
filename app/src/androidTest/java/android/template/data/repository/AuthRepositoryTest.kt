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

package android.template.data.repository

import android.content.Context
import android.content.Intent
import android.template.mock.MockTokenProvider
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {
    private lateinit var authRepository: AuthRepository
    private lateinit var mockTokenProvider: MockTokenProvider
    private lateinit var context: Context
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        mockTokenProvider = MockTokenProvider()
        authRepository = AuthRepository(mockTokenProvider, context, testDispatcher)
    }

    @Test
    fun loginShouldStartAuthenticationFlow() =
        runTest(testDispatcher) {
            authRepository.login(
                onAuthIntent = { intent ->
                    assertNotNull(intent)
                },
                onError = {
                    fail("Login failed")
                },
            )
        }

    @Test
    fun handleAuthResponseShouldSaveTokensOnSuccess() =
        runTest(testDispatcher) {
            val testIntent = Intent()
            authRepository.handleAuthResponse(
                testIntent,
                onSuccess = { accessToken, refreshToken ->
                    assertEquals("fakeAccessToken", accessToken)
                    assertEquals("fakeRefreshToken", refreshToken)
                },
                onError = {
                    fail("Auth failed")
                },
            )
        }

    @Test
    fun refreshTokenShouldUpdateStoredAccessToken() =
        runTest(testDispatcher) {
            mockTokenProvider.saveToken("fakeRefreshToken")
            authRepository.refreshToken(
                onSuccess = { newToken ->
                    assertEquals("fakeAccessToken", newToken)
                },
                onError = {
                    fail("Token refresh failed")
                },
            )
        }

    @Test
    fun logoutShouldClearTokensAndOpenLogoutIntent() =
        runTest(testDispatcher) {
            authRepository.logout { intent ->
                assertNotNull(intent)
            }
            assertNull(mockTokenProvider.getToken())
        }
}
