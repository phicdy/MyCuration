package com.phicdy.mycuration.curationlist

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phicdy.mycuration.feature.util.EmptyMessage
import com.phicdy.mycuration.feature.util.LongPressMenuBox
import com.phicdy.mycuration.feature.util.LongPressMenuItem
import com.phicdy.mycuration.resource.MyCurationTheme

@Composable
internal fun CurationListScreen(
    uiState: CurationListUiState,
    onCurationClick: (curationId: Int) -> Unit,
    onEditClick: (curationId: Int) -> Unit,
    onDeleteClick: (curationId: Int) -> Unit,
) {
    when (uiState) {
        CurationListUiState.Loading -> Unit
        is CurationListUiState.Empty -> EmptyMessage(
            stringResource(if (uiState.hasRss) R.string.no_curation_message else R.string.no_rss_message)
        )
        is CurationListUiState.Loaded -> LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(uiState.items, key = { it.id }) { item ->
                CurationRow(
                    item = item,
                    onClick = { onCurationClick(item.id) },
                    onEditClick = { onEditClick(item.id) },
                    onDeleteClick = { onDeleteClick(item.id) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun CurationRow(
    item: CurationListItem,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LongPressMenuBox(
        menuItems = listOf(
            LongPressMenuItem(stringResource(R.string.edit_curation), onEditClick),
            LongPressMenuItem(stringResource(R.string.delete_curation), onDeleteClick),
        ),
        modifier = modifier,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.name,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colors.onBackground,
                fontSize = 18.sp,
            )
            Text(
                text = item.unreadCount.toString(),
                modifier = Modifier
                    .padding(start = 12.dp)
                    .widthIn(min = 24.dp),
                color = MaterialTheme.colors.onBackground,
                fontSize = 14.sp,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun CurationListScreenPreview() {
    MyCurationTheme {
        CurationListScreen(
            uiState = CurationListUiState.Loaded(
                listOf(CurationListItem(1, "Kotlin", 3), CurationListItem(2, "Android", 120))
            ),
            onCurationClick = {},
            onEditClick = {},
            onDeleteClick = {},
        )
    }
}
