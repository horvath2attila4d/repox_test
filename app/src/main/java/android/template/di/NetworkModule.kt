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

package android.template.di

import android.content.Context
import android.template.BuildConfig
import android.template.core.locale.ILanguageProvider
import android.template.core.network.DefaultApi
import android.template.core.network.config.AppCacheConfig
import android.template.core.network.config.ICacheConfig
import android.template.core.network.config.INetworkTimeoutConfig
import android.template.core.network.config.ISslCertValidationUtil
import android.template.core.network.config.NetworkTimeoutConfig
import android.template.core.network.config.SslCertValidationUtil
import android.template.core.network.config.SslCertificatePinningConfig
import android.template.core.network.interceptor.ApiKeyHeaderInterceptor
import android.template.core.network.interceptor.AuthorizationHeaderInterceptor
import android.template.core.network.interceptor.CacheHeaderInterceptor
import android.template.core.network.interceptor.LanguageHeaderInterceptor
import android.template.core.network.interceptor.TokenRefreshResult
import android.template.core.network.interceptor.VersionInfoHeaderInterceptor
import android.template.core.network.okhttp.IOkHttpClientProvider
import android.template.core.network.okhttp.OkHttpClientProvider
import android.template.core.network.retrofit.IRetrofitProvider
import android.template.core.network.retrofit.RetrofitProvider
import android.template.data.local.datastore.ITokenProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.CertificatePinner
import okhttp3.CipherSuite
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.TlsVersion
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.X509TrustManager

@Suppress("TooManyFunctions", "MaxLineLength")
@Module
@InstallIn(SingletonComponent::class)
class NetworkModule {
    @Provides
    fun provideOkHttpClientProvider(): IOkHttpClientProvider = OkHttpClientProvider()

    @Provides
    fun provideApiKeyHeaderInterceptor(): ApiKeyHeaderInterceptor = ApiKeyHeaderInterceptor(BuildConfig.API_KEY)

    @Provides
    fun provideAuthorizationHeaderInterceptor(
        tokenProvider: ITokenProvider,
        refreshToken: suspend () -> TokenRefreshResult,
    ): AuthorizationHeaderInterceptor =
        AuthorizationHeaderInterceptor(
            tokenProvider,
            refreshToken,
        )

    @Provides
    fun provideCacheHeaderInterceptor(): CacheHeaderInterceptor = CacheHeaderInterceptor()

    @Provides
    fun provideLanguageHeaderInterceptor(languageProvider: ILanguageProvider): LanguageHeaderInterceptor = LanguageHeaderInterceptor(languageProvider)

    @Provides
    fun provideVersionInfoHeaderInterceptor(): VersionInfoHeaderInterceptor = VersionInfoHeaderInterceptor(BuildConfig.VERSION_NAME)

    @Provides
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    @Provides
    @Singleton
    fun provideNetworkTimeoutConfig(): INetworkTimeoutConfig = NetworkTimeoutConfig

    @Provides
    @Singleton
    fun provideConnectionSpec(): ConnectionSpec =
        ConnectionSpec
            .Builder(ConnectionSpec.MODERN_TLS)
            .tlsVersions(TlsVersion.TLS_1_2)
            .cipherSuites(
                CipherSuite.TLS_RSA_WITH_AES_256_GCM_SHA384,
                CipherSuite.TLS_RSA_WITH_AES_256_CBC_SHA256,
                CipherSuite.TLS_RSA_WITH_AES_256_CBC_SHA,
                CipherSuite.TLS_RSA_WITH_AES_128_GCM_SHA256,
                CipherSuite.TLS_RSA_WITH_AES_128_CBC_SHA256,
                CipherSuite.TLS_RSA_WITH_AES_128_CBC_SHA,
                CipherSuite.TLS_RSA_WITH_3DES_EDE_CBC_SHA,
                CipherSuite.TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,
            ).build()

    @Provides
    @Singleton
    fun provideCertificatePinner(): CertificatePinner =
        CertificatePinner
            .Builder()
            .apply {
                if (SslCertificatePinningConfig.hostname.isNotEmpty()) {
                    SslCertificatePinningConfig.publicKeys.forEach {
                        add(SslCertificatePinningConfig.hostname, it)
                    }
                }
            }.build()

    @Provides
    @Singleton
    fun provideSslCertValidationUtil(): ISslCertValidationUtil = SslCertValidationUtil()

    @Provides
    fun provideX509TrustManager(sslCertValidationUtil: ISslCertValidationUtil): X509TrustManager = sslCertValidationUtil.getTrustManager()

    @Provides
    fun provideSSLSocketFactory(sslCertValidationUtil: ISslCertValidationUtil): SSLSocketFactory = sslCertValidationUtil.getSslSocketFactory()

    @Provides
    fun provideHostnameVerifier(sslCertValidationUtil: ISslCertValidationUtil): HostnameVerifier = sslCertValidationUtil.getHostnameVerifier()

    @Provides
    fun provideAppCacheConfig(
        @ApplicationContext context: Context,
    ): ICacheConfig = AppCacheConfig(context)

    @Suppress("LongParameterList")
    @Provides
    @Named(DEFAULT)
    @Singleton
    fun provideDefaultOkHttpClient(
        okHttpClientProvider: OkHttpClientProvider,
        certificatePinner: CertificatePinner,
        connectionSpec: ConnectionSpec,
        sslSocketFactory: SSLSocketFactory,
        x509TrustManager: X509TrustManager,
        hostnameVerifier: HostnameVerifier,
        networkTimeoutConfig: NetworkTimeoutConfig,
        versionInfoHeaderInterceptor: VersionInfoHeaderInterceptor,
        languageHeaderInterceptor: LanguageHeaderInterceptor,
        authorizationHeaderInterceptor: AuthorizationHeaderInterceptor,
        httpLoggingInterceptor: HttpLoggingInterceptor,
        apiKeyHeaderInterceptor: ApiKeyHeaderInterceptor,
        cacheHeaderInterceptor: CacheHeaderInterceptor,
        cacheConfig: AppCacheConfig,
    ): OkHttpClient {
        val interceptors = mutableListOf(
            apiKeyHeaderInterceptor,
            versionInfoHeaderInterceptor,
            languageHeaderInterceptor,
            cacheHeaderInterceptor,
            authorizationHeaderInterceptor,
        )

        if (BuildConfig.DEBUG) {
            interceptors.add(httpLoggingInterceptor)
        }

        return okHttpClientProvider.provideOkHttp(
            interceptors = interceptors,
            cache = cacheConfig,
            certificatePinner = certificatePinner,
            connectionSpec = connectionSpec,
            sslSocketFactory = sslSocketFactory,
            x509TrustManager = x509TrustManager,
            hostnameVerifier = hostnameVerifier,
            networkTimeouts = networkTimeoutConfig,
            followRedirects = true,
        )
    }

    @Suppress("LongParameterList")
    @Provides
    @Named(LOG_DISABLED)
    @Singleton
    fun provideLogDisabledOkHttpClient(
        okHttpClientProvider: OkHttpClientProvider,
        certificatePinner: CertificatePinner,
        connectionSpec: ConnectionSpec,
        sslSocketFactory: SSLSocketFactory,
        x509TrustManager: X509TrustManager,
        hostnameVerifier: HostnameVerifier,
        networkTimeoutConfig: NetworkTimeoutConfig,
        versionInfoHeaderInterceptor: VersionInfoHeaderInterceptor,
        languageHeaderInterceptor: LanguageHeaderInterceptor,
        authorizationHeaderInterceptor: AuthorizationHeaderInterceptor,
        apiKeyHeaderInterceptor: ApiKeyHeaderInterceptor,
        cacheHeaderInterceptor: CacheHeaderInterceptor,
        cacheConfig: AppCacheConfig,
    ): OkHttpClient {
        val interceptors = mutableListOf(
            apiKeyHeaderInterceptor,
            versionInfoHeaderInterceptor,
            languageHeaderInterceptor,
            cacheHeaderInterceptor,
            authorizationHeaderInterceptor,
        )

        return okHttpClientProvider.provideOkHttp(
            interceptors = interceptors,
            cache = cacheConfig,
            certificatePinner = certificatePinner,
            connectionSpec = connectionSpec,
            sslSocketFactory = sslSocketFactory,
            x509TrustManager = x509TrustManager,
            hostnameVerifier = hostnameVerifier,
            networkTimeouts = networkTimeoutConfig,
            followRedirects = true,
        )
    }

    @Provides
    @Singleton
    fun provideRetrofitProvider(): IRetrofitProvider = RetrofitProvider()

    @Provides
    @Named(DEFAULT)
    @Singleton
    fun provideDefaultRetrofit(
        retrofitProvider: IRetrofitProvider,
        json: Json,
        @Named(DEFAULT) okHttpClient: OkHttpClient,
    ): Retrofit =
        retrofitProvider.provideRetrofit(
            BuildConfig.BASE_URL,
            json,
            okHttpClient,
        )

    @Provides
    @Named(LOG_DISABLED)
    @Singleton
    fun provideLogDisabledRetrofit(
        retrofitProvider: IRetrofitProvider,
        json: Json,
        @Named(LOG_DISABLED) okHttpClient: OkHttpClient,
    ): Retrofit =
        retrofitProvider.provideRetrofit(
            BuildConfig.BASE_URL,
            json,
            okHttpClient,
        )

    @Provides
    @Singleton
    fun provideRepoxApi(retrofit: Retrofit): DefaultApi = retrofit.create(DefaultApi::class.java)

    @Provides
    @Singleton
    fun provideJsonSerializer(): Json =
        Json {
            isLenient = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    companion object {
        private const val DEFAULT = "default"
        private const val LOG_DISABLED = "log_disabled"
    }
}
