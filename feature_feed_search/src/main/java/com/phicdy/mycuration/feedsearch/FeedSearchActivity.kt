package com.phicdy.mycuration.feedsearch

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.feedurlhook.FeedUrlHookActivity
import com.phicdy.mycuration.resource.MyCurationTheme
import com.phicdy.mycuration.tracker.TrackerHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FeedSearchActivity : AppCompatActivity() {

    private val viewModel: FeedSearchViewModel by viewModels()
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        webView = createWebView()
        viewModel.pageUrl?.let(webView::loadUrl)
        viewModel.load(isTutorialEnabled = !BuildConfig.DEBUG && BuildConfig.BUILD_TYPE != "benchmark")
        setContent {
            MyCurationTheme {
                val uiState by viewModel.uiState.collectAsState()
                FeedSearchScreen(
                    uiState = uiState,
                    query = viewModel.query,
                    onNavigateUp = ::finish,
                    onSearchClick = viewModel::startSearch,
                    onClearClick = viewModel::clearSearch,
                    onSubmit = viewModel::search,
                    onAddClick = ::addCurrentPage,
                    onTutorialDismiss = viewModel::onTutorialDismiss,
                    // Compose has no component to show a web page
                    webPage = { modifier -> AndroidView(factory = { webView }, modifier = modifier) },
                )
            }
        }
        onBackPressedDispatcher.addCallback(this) {
            if (webView.canGoBack()) webView.goBack() else finish()
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.events.collect(::handleEvent) }
        }
    }

    override fun onResume() {
        super.onResume()
        changeTheme()
    }

    override fun onDestroy() {
        super.onDestroy()
        webView.destroy()
    }

    // Google Search needs JavaScript
    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView() = WebView(this).apply {
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = false

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                if (url != null) viewModel.onPageStarted(url)
            }
        }
        settings.javaScriptEnabled = true
    }

    private fun addCurrentPage() {
        val url = webView.url
        if (url.isNullOrEmpty()) return
        startActivity(
            Intent(Intent.ACTION_VIEW, url.toUri(), this, FeedUrlHookActivity::class.java)
        )
    }

    private fun handleEvent(event: FeedSearchEvent) {
        when (event) {
            is FeedSearchEvent.LoadPage -> webView.loadUrl(event.url)
            FeedSearchEvent.Added -> {
                showToast(R.string.add_rss_success)
                TrackerHelper.sendButtonEvent(getString(R.string.add_rss_input_url))
                finish()
            }
            is FeedSearchEvent.AddingFailed -> {
                showToast(
                    if (event.isInvalidUrl) R.string.add_rss_error_invalid_url else R.string.add_rss_error_generic
                )
                TrackerHelper.sendFailedParseUrl(getString(R.string.add_rss_input_url_error), event.url)
                finish()
            }
        }
    }

    private fun showToast(@StringRes message: Int) {
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
    }
}
