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

package android.template.core.logging.logname

import java.time.LocalDateTime

/**
 * Abstract class for defining log file naming behavior.
 *
 * @param logFileNamePrefix Prefix for the log file name.
 * @param logFileExtension Extension for the log file.
 */
abstract class LogNameProvider(
    private val logFileNamePrefix: String,
    private val logFileExtension: String,
) {
    /**
     * Generates the full file name based on the given date and time.
     *
     * @param dateTime The date and time for the log file.
     * @return The complete file name.
     */
    fun getFileName(dateTime: LocalDateTime?): String {
        val fileTag = getFileTag(dateTime ?: LocalDateTime.now())
        return "${logFileNamePrefix}$fileTag.$logFileExtension"
    }

    /**
     * Abstract method to generate a file tag based on the given date and time.
     *
     * @param dateTime The date and time for the log file.
     * @return A formatted string representing the file tag.
     */
    abstract fun getFileTag(dateTime: LocalDateTime): String

    companion object {
        const val DEFAULT_LOG_FILE_NAME_PREFIX = "app_logs_"
        const val DEFAULT_LOG_FILE_EXTENSION = "log"
    }
}
