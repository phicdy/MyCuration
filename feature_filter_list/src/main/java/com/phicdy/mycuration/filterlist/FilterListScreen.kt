package com.phicdy.mycuration.filterlist

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phicdy.mycuration.feature.util.EmptyMessage
import com.phicdy.mycuration.feature.util.LongPressMenuBox
import com.phicdy.mycuration.feature.util.LongPressMenuItem
import com.phicdy.mycuration.resource.MyCurationTheme

@Composable
internal fun FilterListScreen(
    uiState: FilterListUiState,
    onEnabledChange: (filterId: Int, isEnabled: Boolean) -> Unit,
    onEditClick: (filterId: Int) -> Unit,
    onDeleteClick: (filterId: Int) -> Unit,
) {
    when (uiState) {
        FilterListUiState.Loading -> Unit
        is FilterListUiState.Empty -> EmptyMessage(
            stringResource(if (uiState.hasRss) R.string.no_filter else R.string.no_rss_message)
        )
        is FilterListUiState.Loaded -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Keeps the switch of the last filter clear of the FAB
            contentPadding = PaddingValues(bottom = 64.dp),
        ) {
            items(uiState.items, key = { it.id }) { item ->
                FilterRow(
                    item = item,
                    onEnabledChange = { onEnabledChange(item.id, it) },
                    onEditClick = { onEditClick(item.id) },
                    onDeleteClick = { onDeleteClick(item.id) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun FilterRow(
    item: FilterListItem,
    onEnabledChange: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LongPressMenuBox(
        menuItems = listOf(
            LongPressMenuItem(stringResource(R.string.edit_filter), onEditClick),
            LongPressMenuItem(stringResource(R.string.delete_filter), onDeleteClick),
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                FilterText(item.title, fontSize = 16.sp)
                FilterText(item.targetRssTitle ?: stringResource(R.string.multiple_target_rss))
                if (item.keyword.isNotEmpty()) FilterText(stringResource(R.string.filter_keyword, item.keyword))
                if (item.url.isNotEmpty()) FilterText(stringResource(R.string.url, item.url))
            }
            Switch(
                checked = item.isEnabled,
                onCheckedChange = onEnabledChange,
                modifier = Modifier.semantics { contentDescription = item.title },
            )
        }
    }
}

@Composable
private fun FilterText(text: String, fontSize: TextUnit = 12.sp) {
    Text(text = text, color = MaterialTheme.colors.onBackground, fontSize = fontSize)
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun FilterListScreenPreview() {
    MyCurationTheme {
        FilterListScreen(
            uiState = FilterListUiState.Loaded(
                listOf(
                    FilterListItem(1, "PR", "Tech news", "PR", "", isEnabled = true),
                    FilterListItem(2, "Ads", null, "", "http://example.com", isEnabled = false),
                )
            ),
            onEnabledChange = { _, _ -> },
            onEditClick = {},
            onDeleteClick = {},
        )
    }
}
