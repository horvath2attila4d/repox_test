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

package android.template.ui.designsystem.component

import android.template.utils.TestTags
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class InputFieldTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testInputFieldExists() {
        composeTestRule.setContent {
            RepoxInputField(
                label = "Email",
                value = "",
                onValueChange = {},
                type = String::class,
                testTag = TestTags.EMAIL_INPUT,
            )
        }

        // Verify the input field is displayed
        composeTestRule.onNodeWithTag(TestTags.EMAIL_INPUT).assertExists()
    }

    @Test
    fun testMandatoryFieldValidation() {
        composeTestRule.setContent {
            RepoxInputField(
                label = "Email",
                value = "",
                onValueChange = {},
                type = String::class,
                testTag = TestTags.EMAIL_INPUT,
            )
        }

        // Simulate user interaction: Click to focus and then unfocus
        composeTestRule.onNodeWithTag(TestTags.EMAIL_INPUT).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.EMAIL_INPUT).performImeAction()

        // Verify error message is displayed
        composeTestRule.onNodeWithText("Email is required.").assertExists()
    }

    @Test
    fun testStringInputValidation() {
        var text = ""

        composeTestRule.setContent {
            RepoxInputField(
                label = "Name",
                value = text,
                onValueChange = { text = it ?: "" },
                type = String::class,
                testTag = TestTags.LASTNAME_INPUT,
            )
        }

        // Enter text into the input field
        composeTestRule.onNodeWithTag(TestTags.LASTNAME_INPUT).performTextInput("John Doe")

        // Verify entered text
        composeTestRule.onNodeWithText("John Doe").assertExists()
    }

    @Test
    fun testNumericInputOutOfRange() {
        composeTestRule.setContent {
            RepoxInputField(
                label = "Age",
                value = 50,
                onValueChange = {},
                type = Int::class,
                testTag = TestTags.AGE_INPUT,
            )
        }

        // Enter an out-of-range value
        composeTestRule.onNodeWithTag(TestTags.AGE_INPUT).performTextInput("50")

        // Check if error message is displayed
        composeTestRule.onNodeWithText("Enter a number between 18 and 40").assertExists()
    }

    @Test
    fun testFocusShiftBetweenFields() {
        composeTestRule.setContent {
            Column {
                RepoxInputField(
                    label = "First Name",
                    value = "",
                    onValueChange = {},
                    type = String::class,
                    testTag = TestTags.FIRSTNAME_INPUT,
                )
                RepoxInputField(
                    label = "Last Name",
                    value = "",
                    onValueChange = {},
                    type = String::class,
                    testTag = TestTags.FIRSTNAME_INPUT,
                )
            }
        }

        // Click the first input field
        composeTestRule.onNodeWithTag(TestTags.FIRSTNAME_INPUT).performClick()

        // Ensure the first input is focused
        composeTestRule.onNodeWithTag(TestTags.FIRSTNAME_INPUT).assertIsFocused()

        // Click the second input field to shift focus
        composeTestRule.onNodeWithTag(TestTags.LASTNAME_INPUT).performClick()

        // Ensure the first input loses focus
        composeTestRule.onNodeWithTag(TestTags.FIRSTNAME_INPUT).assertIsNotFocused()
    }
}
