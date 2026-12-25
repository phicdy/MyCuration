package com.phicdy.mycuration.articlelist

import android.app.SearchManager
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowCompat
import com.google.android.material.snackbar.Snackbar
import com.phicdy.mycuration.advertisement.AdProvider
import com.phicdy.mycuration.feature.util.applySystemBarInsetsAsPadding
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.resource.MyCurationTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ArticleSearchResultActivity : AppCompatActivity() {

    @Inject
    lateinit var adProvider: AdProvider

    private val viewModel: ArticleListViewModel by viewModels()

    private val navigator = ArticleListNavigator(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        setContentView(R.layout.activity_article_search_result)
        findViewById<View>(R.id.app_bar_article_search_result).applySystemBarInsetsAsPadding(top = true)
        val composeView = findViewById<ComposeView>(R.id.compose_article_search_result)
        composeView.applySystemBarInsetsAsPadding(bottom = true)

        val searchQuery = if (intent.action == Intent.ACTION_SEARCH) {
            intent.getStringExtra(SearchManager.QUERY).orEmpty()
        } else {
            null
        }
        composeView.setContent {
            MyCurationTheme {
                ArticleListPane(
                    viewModel = viewModel,
                    adProvider = adProvider,
                    searchQuery = searchQuery,
                    listState = rememberLazyListState(),
                    onOpenInternalBrowser = { url ->
                        navigator.openInternalBrowser(url, onError = ::showOpenInternalBrowserError)
                    },
                    // Not next to the app: this screen does not support large windows
                    onOpenExternalBrowser = { url -> navigator.openExternalBrowser(url, isLargeWindow = false) },
                    onShare = navigator::share,
                    onFinish = ::finish,
                )
            }
        }
        initToolbar()
    }

    private fun initToolbar() {
        val toolbar = findViewById(R.id.toolbar_article_search_result) as Toolbar
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar
        if (actionBar != null) {
            // Show back arrow icon
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setDisplayShowHomeEnabled(true)
            actionBar.title = getString(R.string.search_result)
        }
    }

    private fun showOpenInternalBrowserError() {
        Snackbar.make(findViewById(android.R.id.content), R.string.open_internal_browser_error, Snackbar.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        changeTheme()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> finish()
        }
        return true
    }
}
