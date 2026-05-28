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

import android.template.data.model.PaginatedResponse
import android.template.utils.TestTags
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class PaginatedLazyColumnTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun paginatedLazyColumn_displaysItemsCorrectly() {
        // Arrange: Mock paginated data
        val sampleData = PaginatedResponse(
            items = listOf("Item 1", "Item 2", "Item 3"),
            page = 1,
            size = 3,
            totalPages = 2,
            totalItems = 6,
        )

        composeTestRule.setContent {
            PaginatedLazyColumn(
                paginatedData = sampleData,
                isLoading = false,
                isError = false,
                loadMore = {},
            ) { item ->
                Text(text = item, modifier = Modifier.testTag(item))
            }
        }

        // Act & Assert: Verify items are displayed
        composeTestRule.onNodeWithTag("Item 1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("Item 2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("Item 3").assertIsDisplayed()
    }

    @Test
    fun paginatedLazyColumn_showsLoadingIndicatorWhenFetching() {
        composeTestRule.setContent {
            PaginatedLazyColumn<String>(
                paginatedData = null,
                isLoading = true,
                isError = false,
                loadMore = {},
            ) { }
        }

        // Act & Assert: Check loading indicator is visible
        composeTestRule.onNode(hasTestTag(TestTags.LOADER)).assertIsDisplayed()
    }

    @Test
    fun paginatedLazyColumn_showsErrorScreenOnFailure() {
        composeTestRule.setContent {
            PaginatedLazyColumn<String>(
                paginatedData = null,
                isLoading = false,
                isError = true,
                loadMore = {},
            ) { }
        }

        // Act & Assert: Check error message is displayed
        composeTestRule.onNode(hasTestTag(TestTags.ERROR_SCREEN)).assertIsDisplayed()
    }

    @Test
    fun paginatedLazyColumn_triggersLoadMoreOnScroll() =
        runTest {
            var loadMoreTriggered = false

            val sampleData = PaginatedResponse(
                items = List(10) { "Item $it" },
                page = 1,
                size = 10,
                totalPages = 3,
                totalItems = 30,
            )

            composeTestRule.setContent {
                PaginatedLazyColumn(
                    paginatedData = sampleData,
                    isLoading = false,
                    isError = false,
                    loadMore = { loadMoreTriggered = true },
                ) { item ->
                    Text(text = item, modifier = Modifier.testTag(item))
                }
            }

            // Act: Scroll to the bottom
            composeTestRule.onRoot().performTouchInput { swipeUp() }

            // Assert: `loadMore()` should have been triggered
            assert(loadMoreTriggered)
        }
}
