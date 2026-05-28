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
import java.time.format.DateTimeFormatter

/**
 * Provides daily log file rotation based on the date.
 *
 * @param dateTimeFormatter Formatter for the log file date tag.
 * @param logFileNamePrefix Prefix for the log file name.
 * @param logFileExtension Extension for the log file.
 */
class DailyLogRotation(
    private val dateTimeFormatter: DateTimeFormatter = DEFAULT_FORMATTER,
    logFileNamePrefix: String = DEFAULT_LOG_FILE_NAME_PREFIX,
    logFileExtension: String = DEFAULT_LOG_FILE_EXTENSION,
) : LogNameProvider(logFileNamePrefix, logFileExtension) {
    /**
     * Generates a file tag based on the given date and time.
     *
     * @param dateTime The date and time for the log file.
     * @return A formatted string representing the file tag.
     */
    override fun getFileTag(dateTime: LocalDateTime): String = dateTimeFormatter.format(dateTime)!!

    companion object {
        private val DEFAULT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }
}
