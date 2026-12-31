package com.phicdy.feature_register_filter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.entity.Feed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Starts with the feeds of [SelectFilterTargetRssActivity.TARGET_RSS] selected. */
@HiltViewModel
class SelectFilterTargetRssViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val rssRepository: RssRepository,
) : ViewModel() {

    private val mutableFeeds = MutableStateFlow(emptyList<Feed>())
    val feeds: StateFlow<List<Feed>> = mutableFeeds.asStateFlow()

    private val mutableSelection = MutableStateFlow(
        FeedSelection(savedStateHandle.get<ArrayList<Feed>>(SelectFilterTargetRssActivity.TARGET_RSS).orEmpty())
    )
    val selection: StateFlow<FeedSelection> = mutableSelection.asStateFlow()

    fun load() {
        viewModelScope.launch { mutableFeeds.value = rssRepository.getAllFeeds() }
    }

    fun toggle(feed: Feed) {
        mutableSelection.value = mutableSelection.value.toggle(feed)
    }

    fun toggleAll() {
        // Not loaded yet
        if (feeds.value.isEmpty()) return
        mutableSelection.value = mutableSelection.value.toggleAll(feeds.value)
    }
}
