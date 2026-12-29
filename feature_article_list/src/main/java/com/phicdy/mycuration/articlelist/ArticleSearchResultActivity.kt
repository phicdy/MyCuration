package com.phicdy.mycuration.articlelist

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.SnackbarHostState
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.phicdy.mycuration.advertisement.AdProvider
import com.phicdy.mycuration.articlelist.ui.ArticleSearchResultScaffold
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.resource.MyCurationTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ArticleSearchResultActivity : AppCompatActivity() {

    @Inject
    lateinit var adProvider: AdProvider

    // Searches by the query extra of the intent (ArticleListViewModel.SEARCH_QUERY)
    private val viewModel: ArticleListViewModel by viewModels()

    private val snackbarHostState = SnackbarHostState()

    // The search result is always shown in a single pane, so no detail pane is needed
    private val navigator = ActivityArticleListNavigator(
        activity = this,
        onInternalBrowserError = ::showOpenInternalBrowserError,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        title = getString(R.string.search_result)

        setContent {
            MyCurationTheme {
                ArticleSearchResultScaffold(
                    snackbarHostState = snackbarHostState,
                    onNavigateUp = ::finish,
                    modifier = Modifier.systemBarsPadding(),
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        ArticleListPane(
                            viewModel = viewModel,
                            adProvider = adProvider,
                            listState = rememberLazyListState(),
                            navigator = navigator,
                        )
                    }
                }
            }
        }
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
