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

package android.template.core.locale

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Implementation of ILanguageProvider to provide the current language code.
 * This class retrieves the device's current language from the system's configuration.
 *
 * @param context Application context for accessing resources.
 */
class LanguageProvider
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : ILanguageProvider {
        /**
         * Retrieves the language code of the current locale.
         * Example output: "en", "fr", etc.
         *
         * @return The language code as a String.
         */
        override fun getLanguageCode(): String =
            context.resources.configuration.locales[0]
                .language
    }
