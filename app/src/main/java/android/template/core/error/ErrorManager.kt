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

package android.template.core.error

import android.template.R
import android.template.core.logging.error
import android.template.data.model.models.ApiErrorResponse
import android.template.domain.IResourceProvider
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ErrorManager
    @Inject
    constructor(
        val resourceProvider: IResourceProvider,
    ) {
        companion object {
            private const val TAG = "ErrorManager"
            private const val FIELD_PREFIX = "field."
            private const val API_ERROR_CODE_DELIMITER = "."
            private const val RES_ERROR_CODE_DELIMITER = "_"
        }

        /**
         * Translates an API error response to a user-readable message.
         *
         * @param apiErrorResponse The error response from the API
         * @return A user-readable error message
         */
        fun getErrorMessage(apiErrorResponse: ApiErrorResponse?): String {
            if (apiErrorResponse == null) {
                return resourceProvider.getString(R.string.error_unknown)
            }

            return try {
                val messageKey = getResourceName(apiErrorResponse.message.toString())
                val messageResId = resourceProvider.getIdentifier(messageKey, "string")

                if (messageResId != 0) {
                    resourceProvider.getString(messageResId)
                } else {
                    Timber.error(tag = TAG, message = "Error key not found: ${apiErrorResponse.message}")
                    resourceProvider.getString(R.string.error_unknown)
                }
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                Timber.error(tag = TAG, message = "Error translating message", throwable = e)
                resourceProvider.getString(R.string.error_unknown)
            }
        }

        /**
         * Gets field-specific error messages from an API error response.
         *
         * @param apiErrorResponse The error response from the API
         * @return A map of field names to error messages
         */
        @Suppress("NestedBlockDepth")
        fun getFieldErrors(apiErrorResponse: ApiErrorResponse?): Map<String, String> {
            if (apiErrorResponse?.errors == null) {
                return emptyMap()
            }

            val fieldErrors = mutableMapOf<String, String>()

            apiErrorResponse.errors.forEach { errorCode ->

                if (errorCode.startsWith(FIELD_PREFIX)) {
                    val parts = errorCode.split(API_ERROR_CODE_DELIMITER)
                    if (parts.size >= 2) {
                        val fieldName = parts[1]
                        val messageKey = getResourceName(errorCode)
                        val messageResId = resourceProvider.getIdentifier(messageKey, "string")

                        if (messageResId != 0) {
                            fieldErrors[fieldName] = resourceProvider.getString(messageResId)
                        } else {
                            fieldErrors[fieldName] = resourceProvider.getString(R.string.error_field_validation)
                        }
                    }
                }
            }

            return fieldErrors
        }

        /**
         * Converts an error code to a resource name that can be used to look up a string resource.
         */
        private fun getResourceName(errorCode: String): String {
            // Convert error.validation to error_validation
            // or field.email.required to field_email_required
            return errorCode.replace(API_ERROR_CODE_DELIMITER, RES_ERROR_CODE_DELIMITER)
        }
    }
