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

package android.template.mock

import android.template.data.local.datastore.ITokenProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MockTokenProvider : ITokenProvider {
    private var token: String? = null

    override fun getToken(): Flow<String?> =
        flow {
            token
        }

    /**
     * Sets the token to simulate different scenarios in tests.
     *
     * @param newToken The new token to be returned by getToken().
     */
    fun setToken(newToken: String?) {
        token = newToken
    }

    override suspend fun clearToken() {
        token = null
    }

    override suspend fun saveToken(token: String) {
        this.token = token
    }
}
