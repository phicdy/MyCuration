package com.phicdy.feature_register_filter

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.os.BundleCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.resource.MyCurationTheme
import com.phicdy.mycuration.tracker.TrackerHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFilterActivity : AppCompatActivity() {

    private val viewModel: RegisterFilterViewModel by viewModels()

    private val selectTargetFeeds = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
        ::updateSelectedFeeds
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        viewModel.load()
        setContent {
            MyCurationTheme {
                val targetFeeds by viewModel.targetFeeds.collectAsState()
                RegisterFilterScreen(
                    title = viewModel.title,
                    keyword = viewModel.keyword,
                    url = viewModel.url,
                    targetFeeds = targetFeeds,
                    onNavigateUp = ::finish,
                    onSaveClick = viewModel::save,
                    onTargetRssClick = {
                        selectTargetFeeds.launch(SelectFilterTargetRssActivity.createIntent(this, targetFeeds))
                    },
                )
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.events.collect(::handleEvent) }
        }
    }

    override fun onResume() {
        super.onResume()
        changeTheme()
    }

    private fun updateSelectedFeeds(result: ActivityResult) {
        if (result.resultCode != RESULT_OK) return
        val extras = result.data?.extras ?: return
        viewModel.setTargetFeeds(
            BundleCompat.getParcelableArrayList(extras, KEY_SELECTED_FEED, Feed::class.java).orEmpty()
        )
    }

    private fun handleEvent(event: RegisterFilterEvent) {
        when (event) {
            RegisterFilterEvent.InputError.EMPTY_TITLE -> {
                showToast(R.string.title_empty_error)
                TrackerHelper.sendButtonEvent(getString(R.string.add_new_filter_no_title))
            }
            RegisterFilterEvent.InputError.EMPTY_CONDITION -> {
                showToast(R.string.both_keyword_and_url_empty_error)
                TrackerHelper.sendButtonEvent(getString(R.string.add_new_filter_no_keyword_url))
            }
            RegisterFilterEvent.InputError.PERCENT_ONLY -> showToast(R.string.percent_only_error)
            RegisterFilterEvent.InputError.EMPTY_TARGET_RSS -> showToast(R.string.target_rss_empty_error)
            is RegisterFilterEvent.Saved -> {
                TrackerHelper.sendButtonEvent(
                    getString(if (event.isEdit) R.string.update_filter else R.string.add_new_filter)
                )
                showToast(if (event.isSucceeded) R.string.filter_saved else R.string.filter_saved_error)
                finish()
            }
        }
    }

    private fun showToast(@StringRes message: Int) {
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val KEY_EDIT_FILTER_ID = "editFilterId"
        const val KEY_SELECTED_FEED = "keySelectedFeed"
    }
}
