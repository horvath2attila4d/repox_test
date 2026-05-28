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

package android.template.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.ConnectivityManager.NetworkCallback
import android.net.Network
import android.net.NetworkCapabilities
import android.template.core.common.AppDispatchers
import android.template.core.common.Dispatcher
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectionObserver
    @Inject
    constructor(
        @ApplicationContext val context: Context,
        @Dispatcher(AppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    ) : IConnectionObserver {
        // Use lazy initialization for ConnectivityManager to avoid unnecessary system service lookup
        private val connectivityManager by lazy {
            ContextCompat.getSystemService(context, ConnectivityManager::class.java)!!
        }

        override val isOnline: Flow<Boolean> =
            callbackFlow {
                // Get initial network connection state
                val initialState = getCurrentNetworkState()
                trySend(initialState)

                // Create network callback to observe connectivity changes
                val callback =
                    object : NetworkCallback() {
                        override fun onCapabilitiesChanged(
                            network: Network,
                            networkCapabilities: NetworkCapabilities,
                        ) {
                            // Emit connection state when network capabilities change
                            trySend(networkCapabilities.hasValidatedCapability())
                        }

                        override fun onUnavailable() {
                            // Network unavailable, signal disconnected
                            trySend(false)
                        }

                        override fun onLost(network: Network) {
                            // Network lost, signal disconnected
                            trySend(false)
                        }

                        override fun onAvailable(network: Network) {
                            // Network available, signal connected
                            trySend(true)
                        }
                    }

                // Register network callback to monitor connectivity
                connectivityManager.registerDefaultNetworkCallback(callback)

                // Ensure callback is unregistered when flow is closed
                awaitClose {
                    connectivityManager.unregisterNetworkCallback(callback)
                }
            }.flowOn(ioDispatcher)
                .conflate()

        // Helper method to check current network validation state
        private fun getCurrentNetworkState(): Boolean {
            val activeNetwork = connectivityManager.activeNetwork
            return activeNetwork?.let { network ->
                connectivityManager
                    .getNetworkCapabilities(network)
                    ?.hasValidatedCapability() == true
            } ?: false
        }

        // Extension function to simplify network capability check
        @Suppress("MaxLineLength")
        private fun NetworkCapabilities.hasValidatedCapability(): Boolean = hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
