package com.phicdy.feature_register_filter

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Checkbox
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.feature.util.BackScaffold
import com.phicdy.mycuration.feature.util.ToolbarAction
import com.phicdy.mycuration.resource.MyCurationTheme

@Composable
internal fun SelectFilterTargetRssScreen(
    feeds: List<Feed>,
    selection: FeedSelection,
    onNavigateUp: () -> Unit,
    onFeedClick: (Feed) -> Unit,
    onToggleAllClick: () -> Unit,
    onDoneClick: () -> Unit,
) {
    BackScaffold(
        title = stringResource(R.string.title_select_filter_rss),
        onNavigateUp = onNavigateUp,
        actions = {
            ToolbarAction(R.drawable.ic_check, stringResource(R.string.done), onDoneClick)
            ToggleAllMenu(isAllSelected = selection.isAllSelected(feeds), onToggleAllClick = onToggleAllClick)
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 16.dp),
        ) {
            items(feeds, key = { it.id }) { feed ->
                FeedRow(feed = feed, isSelected = selection.isSelected(feed), onClick = { onFeedClick(feed) })
            }
        }
    }
}

@Composable
private fun ToggleAllMenu(isAllSelected: Boolean, onToggleAllClick: () -> Unit) {
    var isMenuShown by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { isMenuShown = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.other_options))
        }
        DropdownMenu(expanded = isMenuShown, onDismissRequest = { isMenuShown = false }) {
            DropdownMenuItem(
                onClick = {
                    isMenuShown = false
                    onToggleAllClick()
                },
            ) {
                Text(stringResource(if (isAllSelected) R.string.deselect_all else R.string.select_all))
            }
        }
    }
}

@Composable
private fun FeedRow(feed: Feed, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val defaultIcon = painterResource(R.drawable.ic_rss)
        AsyncImage(
            model = feed.iconPath.takeUnless { it == Feed.DEDAULT_ICON_PATH },
            contentDescription = null,
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape),
            placeholder = defaultIcon,
            error = defaultIcon,
            contentScale = ContentScale.Crop,
        )
        Text(
            text = feed.title,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            fontSize = 18.sp,
        )
        Checkbox(checked = isSelected, onCheckedChange = null)
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SelectFilterTargetRssScreenPreview() {
    val feeds = listOf(Feed(id = 1, title = "Tech news"), Feed(id = 2, title = "Android Developers"))
    MyCurationTheme {
        SelectFilterTargetRssScreen(
            feeds = feeds,
            selection = FeedSelection(feeds.take(1)),
            onNavigateUp = {},
            onFeedClick = {},
            onToggleAllClick = {},
            onDoneClick = {},
        )
    }
}
