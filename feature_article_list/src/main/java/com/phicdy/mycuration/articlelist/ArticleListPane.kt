package com.phicdy.mycuration.articlelist

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.withStarted
import com.phicdy.mycuration.advertisement.AdProvider
import com.phicdy.mycuration.articlelist.ui.ArticleListScreen
import com.phicdy.mycuration.articlelist.ui.animateScrollToShowAtBottom
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.isActive

/**
 * Article list of ArticlesListActivity and ArticleSearchResultActivity: renders
 * [ArticleListScreen] with the state of [viewModel] and passes the transitions it requests, like
 * opening the browser or the share sheet, to [navigator].
 *
 * @param searchQuery query to search articles by, or null to show the articles of the feed
 * @param listState state of the list, hoisted so that the host's FAB can read the visible items
 * @param navigator opens, shares and finishes for the host
 * @param isTwoPane whether the host shows the tapped article next to the list
 * @param isLargeWindow whether the window is large enough to open the external browser next to
 * the app
 * @param selectedArticleId ID of the article shown in the host's detail pane, highlighted in the
 * list
 */
@Composable
internal fun ArticleListPane(
    viewModel: ArticleListViewModel,
    adProvider: AdProvider,
    searchQuery: String?,
    listState: LazyListState,
    navigator: ArticleListNavigator,
    isTwoPane: Boolean = false,
    isLargeWindow: Boolean = false,
    selectedArticleId: Int? = null,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentIsTwoPane by rememberUpdatedState(isTwoPane)
    val currentIsLargeWindow by rememberUpdatedState(isLargeWindow)
    val currentNavigator by rememberUpdatedState(navigator)
    val scrollRequests = remember {
        MutableSharedFlow<Int>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    }

    LaunchedEffect(viewModel, lifecycle) {
        // Interactions sent while stopped stay in the channel until the next start
        viewModel.interactionEvents.flowWithLifecycle(lifecycle).collect { interation ->
            // The list scrolls and then finishIfAllRead() is called when the scroll animation ends
            handleInteraction(
                interation = interation,
                navigator = currentNavigator,
                isLargeWindow = currentIsLargeWindow,
                onScroll = { position -> scrollRequests.tryEmit(position) },
            )
        }
    }

    LaunchedEffect(viewModel, lifecycle) {
        // Fetch once, when started for the first time
        lifecycle.withStarted {}
        viewModel.fetchArticles(searchQuery)
    }

    LaunchedEffect(listState) {
        scrollRequests.collect { position ->
            try {
                listState.animateScrollToShowAtBottom(position)
            } catch (e: CancellationException) {
                // The scroll is cancelled when the user touches the list. Keep collecting unless
                // this effect itself is cancelled.
                if (!currentCoroutineContext().isActive) throw e
            }
            viewModel.finishIfAllRead(currentIsTwoPane)
        }
    }

    val uiState by viewModel.uiState.collectAsState()
    ArticleListScreen(
        uiState = uiState,
        listState = listState,
        adProvider = adProvider,
        onItemClick = { position -> viewModel.readAndOpenArticle(position, isTwoPane) },
        onItemLongClick = viewModel::shareArticleUrl,
        onFavoriteClick = viewModel::toggleFavorite,
        onSwipe = { position, direction -> viewModel.applySwipeAction(position, direction, isTwoPane) },
        selectedArticleId = selectedArticleId,
    )
}
