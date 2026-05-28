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

package android.template.core.network.config

import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class SslCertValidationUtil : ISslCertValidationUtil {
    @Suppress("TrustAllX509TrustManager", "CustomX509TrustManager")
    override fun getTrustManager(): X509TrustManager =
        object : X509TrustManager {
            override fun checkClientTrusted(
                chain: Array<out X509Certificate>?,
                authType: String?,
            ) {
                // Don't validate cert chain for client
            }

            override fun checkServerTrusted(
                chain: Array<out X509Certificate>?,
                authType: String?,
            ) {
                // Don't validate cert chain for server
            }

            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }

    override fun getSslSocketFactory(): SSLSocketFactory {
        // Create a trust manager that does not validate certificate chains
        val trustManagers: Array<TrustManager> = arrayOf(getTrustManager())

        // Install the all-trusting trust manager
        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustManagers, SecureRandom())

        // Create an ssl socket factory with our all-trusting manager
        return sslContext.socketFactory
    }

    override fun getHostnameVerifier(): HostnameVerifier = HostnameVerifier { _, _ -> true }
}
