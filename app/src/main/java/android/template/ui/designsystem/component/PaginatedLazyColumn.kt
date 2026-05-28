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

import android.template.R
import android.template.data.model.PaginatedResponse
import android.template.utils.TestTags
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Suppress("LongParameterList")
@Composable
fun <T> PaginatedLazyColumn(
    modifier: Modifier = Modifier,
    paginatedData: PaginatedResponse<T>?,
    isLoading: Boolean,
    isError: Boolean,
    loadMore: () -> Unit,
    itemContent: @Composable (T) -> Unit,
) {
    val listState = rememberLazyListState()

    // Detect when user scrolls to bottom & trigger loadMore()
    @Suppress("ComplexCondition")
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index
        }.collect { lastVisibleItem ->
            if (!isLoading && !isError && lastVisibleItem != null && paginatedData != null) {
                val totalItems = paginatedData.items.size
                if (lastVisibleItem >= totalItems - 1 && paginatedData.page < paginatedData.totalPages - 1) {
                    loadMore()
                }
            }
        }
    }

    if (isError) {
        ErrorScreen(
            message = stringResource(R.string.default_error_message_loading_list_failed),
            testTag = TestTags.ERROR_SCREEN,
            onRetry = {},
        )
    } else {
        LazyColumn(
            modifier = modifier,
            state = listState,
        ) {
            // Render paginated items
            paginatedData?.items?.let { items ->
                items(items) { item ->
                    itemContent(item)
                }
            }

            // Show loading indicator while fetching new pages
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        RepoxCircularLoader(
                            testTag = TestTags.PROGRESS_CIRCULAR,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PaginatedLazyColumnPreview() {
    val sampleData = PaginatedResponse(
        items = listOf(
            "Item 1",
            "Item 2",
            "Item 3",
            "Item 4",
            "Item 5",
        ),
        page = 1,
        size = 5,
        totalPages = 3,
        totalItems = 15,
    )

    PaginatedLazyColumn(
        paginatedData = sampleData,
        isLoading = false,
        isError = false,
        loadMore = { /* No action needed in preview */ },
    ) { item ->
        Text(
            text = item,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            fontSize = 18.sp,
        )
    }
}
