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

package android.template.ui.screens.auth

import android.content.Intent
import android.template.domain.IAuthRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthUIState {
    data object Idle : AuthUIState

    data class Success(
        val token: String,
    ) : AuthUIState

    data object Error : AuthUIState
}

@HiltViewModel
class AuthViewModel
    @Inject
    constructor(
        private val authRepository: IAuthRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<AuthUIState>(AuthUIState.Idle)
        val uiState = _uiState.asStateFlow()

        private val _authIntent = MutableStateFlow<Intent?>(null)
        val authIntent: StateFlow<Intent?> = _authIntent.asStateFlow()

        init {
            // Collect the token flow and update UI state accordingly
            viewModelScope.launch {
                authRepository.getToken().collect { token ->
                    _uiState.value = if (token != null) {
                        AuthUIState.Success(token)
                    } else {
                        AuthUIState.Idle
                    }
                }
            }
        }

        fun login() =
            viewModelScope.launch {
                authRepository.login(
                    onAuthIntent = { intent ->
                        _authIntent.value = intent
                    },
                    onError = {
                        _uiState.value = AuthUIState.Error
                    },
                )
            }

        fun handleAuthResponse(data: Intent?) =
            viewModelScope.launch {
                authRepository.handleAuthResponse(
                    data,
                    onSuccess = { accessToken, _ ->
                        _uiState.value =
                            if (accessToken != null) {
                                AuthUIState.Success(accessToken)
                            } else {
                                AuthUIState.Error
                            }
                    },
                    onError = {
                        _uiState.value = AuthUIState.Error
                    },
                )
            }

        fun logout() =
            viewModelScope.launch {
                authRepository.logout { intent ->
                    _authIntent.value = intent
                }
            }

        companion object {
            const val TAG = "AuthViewModel"
        }
    }
