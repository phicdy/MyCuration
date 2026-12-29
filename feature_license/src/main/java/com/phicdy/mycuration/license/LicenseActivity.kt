package com.phicdy.mycuration.license

import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import com.phicdy.mycuration.feature.util.BackScaffold
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.resource.MyCurationTheme

class LicenseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        title = getString(R.string.license)
        setContent {
            MyCurationTheme {
                LicenseScreen(onNavigateUp = ::finish)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        changeTheme()
    }
}

@Composable
internal fun LicenseScreen(onNavigateUp: () -> Unit) {
    BackScaffold(title = stringResource(R.string.license), onNavigateUp = onNavigateUp) { innerPadding ->
        // Compose has no component to show HTML
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    loadUrl(LICENSE_URL)
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            onRelease = WebView::destroy,
        )
    }
}

private const val LICENSE_URL = "file:///android_asset/license.html"
