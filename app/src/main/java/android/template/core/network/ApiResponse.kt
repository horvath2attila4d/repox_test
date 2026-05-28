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

import kotlinx.serialization.Serializable

/**
 * Represents the result of an API response, either successful or containing an error.
 */
sealed interface ApiResponse<out T> {
    /**
     * Represents a successful API response containing the result data.
     */
    data class Success<T>(
        val status: Int,
        val message: String,
        val data: T,
    ) : ApiResponse<T> {
        // Convenience method to transform data
        fun <R> map(transform: (T) -> R): ApiResponse<R> = Success(status, message, transform(data))
    }

    /**
     * Represents an API response that encountered an error.
     * Contains an error code and an optional error message.
     */
    data class Error(
        val exception: NetworkException,
    ) : ApiResponse<Nothing> {
        // Convenience method to get validation errors
        // fun getFieldError(fieldName: String): ApiErrorField? = error?.errors?.find { it.field == fieldName }
    }

    // Extension functions for easier handling
    fun isSuccess() = this is Success

    fun isError() = this is Error

    fun getOrNull(): T? =
        when (this) {
            is Success -> data
            is Error -> null
        }

    fun getOrDefault(default: @UnsafeVariance T): T =
        when (this) {
            is Success -> data
            is Error -> default
        }
}

/**
 * A generic wrapper class for encapsulating data.
 * Used to represent API responses or other data types in a consistent way.
 */
data class DataWrapper<T>(
    val data: T,
)

@Serializable
data class ApiSuccessResponse<T>(
    val status: Int,
    val message: String,
    val data: T,
)
