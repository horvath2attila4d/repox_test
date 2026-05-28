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

package android.template.core.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.core.os.bundleOf
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

/**
 * A custom Timber Tree implementation for integrating with Firebase Analytics and Firebase Crashlytics.
 *
 * This class provides the following features:
 * - Logs warning and error messages (`Log.WARN`, `Log.ERROR`) to Firebase Analytics with custom events.
 * - Reports exceptions (non-fatal errors) to Firebase Crashlytics.
 * - Enforces Firebase's 100-character limit for log metadata parameters.
 *
 * Usage:
 * - Plant this tree in the Timber logging framework during app initialization.
 * Example:
 * ```kotlin
 * Timber.plant(FirebaseTimberTree(context))
 * ```
 *
 * @param context The application context used to initialize Firebase Analytics.
 */
class FirebaseTimberTree(
    context: Context,
) : Timber.Tree() {
    companion object {
        private const val KEY_ERROR = "log_error"
        private const val KEY_WARNING = "log_warning"
        private const val KEY_TAG = "tag"
        private const val KEY_MESSAGE = "message"
        private const val KEY_EXCEPTION_MESSAGE = "exception_message"

        private const val BUNDLE_VALUE_MAX_LENGTH = 100 // Enforced by Firebase
    }

    private val firebaseAnalytics = FirebaseAnalytics.getInstance(context.applicationContext)

    /**
     * Logs messages and exceptions to Firebase Analytics and Firebase Crashlytics based on the log priority.
     *
     * @param priority The log priority (e.g., Log.WARN, Log.ERROR).
     * @param tag The tag associated with the log (optional).
     * @param message The log message.
     * @param t An optional Throwable representing the exception to be logged.
     */
    override fun log(
        priority: Int,
        tag: String?,
        message: String,
        t: Throwable?,
    ) {
        logInAnalytics(priority, tag, message, t)

        if (t != null) {
            // TextChecker depends on this to log PatternSyntaxExceptions to Crashlytics, don't remove this!
            logAsNonFatal(t)
        }
    }

    /**
     * Logs warning and error events to Firebase Analytics.
     *
     * @param priority The log priority (Log.WARN or Log.ERROR).
     * @param tag The tag associated with the log (optional).
     * @param message The log message.
     * @param t An optional Throwable representing the exception.
     */
    private fun logInAnalytics(
        priority: Int,
        tag: String?,
        message: String,
        t: Throwable?,
    ) {
        when (priority) {
            Log.WARN -> {
                firebaseAnalytics.logEvent(KEY_WARNING, makeBundle(tag, message, t))
            }
            Log.ERROR -> {
                firebaseAnalytics.logEvent(KEY_ERROR, makeBundle(tag, message, t))
            }
        }
    }

    /**
     * Logs a Throwable as a non-fatal exception in Firebase Crashlytics.
     *
     * @param t The Throwable to be logged as a non-fatal exception.
     */
    private fun logAsNonFatal(t: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(t)
    }

    /**
     * Creates a Bundle containing metadata about the log for Firebase Analytics.
     *
     * - Truncates values to comply with Firebase's 100-character limit.
     * - Includes keys for the tag, message, and exception message.
     *
     * @param tag The tag associated with the log (optional).
     * @param message The log message.
     * @param t An optional Throwable representing the exception.
     * @return A Bundle containing the log metadata.
     */
    private fun makeBundle(
        tag: String?,
        message: String,
        t: Throwable?,
    ): Bundle {
        val bundle = bundleOf(
            KEY_MESSAGE to message.take(
                BUNDLE_VALUE_MAX_LENGTH,
            ),
        )

        if (tag != null) {
            bundle.putString(
                KEY_TAG,
                tag.take(
                    BUNDLE_VALUE_MAX_LENGTH,
                ),
            )
        }

        if (t != null) {
            bundle.putString(
                KEY_EXCEPTION_MESSAGE,
                t.message?.take(
                    BUNDLE_VALUE_MAX_LENGTH,
                ),
            )
        }

        return bundle
    }
}
