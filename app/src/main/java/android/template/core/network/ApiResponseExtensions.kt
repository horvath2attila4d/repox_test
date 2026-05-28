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

import android.template.core.common.result.Result
import android.template.core.error.ErrorManager
import android.template.core.logging.error
import timber.log.Timber

/**
 * Converts an ApiResponse to a Result, with appropriate error handling.
 * This function is used in repositories to convert from data layer responses
 * to domain layer results.
 *
 * @param T The type of data in the ApiResponse
 * @param R The type of data in the Result
 * @param mapper A function to map from the API response type to the domain model type
 * @param errorManager The ErrorManager to use for localizing error messages
 * @return A Result containing either the mapped domain model or a localized error
 */
fun <T, R> ApiResponse<T>.toResult(
    mapper: (T) -> R,
    errorManager: ErrorManager,
): Result<R> =
    when (this) {
        is ApiResponse.Success -> {
            try {
                Result.Success(mapper(this.data))
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                Timber.error(
                    tag = "ApiResponseExtensions",
                    message = "Error mapping API response: ${e.message}",
                    throwable = e,
                )
                Result.Error(NetworkException.ParseException(e).withLocalizedMessage(errorManager))
            }
        }
        is ApiResponse.Error -> {
            // Create a NetworkException with a localized message
            val networkException = this.exception.withLocalizedMessage(errorManager)
            Result.Error(networkException)
        }
    }

/**
 * Convenience extension to convert an ApiResponse<T> to Result<T> without mapping.
 * Useful when the API response type and domain model type are the same.
 */
fun <T> ApiResponse<T>.toResult(errorManager: ErrorManager): Result<T> = this.toResult({ it }, errorManager)

/**
 * Extension function that allows processing a Result using a lambda for each possible state.
 *
 * @param onSuccess Called when the result is Success
 * @param onError Called when the result is Error
 * @param onLoading Called when the result is Loading
 * @return The original Result unchanged
 */
inline fun <T> Result<T>.handle(
    crossinline onSuccess: (T) -> Unit = {},
    crossinline onError: (Throwable) -> Unit = {},
    crossinline onLoading: () -> Unit = {},
): Result<T> {
    when (this) {
        is Result.Success -> onSuccess(this.data)
        is Result.Error -> onError(this.exception)
        is Result.Loading -> onLoading()
    }
    return this
}
