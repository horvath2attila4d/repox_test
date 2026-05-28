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

package android.template.core.network.okhttp

import android.template.core.network.config.ICacheConfig
import android.template.core.network.config.INetworkTimeoutConfig
import okhttp3.CertificatePinner
import okhttp3.ConnectionSpec
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.X509TrustManager

class OkHttpClientProvider : IOkHttpClientProvider {
    @Suppress("LongParameterList")
    override fun provideOkHttp(
        interceptors: List<Interceptor>,
        cache: ICacheConfig?,
        certificatePinner: CertificatePinner,
        connectionSpec: ConnectionSpec,
        sslSocketFactory: SSLSocketFactory,
        x509TrustManager: X509TrustManager,
        hostnameVerifier: HostnameVerifier,
        networkTimeouts: INetworkTimeoutConfig,
        followRedirects: Boolean,
    ): OkHttpClient {
        val okHttpClientBuilder = OkHttpClient().newBuilder()

        okHttpClientBuilder.cache(cache?.cache)

        interceptors.iterator().forEach { interceptor ->
            okHttpClientBuilder.addInterceptor(interceptor)
        }

        okHttpClientBuilder.certificatePinner(certificatePinner)
        okHttpClientBuilder.connectionSpecs(listOf(connectionSpec))

        okHttpClientBuilder.sslSocketFactory(sslSocketFactory, x509TrustManager)
        okHttpClientBuilder.hostnameVerifier(hostnameVerifier)

        okHttpClientBuilder.callTimeout(networkTimeouts.call, TimeUnit.MILLISECONDS)
        okHttpClientBuilder.connectTimeout(networkTimeouts.connect, TimeUnit.MILLISECONDS)
        okHttpClientBuilder.readTimeout(networkTimeouts.read, TimeUnit.MILLISECONDS)
        okHttpClientBuilder.writeTimeout(networkTimeouts.write, TimeUnit.MILLISECONDS)

        okHttpClientBuilder.followRedirects(followRedirects)

        return okHttpClientBuilder.build()
    }
}
