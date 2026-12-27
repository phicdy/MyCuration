package com.phicdy.mycuration.curatedarticlelist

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
import androidx.lifecycle.lifecycleScope
import com.phicdy.mycuration.advertisement.AdProvider
import com.phicdy.mycuration.articlelist.ActivityArticleListNavigator
import com.phicdy.mycuration.articlelist.ArticleListPane
import com.phicdy.mycuration.articlelist.ArticleListViewModel
import com.phicdy.mycuration.articlelist.ArticleSearchResultActivity
import com.phicdy.mycuration.articlelist.ui.ArticlesListScaffold
import com.phicdy.mycuration.articlelist.ui.firstVisibleItemPosition
import com.phicdy.mycuration.articlelist.ui.lastCompletelyVisibleItemPosition
import com.phicdy.mycuration.data.repository.CurationRepository
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.feature_curated_article_list.R
import com.phicdy.mycuration.resource.MyCurationTheme
import com.phicdy.mycuration.tracker.TrackerHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CuratedArticlesListActivity : AppCompatActivity() {

    companion object {
        private const val DEFAULT_CURATION_ID = -1

        fun createIntent(context: Context, curationId: Int): Intent =
            Intent(context, CuratedArticlesListActivity::class.java).apply {
                // ArticleListViewModel reads it from the SavedStateHandle that the extras populate
                putExtra(ArticleListViewModel.CURATION_ID, curationId)
            }
    }

    @Inject
    lateinit var curationRepository: CurationRepository

    @Inject
    lateinit var adProvider: AdProvider

    private val viewModel: ArticleListViewModel by viewModels()

    private var toolbarTitle: String by mutableStateOf("")

    private val snackbarHostState = SnackbarHostState()

    // The curated articles are always shown in a single pane, so no detail pane is needed
    private val navigator = ActivityArticleListNavigator(
        activity = this,
        onInternalBrowserError = ::showOpenInternalBrowserError,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)

        setContent {
            MyCurationTheme {
                val listState = rememberLazyListState()
                ArticlesListScaffold(
                    title = toolbarTitle,
                    snackbarHostState = snackbarHostState,
                    onNavigateUp = ::finish,
                    onReadAllClick = ::markAllAsRead,
                    onSearch = ::openSearchResult,
                    onFabClick = { scrollDownAndMarkAsRead(listState) },
                    modifier = Modifier.systemBarsPadding(),
                    hidesTopBarOnScroll = false,
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        ArticleListPane(
                            viewModel = viewModel,
                            adProvider = adProvider,
                            listState = listState,
                            navigator = navigator,
                            showsFavorite = false,
                        )
                    }
                }
            }
        }

        val curationId = intent.getIntExtra(ArticleListViewModel.CURATION_ID, DEFAULT_CURATION_ID)
        lifecycleScope.launch {
            toolbarTitle = curationRepository.getCurationNameById(curationId)
            title = toolbarTitle
        }
        TrackerHelper.sendUiEvent(getString(R.string.curation))
    }

    private fun markAllAsRead() {
        TrackerHelper.sendButtonEvent(getString(R.string.read_all_articles))
        viewModel.markAllAsRead(isTwoPane = false)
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

    private fun showOpenInternalBrowserError() {
        lifecycleScope.launch {
            snackbarHostState.showSnackbar(getString(R.string.open_internal_browser_error))
        }
    }

    override fun onResume() {
        super.onResume()
        changeTheme()
    }
}
