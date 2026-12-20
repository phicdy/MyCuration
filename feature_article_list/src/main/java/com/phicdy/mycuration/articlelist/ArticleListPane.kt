package com.phicdy.mycuration.articlelist

import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.withStarted
import com.phicdy.mycuration.advertisement.AdProvider
import com.phicdy.mycuration.articlelist.ui.ArticleListScreen
import com.phicdy.mycuration.articlelist.ui.animateScrollToShowAtBottom
import com.phicdy.mycuration.articlelist.util.bitmapFrom
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.tracker.TrackerHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.isActive

/**
 * Article list of ArticlesListActivity and ArticleSearchResultActivity: renders
 * [ArticleListScreen] with the state of [viewModel] and handles the interaction events that need
 * a Context, like opening the browser or the share sheet.
 *
 * @param searchQuery query to search articles by, or null to show the articles of the feed
 * @param listState state of the list, hoisted so that the host's FAB can read the visible items
 * @param isTwoPane whether the host shows the tapped article next to the list
 * @param isLargeWindow whether the window is large enough to open the external browser next to
 * the app
 * @param selectedArticleId ID of the article shown in the host's detail pane, highlighted in the
 * list
 * @param onInternalBrowserError shows that the internal browser (Chrome Custom Tabs) could not be
 * opened
 * @param onOpenDetailPane shows the article next to the list; only called while [isTwoPane] is true
 */
@Composable
internal fun ArticleListPane(
    viewModel: ArticleListViewModel,
    adProvider: AdProvider,
    searchQuery: String?,
    listState: LazyListState,
    onInternalBrowserError: () -> Unit,
    onFinish: () -> Unit,
    isTwoPane: Boolean = false,
    isLargeWindow: Boolean = false,
    selectedArticleId: Int? = null,
    onOpenDetailPane: (SelectedArticle) -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentIsTwoPane by rememberUpdatedState(isTwoPane)
    val currentIsLargeWindow by rememberUpdatedState(isLargeWindow)
    val currentOnInternalBrowserError by rememberUpdatedState(onInternalBrowserError)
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
                is Interation.OpenInternalWebBrowser ->
                    context.openInternalBrowser(interation.url, currentOnInternalBrowserError)

                is Interation.OpenExternalWebBrowser ->
                    context.openExternalBrowser(interation.url, currentIsLargeWindow)

                is Interation.OpenDetailPane -> currentOnOpenDetailPane(interation.article)
                is Interation.Share -> context.showShareUi(interation.url)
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

private fun Context.openInternalBrowser(url: String, onError: () -> Unit) {
    TrackerHelper.sendButtonEvent(getString(R.string.tap_article_internal))
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, url)
    val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    val icon = bitmapFrom(this, R.drawable.ic_share) ?: return
    try {
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setToolbarColor(ContextCompat.getColor(this, R.color.background_toolbar))
            .setActionButton(icon, getString(R.string.share), pendingIntent)
            .build()
        customTabsIntent.intent.setPackage(CHROME_PACKAGE_NAME)
        customTabsIntent.launchUrl(this, Uri.parse(url))
    } catch (e: ActivityNotFoundException) {
        onError()
    }
}

private fun Context.openExternalBrowser(url: String, isLargeWindow: Boolean) {
    TrackerHelper.sendButtonEvent(getString(R.string.tap_article_external))
    val uri = Uri.parse(url)
    val launch = externalBrowserLaunch(
        // Read on every tap so that a change in the settings takes effect right away
        isOpenAdjacentEnabled = PreferenceHelper.isOpenExternalBrowserAdjacent,
        isLargeWindow = isLargeWindow,
    )
    try {
        startActivity(launch.toIntent(uri))
    } catch (e: ActivityNotFoundException) {
        if (launch == defaultBrowserLaunch) throw e
        // Chrome is not installed or is disabled
        startActivity(defaultBrowserLaunch.toIntent(uri))
    }
}

private fun Context.showShareUi(url: String) {
    TrackerHelper.sendButtonEvent(getString(R.string.share_article))
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, url)
    startActivity(intent)
}
