package com.phicdy.mycuration.feedsearch

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.phicdy.mycuration.feature.util.BackTopAppBar
import com.phicdy.mycuration.feature.util.SearchField
import com.phicdy.mycuration.feature.util.Showcase
import com.phicdy.mycuration.feature.util.TOOLBAR_ICON_ALPHA
import com.phicdy.mycuration.feature.util.ToolbarAction
import com.phicdy.mycuration.feature.util.TopAppBarTitle
import com.phicdy.mycuration.resource.MyCurationTheme

/** @param webPage the web page to search the RSS in */
@Composable
internal fun FeedSearchScreen(
    uiState: FeedSearchUiState,
    query: TextFieldState,
    onNavigateUp: () -> Unit,
    onSearchClick: () -> Unit,
    onClearClick: () -> Unit,
    onSubmit: () -> Unit,
    onAddClick: () -> Unit,
    onTutorialDismiss: () -> Unit,
    webPage: @Composable (Modifier) -> Unit,
) {
    var searchBounds by remember { mutableStateOf<Rect?>(null) }
    var addBounds by remember { mutableStateOf<Rect?>(null) }
    Box {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                FeedSearchTopBar(
                    isSearching = uiState.isSearching,
                    query = query,
                    onNavigateUp = onNavigateUp,
                    onSearchClick = onSearchClick,
                    onClearClick = onClearClick,
                    onSubmit = onSubmit,
                    searchActionModifier = Modifier.onGloballyPositioned { searchBounds = it.boundsInRoot() },
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddClick,
                    modifier = Modifier.onGloballyPositioned { addBounds = it.boundsInRoot() },
                    backgroundColor = colorResource(R.color.accent),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.add_rss),
                        alpha = TOOLBAR_ICON_ALPHA,
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                webPage(Modifier.fillMaxSize())
                if (uiState.isAdding) CircularProgressIndicator(color = MaterialTheme.colors.secondary)
            }
        }
        when (uiState.tutorial) {
            FeedSearchTutorial.SEARCH -> searchBounds?.let {
                Showcase(
                    target = it,
                    text = stringResource(R.string.tutorial_search_rss_description),
                    buttonText = stringResource(R.string.tutorial_next),
                    onDismiss = onTutorialDismiss,
                )
            }
            FeedSearchTutorial.ADD -> addBounds?.let {
                Showcase(
                    target = it,
                    text = stringResource(R.string.tutorial_add_rss_description),
                    buttonText = stringResource(R.string.tutorial_close),
                    onDismiss = onTutorialDismiss,
                )
            }
            null -> Unit
        }
    }
}

@Composable
private fun FeedSearchTopBar(
    isSearching: Boolean,
    query: TextFieldState,
    onNavigateUp: () -> Unit,
    onSearchClick: () -> Unit,
    onClearClick: () -> Unit,
    onSubmit: () -> Unit,
    searchActionModifier: Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    BackTopAppBar(
        title = {
            if (isSearching) {
                // Do not open the keyboard over the page when the screen is recreated
                LaunchedEffect(focusRequester) { if (query.text.isEmpty()) focusRequester.requestFocus() }
                SearchField(
                    queryState = query,
                    hint = stringResource(R.string.search_rss),
                    onSubmit = {
                        // Show the page instead of the keyboard
                        focusManager.clearFocus()
                        onSubmit()
                    },
                    modifier = Modifier.focusRequester(focusRequester),
                )
            } else {
                TopAppBarTitle(stringResource(R.string.add_rss))
            }
        },
        onNavigateUp = onNavigateUp,
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        actions = {
            if (isSearching) {
                IconButton(
                    onClick = {
                        if (query.text.isNotEmpty()) focusRequester.requestFocus()
                        onClearClick()
                    },
                ) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_query)) }
            } else {
                Box(modifier = searchActionModifier) {
                    ToolbarAction(R.drawable.ic_search, stringResource(R.string.search_rss), onSearchClick)
                }
            }
        },
    )
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewFeedSearchScreen() {
    PreviewScreen(FeedSearchUiState(isSearching = true, isAdding = true))
}

@Preview
@Composable
private fun PreviewTutorial() {
    PreviewScreen(FeedSearchUiState(tutorial = FeedSearchTutorial.ADD))
}

@Composable
private fun PreviewScreen(uiState: FeedSearchUiState) {
    MyCurationTheme {
        FeedSearchScreen(
            uiState = uiState,
            query = TextFieldState("https://example.com"),
            onNavigateUp = {},
            onSearchClick = {},
            onClearClick = {},
            onSubmit = {},
            onAddClick = {},
            onTutorialDismiss = {},
            webPage = { Box(it) },
        )
    }
}
