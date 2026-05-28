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

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import timber.log.Timber
import java.io.File

@RunWith(AndroidJUnit4::class)
class LoggingTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext!!

    @Before
    @After
    fun setup() {
        Timber.uprootAll()
    }

    @Test
    fun testContentOfLogFile() =
        runTest {
            val logDirectory = File(context.filesDir, "logs")
            logDirectory.mkdirs()

            val logTree = Logging(logDirectory)
            Timber.plant(logTree)

            Timber.d("Hello world")

            logTree.flushAndClose()

            // Ensure async flushing is complete
            delay(100)

            // Assert the log file contains the message
            Assert.assertTrue(
                getFirstFileInDirectory(logDirectory).readText().contains("Hello world"),
            )
        }

    @Suppress("TooGenericExceptionThrown", "MaxLineLength")
    private fun getFirstFileInDirectory(root: File) = root.listFiles()?.toList()?.first() ?: throw Exception("No files in directory")
}
