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

package android.template.ui.auth

import android.content.Intent
import android.template.domain.IAuthRepository
import android.template.ui.MainDispatcherRule
import android.template.ui.screens.auth.AuthUIState
import android.template.ui.screens.auth.AuthViewModel
import io.mockk.coEvery
import io.mockk.invoke
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertNotNull

@RunWith(RobolectricTestRunner::class)
class AuthViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    lateinit var viewModel: AuthViewModel

    private val authRepository: IAuthRepository = mockk(relaxed = true)
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        viewModel = AuthViewModel(authRepository)
    }

    @Test
    fun `login should trigger auth intent`() =
        runTest(testDispatcher) {
            val authIntentSlot = slot<(Intent) -> Unit>()
            coEvery {
                authRepository.login(
                    capture(authIntentSlot),
                    any(),
                )
            } answers {
                authIntentSlot.captured.invoke(Intent())
            }

            viewModel.login()

            val result = viewModel.authIntent.filterNotNull().first()

            assertNotNull(result)
        }

    @Test
    fun `handleAuthResponse should update state on success`() =
        runTest(testDispatcher) {
            coEvery { authRepository.handleAuthResponse(any(), any(), any()) } answers {
                secondArg<(String?, String?) -> Unit>().invoke("fakeAccessToken", "fakeRefreshToken")
            }

            viewModel.handleAuthResponse(Intent())
            assert(viewModel.uiState.value is AuthUIState.Success)
        }

    @Test
    fun `handleAuthResponse should update state on error`() =
        runTest {
            val error = Exception("Auth Failed")

            coEvery {
                authRepository.handleAuthResponse(
                    any(),
                    any(),
                    captureLambda(),
                )
            } answers {
                lambda<(Exception?) -> Unit>().invoke(error)
            }

            viewModel.handleAuthResponse(Intent())

            assert(viewModel.uiState.value is AuthUIState.Error)
        }

    @Test
    fun `logout should trigger logout intent`() =
        runTest {
            val logoutIntentSlot = slot<(Intent) -> Unit>()
            coEvery { authRepository.logout(capture(logoutIntentSlot)) } answers {
                logoutIntentSlot.captured.invoke(Intent())
            }

            viewModel.logout()

            val result = viewModel.authIntent.first()
            assertNotNull(result)
        }
}
