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

package android.template.domain

interface IResourceProvider {
    /**
     * Gets a string resource by its resource ID.
     *
     * @param resId The resource ID of the string.
     * @return The string resource.
     */
    fun getString(resId: Int): String

    /**
     * Gets a string resource by its resource ID with format arguments.
     *
     * @param resId The resource ID of the string.
     * @param formatArgs Format arguments for the string.
     * @return The formatted string resource.
     */
    fun getString(
        resId: Int,
        vararg formatArgs: Any,
    ): String

    /**
     * Gets a resource identifier for a resource name.
     *
     * @param name The name of the resource.
     * @param defType The type of the resource (e.g., "string", "drawable").
     * @return The resource identifier, or 0 if not found.
     */
    fun getIdentifier(
        name: String,
        defType: String,
    ): Int
}
