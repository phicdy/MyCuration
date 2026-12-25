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
 * [ArticleListScreen] with the state of [viewModel] and scrolls the list. Navigation, like opening
 * the browser or the share sheet, is left to the host through the callbacks.
 *
 * @param searchQuery query to search articles by, or null to show the articles of the feed
 * @param listState state of the list, hoisted so that the host's FAB can read the visible items
 * @param isTwoPane whether the host shows the tapped article next to the list
 * @param selectedArticleId ID of the article shown in the host's detail pane, highlighted in the
 * list
 * @param onOpenInternalBrowser opens the URL in the internal browser (Chrome Custom Tabs)
 * @param onOpenExternalBrowser opens the URL in the external browser
 * @param onShare shares the URL
 * @param onFinish closes the screen
 * @param onOpenDetailPane shows the article next to the list; only called while [isTwoPane] is true
 */
@Composable
internal fun ArticleListPane(
    viewModel: ArticleListViewModel,
    adProvider: AdProvider,
    searchQuery: String?,
    listState: LazyListState,
    onOpenInternalBrowser: (url: String) -> Unit,
    onOpenExternalBrowser: (url: String) -> Unit,
    onShare: (url: String) -> Unit,
    onFinish: () -> Unit,
    isTwoPane: Boolean = false,
    selectedArticleId: Int? = null,
    onOpenDetailPane: (SelectedArticle) -> Unit = {},
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentIsTwoPane by rememberUpdatedState(isTwoPane)
    val currentOnOpenInternalBrowser by rememberUpdatedState(onOpenInternalBrowser)
    val currentOnOpenExternalBrowser by rememberUpdatedState(onOpenExternalBrowser)
    val currentOnShare by rememberUpdatedState(onShare)
    val currentOnFinish by rememberUpdatedState(onFinish)
    val currentOnOpenDetailPane by rememberUpdatedState(onOpenDetailPane)
    val scrollRequests = remember {
        MutableSharedFlow<Int>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    }

    LaunchedEffect(viewModel, lifecycle) {
        // Interactions sent while stopped stay in the channel until the next start
        viewModel.interactionEvents.flowWithLifecycle(lifecycle).collect { interation ->
            when (interation) {
                // Read rows are re-rendered from uiState. The list scrolls and then
                // finishIfAllRead() is called when the scroll animation ends.
                is Interation.Scroll -> scrollRequests.tryEmit(interation.positionAfterScroll)
                is Interation.OpenInternalWebBrowser -> currentOnOpenInternalBrowser(interation.url)
                is Interation.OpenExternalWebBrowser -> currentOnOpenExternalBrowser(interation.url)
                is Interation.OpenDetailPane -> currentOnOpenDetailPane(interation.article)
                is Interation.Share -> currentOnShare(interation.url)
                // Changed rows are re-rendered from uiState
                is Interation.ReadArticle -> Unit
                is Interation.SwipeArtilce -> viewModel.finishIfAllRead(currentIsTwoPane)
                Interation.ReadAllOfArticles -> viewModel.finishIfAllRead(currentIsTwoPane)
                Interation.Finish -> currentOnFinish()
            }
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
        onSwipe = viewModel::applySwipeAction,
        selectedArticleId = selectedArticleId,
    )
}
