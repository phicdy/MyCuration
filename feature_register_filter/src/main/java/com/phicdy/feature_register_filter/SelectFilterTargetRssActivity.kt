package com.phicdy.feature_register_filter

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.resource.MyCurationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SelectFilterTargetRssActivity : AppCompatActivity() {

    private val viewModel: SelectFilterTargetRssViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        viewModel.load()
        title = getString(R.string.title_select_filter_rss)
        setContent {
            MyCurationTheme {
                val feeds by viewModel.feeds.collectAsState()
                val selection by viewModel.selection.collectAsState()
                SelectFilterTargetRssScreen(
                    feeds = feeds,
                    selection = selection,
                    onNavigateUp = ::finish,
                    onFeedClick = viewModel::toggle,
                    onToggleAllClick = viewModel::toggleAll,
                    onDoneClick = { finishWith(selection.toList()) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        changeTheme()
    }

    private fun finishWith(selectedFeeds: List<Feed>) {
        val data = Intent().putParcelableArrayListExtra(
            RegisterFilterActivity.KEY_SELECTED_FEED,
            ArrayList(selectedFeeds),
        )
        setResult(RESULT_OK, data)
        finish()
    }

    companion object {
        const val TARGET_RSS = "targetRss"

        fun createIntent(context: Context, selectedFeeds: List<Feed>): Intent =
            Intent(context, SelectFilterTargetRssActivity::class.java)
                .putParcelableArrayListExtra(TARGET_RSS, ArrayList(selectedFeeds))
    }
}
