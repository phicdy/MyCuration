package com.phicdy.mycuration.setting

import android.content.res.Configuration
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Divider
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.MaterialTheme
import androidx.compose.material.RadioButton
import androidx.compose.material.Surface
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.phicdy.mycuration.feature.util.BackScaffold
import com.phicdy.mycuration.resource.MyCurationTheme

/** What the user can do on [SettingScreen]. */
internal interface SettingActions {
    fun onNavigateUp()
    fun onUpdateIntervalChange(hour: Int)
    fun onLaunchTabChange(tab: Int)
    fun onAutoUpdateInMainUiChange(isEnabled: Boolean)
    fun onThemeChange(theme: Int)
    fun onArticleSortChange(isNewArticleTop: Boolean)
    fun onInternalBrowserChange(isInternal: Boolean)
    fun onExternalBrowserAdjacentChange(isAdjacent: Boolean)
    fun onAllReadBehaviorChange(isAllReadBack: Boolean)
    fun onSwipeDirectionChange(direction: Int)
    fun onReviewClick()
    fun onLicenseClick()
    fun onImportDatabaseClick()
    fun onExportDatabaseClick()
    fun onAddTestRssClick()
    fun onDeleteAllArticlesClick()
}

/** @param gitLastCommit shown with the debug menu, or null to hide both */
@Composable
internal fun SettingScreen(
    uiState: SettingUiState,
    appVersion: String,
    gitLastCommit: String?,
    actions: SettingActions,
) {
    BackScaffold(title = stringResource(R.string.setting), onNavigateUp = actions::onNavigateUp) { innerPadding ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(innerPadding),
        ) {
            Category(R.string.auto_update_setting)
            ListItem(
                title = R.string.interval,
                entries = R.array.update_interval_items,
                entryValues = R.array.update_interval_items_values,
                value = uiState.updateIntervalHour,
                onValueChange = actions::onUpdateIntervalChange,
            )

            Divider()
            Category(R.string.launch_setting)
            ListItem(
                title = R.string.launch_tab,
                entries = R.array.launch_tab_items,
                entryValues = R.array.launch_tab_items_values,
                value = uiState.launchTab,
                onValueChange = actions::onLaunchTabChange,
            )
            SwitchItem(
                title = R.string.auto_update_in_main_ui,
                isChecked = uiState.isAutoUpdateInMainUi,
                onCheckedChange = actions::onAutoUpdateInMainUiChange,
            )

            Divider()
            Category(R.string.see_setting)
            BrowsingItems(uiState, actions)

            Divider()
            Category(R.string.other)
            Item(title = R.string.review_on_google_play, onClick = actions::onReviewClick)
            Item(title = R.string.license_info, onClick = actions::onLicenseClick)
            Item(title = R.string.app_version, summary = appVersion)

            if (gitLastCommit != null) {
                Item(title = R.string.git_last_commit, summary = gitLastCommit)
                Divider()
                Category(R.string.debug)
                Item(title = R.string.import_db, onClick = actions::onImportDatabaseClick)
                Item(title = R.string.export_db, onClick = actions::onExportDatabaseClick)
                Item(title = R.string.add_test_rss, onClick = actions::onAddTestRssClick)
                Item(title = R.string.delete_all_articles, onClick = actions::onDeleteAllArticlesClick)
            }
        }
    }
}

@Composable
private fun BrowsingItems(uiState: SettingUiState, actions: SettingActions) {
    ListItem(
        title = R.string.theme,
        entries = R.array.theme_items,
        entryValues = R.array.theme_items_values,
        value = uiState.theme,
        onValueChange = actions::onThemeChange,
    )
    SwitchItem(
        title = R.string.article_sort,
        isChecked = uiState.isNewArticleTop,
        onCheckedChange = actions::onArticleSortChange,
    )
    SwitchItem(
        title = R.string.open_internal,
        isChecked = uiState.isInternalBrowser,
        onCheckedChange = actions::onInternalBrowserChange,
    )
    SwitchItem(
        title = R.string.open_external_browser_adjacent,
        summary = stringResource(R.string.open_external_browser_adjacent_summary),
        isChecked = uiState.isExternalBrowserAdjacent,
        isEnabled = !uiState.isInternalBrowser,
        onCheckedChange = actions::onExternalBrowserAdjacentChange,
    )
    ListItem(
        title = R.string.all_read_behavior,
        entries = R.array.all_read_behavior,
        entryValues = R.array.all_read_behavior_values,
        value = if (uiState.isAllReadBack) ALL_READ_BACK else ALL_READ_NOT_BACK,
        onValueChange = { actions.onAllReadBehaviorChange(it == ALL_READ_BACK) },
    )
    ListItem(
        title = R.string.swipe_direction,
        entries = R.array.swipe_direction_items,
        entryValues = R.array.swipe_direction_items_values,
        value = uiState.swipeDirection,
        onValueChange = actions::onSwipeDirectionChange,
    )
}

@Composable
private fun Category(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        modifier = Modifier
            .padding(start = START_PADDING, top = 24.dp, end = 16.dp, bottom = 8.dp)
            .semantics { heading() },
        color = MaterialTheme.colors.secondary,
        fontSize = 14.sp,
    )
}

@Composable
private fun Item(@StringRes title: Int, summary: String? = null, onClick: (() -> Unit)? = null) {
    ItemRow(
        title = title,
        summary = summary,
        modifier = if (onClick == null) Modifier else Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun SwitchItem(
    @StringRes title: Int,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    isEnabled: Boolean = true,
) {
    CompositionLocalProvider(
        LocalContentAlpha provides if (isEnabled) LocalContentAlpha.current else ContentAlpha.disabled,
    ) {
        ItemRow(
            title = title,
            summary = summary,
            modifier = Modifier.toggleable(
                value = isChecked,
                enabled = isEnabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
        ) {
            Switch(checked = isChecked, onCheckedChange = null, enabled = isEnabled)
        }
    }
}

/** Shows the selected entry, and a dialog to change it when tapped. */
@Composable
private fun ListItem(
    @StringRes title: Int,
    @ArrayRes entries: Int,
    @ArrayRes entryValues: Int,
    value: Int,
    onValueChange: (Int) -> Unit,
) {
    val labels = stringArrayResource(entries)
    val values = stringArrayResource(entryValues).map(String::toInt)
    var isDialogShown by rememberSaveable { mutableStateOf(false) }

    Item(
        title = title,
        summary = labels.getOrNull(values.indexOf(value)),
        onClick = { isDialogShown = true },
    )
    if (isDialogShown) {
        SingleChoiceDialog(
            title = stringResource(title),
            labels = labels,
            selectedIndex = values.indexOf(value),
            onSelect = { index ->
                isDialogShown = false
                if (values[index] != value) onValueChange(values[index])
            },
            onDismiss = { isDialogShown = false },
        )
    }
}

@Composable
private fun SingleChoiceDialog(
    title: String,
    labels: Array<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    // AlertDialog of Material 2 lets a long list cover its title and buttons
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.padding(vertical = 24.dp),
            shape = MaterialTheme.shapes.medium,
            elevation = 24.dp,
        ) {
            Column {
                Text(
                    text = title,
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 16.dp),
                    style = MaterialTheme.typography.h6,
                )
                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .selectableGroup(),
                    state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex.coerceAtLeast(0)),
                ) {
                    itemsIndexed(labels) { index, label ->
                        ChoiceRow(label = label, isSelected = index == selectedIndex, onClick = { onSelect(index) })
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(8.dp),
                ) { Text(stringResource(android.R.string.cancel)) }
            }
        }
    }
}

@Composable
private fun ChoiceRow(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = isSelected, onClick = null)
        Text(text = label, fontSize = 16.sp)
    }
}

@Composable
private fun ItemRow(
    @StringRes title: Int,
    summary: String?,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = START_PADDING, top = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(title), fontSize = 16.sp)
            if (summary != null) Text(text = summary, fontSize = 14.sp)
        }
        trailing()
    }
}

/** The preference library also kept this space for an icon. */
private val START_PADDING = 72.dp
private const val ALL_READ_BACK = 1
private const val ALL_READ_NOT_BACK = 0

@Preview(showBackground = true, heightDp = 1400)
@Preview(showBackground = true, heightDp = 1400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewSettingScreen() {
    MyCurationTheme {
        SettingScreen(
            uiState = SettingUiState(
                updateIntervalHour = 3,
                launchTab = 0,
                isAutoUpdateInMainUi = false,
                theme = 0,
                isNewArticleTop = true,
                isInternalBrowser = true,
                isExternalBrowserAdjacent = false,
                isAllReadBack = true,
                swipeDirection = 0,
            ),
            appVersion = "1.0.0",
            gitLastCommit = "abcdef0 Commit",
            actions = object : SettingActions {
                override fun onNavigateUp() = Unit
                override fun onUpdateIntervalChange(hour: Int) = Unit
                override fun onLaunchTabChange(tab: Int) = Unit
                override fun onAutoUpdateInMainUiChange(isEnabled: Boolean) = Unit
                override fun onThemeChange(theme: Int) = Unit
                override fun onArticleSortChange(isNewArticleTop: Boolean) = Unit
                override fun onInternalBrowserChange(isInternal: Boolean) = Unit
                override fun onExternalBrowserAdjacentChange(isAdjacent: Boolean) = Unit
                override fun onAllReadBehaviorChange(isAllReadBack: Boolean) = Unit
                override fun onSwipeDirectionChange(direction: Int) = Unit
                override fun onReviewClick() = Unit
                override fun onLicenseClick() = Unit
                override fun onImportDatabaseClick() = Unit
                override fun onExportDatabaseClick() = Unit
                override fun onAddTestRssClick() = Unit
                override fun onDeleteAllArticlesClick() = Unit
            },
        )
    }
}
