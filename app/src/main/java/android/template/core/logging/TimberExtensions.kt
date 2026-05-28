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

import android.util.Log
import timber.log.Timber
import java.util.regex.Pattern

// Define constants for log levels
const val VERBOSE = Log.VERBOSE
const val DEBUG = Log.DEBUG
const val INFO = Log.INFO
const val WARN = Log.WARN
const val ERROR = Log.ERROR
const val ASSERT = Log.ASSERT

const val DEFAULT_TAG = "Logging"
const val MAX_TAG_LENGTH = 33
const val CALL_STACK_INDEX = 5

// Extension functions for different log levels
fun Any.verbose(
    tag: String? = null,
    message: String,
    throwable: Throwable? = null,
) {
    log(VERBOSE, tag, message, throwable)
}

fun Any.debug(
    tag: String? = null,
    message: String,
    throwable: Throwable? = null,
) {
    log(DEBUG, tag, message, throwable)
}

fun Any.info(
    tag: String? = null,
    message: String,
    throwable: Throwable? = null,
) {
    log(INFO, tag, message, throwable)
}

fun Any.warn(
    tag: String? = null,
    message: String,
    throwable: Throwable? = null,
) {
    log(WARN, tag, message, throwable)
}

fun Any.error(
    tag: String? = null,
    message: String,
    throwable: Throwable? = null,
) {
    log(ERROR, tag, message, throwable)
}

fun Any.assert(
    tag: String? = null,
    message: String,
    throwable: Throwable? = null,
) {
    log(ASSERT, tag, message, throwable)
}

private fun createStackElementTag(element: StackTraceElement): String {
    var tag = element.className
    val m = Pattern.compile("(\\$\\d+)+$").matcher(tag)
    if (m.find()) {
        tag = m.replaceAll("")
    }
    tag = tag.substring(tag.lastIndexOf('.') + 1)
    return if (tag.length <= MAX_TAG_LENGTH) {
        tag
    } else {
        tag.substring(0, MAX_TAG_LENGTH)
    }
}

private fun getFixedTag(tag: String?): String {
    if (tag != null) {
        return tag
    }

    val stackTrace = Throwable("Capturing current stack trace").stackTrace
    check(stackTrace.size > CALL_STACK_INDEX) {
        "Synthetic stacktrace didn't have enough elements: are you using proguard?"
    }
    return createStackElementTag(stackTrace[CALL_STACK_INDEX + 1])
}

// General log function
private fun Any.log(
    priority: Int,
    tag: String? = DEFAULT_TAG,
    message: String,
    throwable: Throwable?,
) {
    val resolvedTag = getFixedTag(tag)
    if (throwable != null) {
        Timber.tag(resolvedTag).log(priority, throwable, message)
    } else {
        Timber.tag(resolvedTag).log(priority, message)
    }
}
