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

package android.template.validators

import android.template.R
import java.util.Date

class DateValidator(
    minDateTime: () -> Long,
    errorMessage: Int? = null,
) : Validator<Date?>(
        validate = { input ->
            (input?.time ?: -1) >= minDateTime()
        },
        errorMessageResId = errorMessage ?: R.string.default_error_message_invalid_date,
    )
