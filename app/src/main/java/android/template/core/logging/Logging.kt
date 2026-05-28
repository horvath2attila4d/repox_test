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
import android.template.core.logging.logname.LogNameProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Base64

/**
 * A logging implementation for writing logs to a file with buffer and rotation support.
 *
 * @param logDirectory Directory where log files are stored.
 * @param bufferSize Size of the buffer before writing logs to the file.
 * @param logNameProvider Provider for log file naming.
 * @param encryptLogs Flag indicating whether logs should be encrypted.
 * @param coroutineScope Coroutine scope for asynchronous log writing.
 */
class Logging(
    private val logDirectory: File,
    private val bufferSize: Int = 50,
    private val logNameProvider: LogNameProvider = DailyLogRotation(),
    private val encryptLogs: Boolean = false,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
) : Timber.Tree() {
    private val logBuffer = mutableListOf<String>()
    private val timestampFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val lock = Any()

    companion object {
        private const val TAG = "Logging"
    }

    private var currentLogFile: File = getLogFile()

    init {
        logDirectory.mkdirs()
        setupUncaughtExceptionHandler()
    }

    /**
     * Retrieves the current log file, creating a new one if necessary.
     *
     * @return The current log file.
     */
    private fun getLogFile(): File {
        val logFileName = logNameProvider.getFileName(LocalDateTime.now())
        return File(logDirectory, logFileName)
    }

    /**
     * Logs a message to the buffer and flushes if necessary.
     *
     * @param priority The priority level of the log.
     * @param tag The tag associated with the log message.
     * @param message The log message.
     * @param t An optional throwable associated with the log.
     */
    override fun log(
        priority: Int,
        tag: String?,
        message: String,
        t: Throwable?,
    ) {
        val timeStamp = timestampFormat.format(LocalDateTime.now())
        val logEntry = "$timeStamp [${priorityToString(priority)}/$tag]: $message"

        synchronized(lock) {
            if (priority > DEBUG) {
                logBuffer.add(logEntry)
                if (priority >= ERROR || logBuffer.size >= bufferSize) {
                    flushBufferToFile()
                }
            }
        }
    }

    /**
     * Flushes the log buffer to the file asynchronously.
     */
    private fun flushBufferToFile() {
        coroutineScope.launch {
            synchronized(lock) {
                if (logBuffer.isEmpty()) return@launch

                // Check if a new log file is needed
                val newLogFile = getLogFile()
                if (newLogFile != currentLogFile) {
                    currentLogFile = newLogFile
                }

                val logsToWrite = logBuffer.toList()
                logBuffer.clear()

                try {
                    FileWriter(currentLogFile, true).use { writer ->
                        logsToWrite.forEach { log ->
                            writer.appendLine(encryptIfNeeded(log))
                        }
                    }
                } catch (e: IOException) {
                    Timber.error(
                        tag = TAG,
                        message = "Failed to write logs to file due to an IO issue: ${e.message}",
                    )
                } catch (e: SecurityException) {
                    Timber.error(
                        tag = TAG,
                        message = "Failed to write logs to file due to a security issue: ${e.message}",
                    )
                }
            }
        }
    }

    /**
     * Encrypts a log entry if encryption is enabled.
     *
     * @param log The log entry to encrypt.
     * @return The encrypted or plain log entry.
     */
    private fun encryptIfNeeded(log: String): String =
        if (encryptLogs) {
            encrypt(log) // Replace with your encryption logic
        } else {
            log
        }

    /**
     * Converts the log priority to a string representation.
     *
     * @param priority The priority level.
     * @return A string representation of the priority.
     */
    private fun priorityToString(priority: Int): String =
        when (priority) {
            VERBOSE -> "VERBOSE"
            DEBUG -> "DEBUG"
            INFO -> "INFO"
            WARN -> "WARN"
            ERROR -> "ERROR"
            ASSERT -> "ASSERT"
            else -> "UNKNOWN"
        }

    /**
     * Sets up a handler for uncaught exceptions to ensure logs are flushed before crashes.
     */
    private fun setupUncaughtExceptionHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Timber.error(
                message = "Uncaught exception in thread: $thread",
                tag = null,
                throwable = throwable,
            )
            flushBufferToFile() // Flush logs before crash
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    /**
     * Encrypts the given log entry using a placeholder encryption method.
     *
     * @param log The log entry to encrypt.
     * @return The encrypted log entry.
     */
    fun encrypt(log: String): String {
        // Simple placeholder encryption
        return Base64.getEncoder().encodeToString(log.toByteArray())
    }

    /**
     * Ensure remaining logs are written to the file on shutdown.
     */
    fun flushAndClose() {
        synchronized(lock) {
            flushBufferToFile()
        }
    }
}
