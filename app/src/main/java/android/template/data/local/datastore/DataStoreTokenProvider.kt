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

package android.template.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementation of a token provider and token manager using Jetpack DataStore.
 *
 * This class is responsible for managing JWT tokens in a persistent and asynchronous way
 * using Jetpack DataStore. It provides functionality to:
 * - Retrieve the token (`getToken`).
 * - Save a new token (`saveToken`).
 * - Clear the stored token (`clearToken`).
 *
 * Implements:
 * - `ITokenProvider`: Provides the ability to retrieve tokens.
 * - `ITokenManager`: Provides functionality to save and clear tokens.
 *
 * @param dataStore The DataStore instance used for storing token preferences.
 */
class DataStoreTokenProvider
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) : ITokenProvider {
        companion object {
            private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        }

        /**
         * Retrieves the JWT token stored in DataStore.
         *
         * - Uses a `TOKEN_KEY` to retrieve the token from DataStore preferences.
         * - Returns the token as a nullable string (`String?`).
         * - The `firstOrNull` function ensures that the flow is collected only once and emits the first value.
         *
         * @return The stored JWT token, or `null` if no token is found.
         */
        override fun getToken(): Flow<String?> =
            dataStore.data
                .map { preferences ->
                    preferences[TOKEN_KEY]
                }

        /**
         * Saves a new JWT token to DataStore.
         *
         * - Updates the DataStore preferences by associating the `TOKEN_KEY` with the given token.
         *
         * @param token The JWT token to be saved.
         */
        override suspend fun saveToken(token: String) {
            dataStore.edit { preferences ->
                preferences[TOKEN_KEY] = token
            }
        }

        /**
         * Clears the stored JWT token from DataStore.
         *
         * - Removes the token associated with the `TOKEN_KEY` from DataStore preferences.
         */
        override suspend fun clearToken() {
            dataStore.edit { preferences ->
                preferences.remove(TOKEN_KEY)
            }
        }
    }
