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
import android.template.core.common.AppDispatchers.IO
import android.template.core.common.Dispatcher
import android.template.data.local.datastore.ITokenProvider
import android.template.data.repository.AuthRepository
import android.template.domain.IAuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RepositoryModule {
    @Provides
    @Singleton
    fun provideAuthRepository(
        tokenProvider: ITokenProvider,
        @ApplicationContext context: Context,
        @Dispatcher(IO) coroutineDispatcher: CoroutineDispatcher,
    ): IAuthRepository = AuthRepository(tokenProvider, context, coroutineDispatcher)
}
