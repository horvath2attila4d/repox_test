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

package android.template.data.local

import android.content.Context
import android.template.R
import android.template.core.logging.error
import android.template.domain.IResourceProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResourceProvider
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : IResourceProvider {
        companion object {
            private const val TAG = "ResourceProvider"
        }

        override fun getString(resId: Int): String = context.getString(resId)

        override fun getString(
            resId: Int,
            vararg formatArgs: Any,
        ): String = context.getString(resId, *formatArgs)

        override fun getIdentifier(
            name: String,
            defType: String,
        ): Int {
            return try {
                val resClass = when (defType) {
                    "drawable" -> R.drawable::class
                    "string" -> R.string::class
                    "color" -> R.color::class
                    else -> return 0
                }
                resClass.java.getDeclaredField(name).getInt(null)
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                Timber.error(
                    tag = TAG,
                    message = "Resource identifier lookup failed for name: $name, type: $defType",
                    throwable = e,
                )
                0
            }
        }
    }
