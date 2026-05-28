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

// no validation for non-Hungarian phone numbers
@Suppress("MagicNumber")
class PhoneNumberValidator(
    countryCode: String? = null,
    errorMessage: Int? = null,
) : Validator<String?>(
        validate = { input ->
            if (input == null) {
                false
            } else if (countryCode == HUNGARIAN_CODE) {
                val number = input.replace(Regex("[+\\- ]"), "")

                if (number.length !in 10..11) {
                    false
                } else {
                    val areaCodeBudapest = number.takeIf { it.length == 10 }?.substring(2..2)
                    val areaAndProviderCode = number.takeIf { it.length == 11 }?.substring(2..3)

                    when {
                        number.length == 10 && areaCodeBudapest == "1" -> true
                        number.length == 10 -> false
                        number.length == 11 &&
                            (
                                LINE_PHONE_NUMBER_AREA_CODES.contains(areaAndProviderCode) ||
                                    MOBILE_PHONE_NUMBER_AREA_CODES.contains(areaAndProviderCode)
                            ) -> true
                        else -> false
                    }
                }
            } else {
                true
            }
        },
        errorMessageResId = errorMessage ?: R.string.default_error_message_phone_number,
    ) {
    companion object {
        const val HUNGARIAN_CODE = "HU"

        val MOBILE_PHONE_NUMBER_AREA_CODES = listOf("20", "30", "70", "21", "31")

        val LINE_PHONE_NUMBER_AREA_CODES = listOf(
            "22",
            "23",
            "24",
            "25",
            "26",
            "27",
            "28",
            "29",
            "32",
            "33",
            "34",
            "35",
            "36",
            "37",
            "40",
            "42",
            "44",
            "45",
            "46",
            "47",
            "48",
            "49",
            "52",
            "53",
            "54",
            "56",
            "57",
            "59",
            "62",
            "63",
            "66",
            "68",
            "72",
            "73",
            "74",
            "75",
            "76",
            "77",
            "78",
            "79",
            "80",
            "82",
            "83",
            "84",
            "85",
            "87",
            "88",
            "89",
            "92",
            "93",
            "94",
            "95",
            "96",
            "99",
        )
    }
}
