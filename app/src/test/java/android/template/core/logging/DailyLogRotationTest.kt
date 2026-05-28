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

package android.template.core.logging

import android.template.core.logging.logname.DailyLogRotation
import org.junit.Assert
import org.junit.Test
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DailyLogRotationTest {
    @Test
    fun `test daily log rotation file name`() {
        val logRotation = DailyLogRotation()
        val dateTime = LocalDateTime.of(2024, 12, 2, 11, 25)

        val fileName = logRotation.getFileName(dateTime)

        Assert.assertEquals("app_logs_2024-12-02.log", fileName)
    }

    @Test
    fun `test custom log rotation formatter`() {
        val customFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HH")
        val logRotation = DailyLogRotation(dateTimeFormatter = customFormatter)
        val dateTime = LocalDateTime.of(2024, 12, 2, 11, 16)

        val fileName = logRotation.getFileName(dateTime)

        Assert.assertEquals("app_logs_20241202_11.log", fileName)
    }
}
