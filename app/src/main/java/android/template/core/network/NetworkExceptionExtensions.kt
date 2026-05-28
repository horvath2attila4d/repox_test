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

package android.template.core.network

import android.template.R
import android.template.core.error.ErrorManager

/**
 * Extension function to get a localized message from a NetworkException.
 *
 * @param errorManager The ErrorManager to use for localizing messages.
 * @return A localized error message.
 */
fun NetworkException.getLocalizedMessage(errorManager: ErrorManager): String =
    when (this) {
        is NetworkException.HttpException -> {
            if (this.apiError != null) {
                errorManager.getErrorMessage(this.apiError)
            } else {
                getDefaultErrorMessage(this, errorManager)
            }
        }
        is NetworkException.ConnectionException -> {
            errorManager.getString(R.string.error_network_connection)
        }
        is NetworkException.ApiException -> {
            if (this.apiError != null) {
                errorManager.getErrorMessage(this.apiError)
            } else {
                errorManager.getString(R.string.error_server)
            }
        }
        is NetworkException.ClientException -> {
            if (this.apiError != null) {
                errorManager.getErrorMessage(this.apiError)
            } else {
                errorManager.getString(R.string.error_api)
            }
        }
        is NetworkException.ParseException -> {
            errorManager.getString(R.string.error_parsing)
        }
        is NetworkException.Timeout -> {
            errorManager.getString(R.string.error_timeout)
        }
        is NetworkException.UnknownError -> {
            errorManager.getString(R.string.error_unknown)
        }
    }

private fun getDefaultErrorMessage(
    exception: NetworkException.HttpException,
    errorManager: ErrorManager,
): String =
    when (exception.code) {
        HttpStatusCode.UNAUTHORIZED -> errorManager.getString(R.string.error_unauthorized)
        HttpStatusCode.FORBIDDEN -> errorManager.getString(R.string.error_forbidden)
        HttpStatusCode.NOT_FOUND -> errorManager.getString(R.string.error_not_found)
        in HttpStatusCode.SERVER_ERROR -> errorManager.getString(R.string.error_server)
        else -> errorManager.getString(R.string.error_http, exception.code)
    }

/**
 * Extension function to get field errors from a NetworkException.
 *
 * @param errorManager The ErrorManager to use for localizing messages.
 * @return A map of field names to localized error messages.
 */
fun NetworkException.getFieldErrors(errorManager: ErrorManager): Map<String, String> {
    val apiError = when (this) {
        is NetworkException.HttpException -> this.apiError
        is NetworkException.ApiException -> this.apiError
        is NetworkException.ClientException -> this.apiError
        else -> null
    }

    return errorManager.getFieldErrors(apiError)
}

/**
 * Extension function to enhance a NetworkException with localized messages.
 * This creates a copy of the exception with all the same properties but with
 * a localized message.
 *
 * @param errorManager The ErrorManager to use for localizing messages.
 * @return A new NetworkException with a localized message.
 */
fun NetworkException.withLocalizedMessage(errorManager: ErrorManager): NetworkException {
    val localizedMessage = this.getLocalizedMessage(errorManager)

    return when (this) {
        is NetworkException.HttpException -> NetworkException.HttpException(
            code = this.code,
            url = this.url,
            method = this.method,
            apiErrorResponse = this.apiError,
            message = localizedMessage,
        )
        is NetworkException.ConnectionException -> NetworkException.ConnectionException(
            cause = this.cause,
            message = localizedMessage,
        )
        is NetworkException.ApiException -> NetworkException.ApiException(
            code = this.code,
            apiErrorResponse = this.apiError,
            message = localizedMessage,
        )
        is NetworkException.ClientException -> NetworkException.ClientException(
            code = this.code,
            apiErrorResponse = this.apiError,
            message = localizedMessage,
        )
        is NetworkException.ParseException -> NetworkException.ParseException(
            cause = this.cause,
            message = localizedMessage,
        )
        is NetworkException.Timeout -> NetworkException.Timeout(
            message = localizedMessage,
        )
        is NetworkException.UnknownError -> NetworkException.UnknownError(
            cause = this.cause,
            message = localizedMessage,
        )
    }
}

/**
 * Extension function for ErrorManager to get a string resource with format args.
 */
fun ErrorManager.getString(
    resId: Int,
    vararg formatArgs: Any,
): String =
    if (formatArgs.isEmpty()) {
        this.resourceProvider.getString(resId)
    } else {
        this.resourceProvider.getString(resId, *formatArgs)
    }
