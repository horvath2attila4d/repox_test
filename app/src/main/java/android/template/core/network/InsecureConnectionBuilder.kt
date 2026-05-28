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

package android.template.core.network

import android.net.Uri
import net.openid.appauth.connectivity.ConnectionBuilder
import java.net.HttpURLConnection
import java.net.URL

/**
 * Custom [ConnectionBuilder] that allows cleartext (HTTP) connections.
 *
 * ⚠️ **Warning:** This should only be used for local development and testing purposes.
 * Allowing cleartext traffic poses a security risk and must never be used in production builds.
 *
 * Use this with AppAuth's `AuthorizationServiceConfiguration.fetchFromIssuer()` and
 * `AuthorizationService` to bypass HTTPS enforcement.
 */
object InsecureConnectionBuilder : ConnectionBuilder {
    /**
     * Opens an [HttpURLConnection] to the provided [uri] with redirects disabled.
     *
     * @param uri The URI to open a connection to.
     * @return An [HttpURLConnection] allowing HTTP (insecure) connections.
     */
    override fun openConnection(uri: Uri): HttpURLConnection {
        val url = URL(uri.toString())
        val connection = url.openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = false
        return connection
    }
}
