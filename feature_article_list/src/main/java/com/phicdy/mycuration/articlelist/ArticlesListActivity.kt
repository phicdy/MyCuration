package com.phicdy.mycuration.articlelist

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.phicdy.mycuration.advertisement.AdProvider
import com.phicdy.mycuration.articlelist.ui.ArticleDetailPane
import com.phicdy.mycuration.articlelist.ui.ArticlesListPanes
import com.phicdy.mycuration.articlelist.ui.ArticlesListScaffold
import com.phicdy.mycuration.articlelist.ui.firstVisibleItemPosition
import com.phicdy.mycuration.articlelist.ui.lastCompletelyVisibleItemPosition
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.resource.MyCurationTheme
import com.phicdy.mycuration.tracker.TrackerHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ArticlesListActivity : AppCompatActivity() {

    companion object {
        fun createIntent(context: Context, rssId: Int): Intent =
            Intent(context, ArticlesListActivity::class.java).apply {
                // ArticleListViewModel reads it from the SavedStateHandle that the extras populate
                putExtra(ArticleListViewModel.RSS_ID, rssId)
            }
    }

    @Inject
    lateinit var rssRepository: RssRepository

    @Inject
    lateinit var adProvider: AdProvider

    private val viewModel: ArticleListViewModel by viewModels()

    private var toolbarTitle: String by mutableStateOf("")

    /** Re-read on resume, so a change in the settings applies when coming back. */
    private var isOpenInternal: Boolean by mutableStateOf(PreferenceHelper.isOpenInternal)

    private val snackbarHostState = SnackbarHostState()

    private val detailRequests = MutableSharedFlow<SelectedArticle>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)

        // Set feed id and url from main activity
        val feedId = intent.getIntExtra(ArticleListViewModel.RSS_ID, Feed.ALL_FEED_ID)

        setContent {
            MyCurationTheme {
                ArticlesListPanes(
                    isOpenInternal = isOpenInternal,
                    detailRequests = detailRequests,
                    modifier = Modifier.systemBarsPadding(),
                    listPane = { isTwoPane, isLargeWindow, selectedArticle ->
                        val listState = rememberLazyListState()
                        // The list is in the same composition as the Scaffold, so its nested
                        // scroll reaches the top bar's connection on the Scaffold
                        ArticlesListScaffold(
                            title = toolbarTitle,
                            snackbarHostState = snackbarHostState,
                            onNavigateUp = ::finish,
                            onReadAllClick = ::markAllAsRead,
                            onSearch = ::openSearchResult,
                            onFabClick = { scrollDownAndMarkAsRead(listState) },
                        ) { innerPadding ->
                            Box(modifier = Modifier.padding(innerPadding)) {
                                ArticleListPane(
                                    viewModel = viewModel,
                                    adProvider = adProvider,
                                    searchQuery = null,
                                    listState = listState,
                                    onInternalBrowserError = ::showOpenInternalBrowserError,
                                    onFinish = ::finish,
                                    isTwoPane = isTwoPane,
                                    isLargeWindow = isLargeWindow,
                                    selectedArticleId = selectedArticle?.id,
                                    onOpenDetailPane = detailRequests::tryEmit,
                                )
                            }
                        }
                    },
                    detailPane = { selectedArticle ->
                        ArticleDetailPane(
                            article = selectedArticle,
                            onShareClick = ::shareArticle,
                            onOpenInBrowserClick = ::openArticleInBrowser,
                        )
                    },
                )
            }
        }

        lifecycleScope.launch {
            val trackerTitle = when (feedId) {
                Feed.ALL_FEED_ID -> {
                    // All article
                    toolbarTitle = getString(R.string.all)
                    getString(R.string.all)
                }

                else -> {
                    // Select a feed
                    val prefMgr = PreferenceHelper
                    prefMgr.setSearchFeedId(feedId)
                    toolbarTitle = rssRepository.getFeedById(feedId)?.title.orEmpty()
                    getString(R.string.ga_not_all_title)
                }
            }
            TrackerHelper.sendUiEvent(trackerTitle)
        }
    }

    private fun markAllAsRead() {
        TrackerHelper.sendButtonEvent(getString(R.string.read_all_articles))
        viewModel.markAllAsRead()
    }

    private fun scrollDownAndMarkAsRead(listState: LazyListState) {
        viewModel.scrollDownAndMarkAsRead(
            listState.firstVisibleItemPosition(),
            listState.lastCompletelyVisibleItemPosition(),
        )
        TrackerHelper.sendButtonEvent(getString(R.string.scroll_article_list))
    }

    private fun openSearchResult(query: String) {
        val intent = Intent(this, ArticleSearchResultActivity::class.java)
        intent.action = Intent.ACTION_SEARCH
        intent.putExtra(SearchManager.QUERY, query)
        startActivity(intent)
    }

    private fun shareArticle(article: SelectedArticle) {
        TrackerHelper.sendButtonEvent(getString(R.string.share_article))
        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, article.url)
        startActivity(intent)
    }

    private fun openArticleInBrowser(article: SelectedArticle) {
        TrackerHelper.sendButtonEvent(getString(R.string.tap_article_external))
        startActivity(Intent(Intent.ACTION_VIEW, article.url.toUri()))
    }

    private fun showOpenInternalBrowserError() {
        lifecycleScope.launch {
            snackbarHostState.showSnackbar(getString(R.string.open_internal_browser_error))
        }
    }

    override fun onResume() {
        super.onResume()
        changeTheme()
        isOpenInternal = PreferenceHelper.isOpenInternal
    }
}