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

/**
 * HTTP Status Codes as defined by RFC 9110
 * https://www.rfc-editor.org/rfc/rfc9110.html#name-status-codes
 */
@Suppress("MagicNumber")
object HttpStatusCode {
    // 2xx - Success
    const val OK = 200
    const val CREATED = 201
    const val ACCEPTED = 202
    const val NO_CONTENT = 204

    // 3xx - Redirection
    const val MOVED_PERMANENTLY = 301
    const val FOUND = 302
    const val SEE_OTHER = 303
    const val NOT_MODIFIED = 304
    const val TEMPORARY_REDIRECT = 307
    const val PERMANENT_REDIRECT = 308

    // 4xx - Client Errors
    const val BAD_REQUEST = 400
    const val UNAUTHORIZED = 401
    const val PAYMENT_REQUIRED = 402
    const val FORBIDDEN = 403
    const val NOT_FOUND = 404
    const val METHOD_NOT_ALLOWED = 405
    const val NOT_ACCEPTABLE = 406
    const val REQUEST_TIMEOUT = 408
    const val CONFLICT = 409
    const val GONE = 410
    const val PAYLOAD_TOO_LARGE = 413
    const val URI_TOO_LONG = 414
    const val UNSUPPORTED_MEDIA_TYPE = 415
    const val TOO_MANY_REQUESTS = 429

    // 5xx - Server Errors
    const val INTERNAL_SERVER_ERROR = 500
    const val NOT_IMPLEMENTED = 501
    const val BAD_GATEWAY = 502
    const val SERVICE_UNAVAILABLE = 503
    const val GATEWAY_TIMEOUT = 504
    const val HTTP_VERSION_NOT_SUPPORTED = 505

    // Common Ranges
    val SUCCESSFUL = 200..299
    val REDIRECTION = 300..399
    val CLIENT_ERROR = 400..499
    val SERVER_ERROR = 500..599

    // For special error codes not strictly HTTP status codes
    object AppErrorCodes {
        const val NETWORK_ERROR = -1
        const val PARSING_ERROR = -2
        const val TIMEOUT_ERROR = -3
        const val UNKNOWN_ERROR = -99
    }
}
