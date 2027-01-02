package com.phicdy.mycuration.feedsearch

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.domain.rss.RssParseExecutor
import com.phicdy.mycuration.domain.rss.RssParseResult
import com.phicdy.mycuration.domain.task.NetworkTaskManager
import com.phicdy.mycuration.util.UrlUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import javax.inject.Inject

data class FeedSearchUiState(
    /** Whether the top app bar shows the search field instead of the title. */
    val isSearching: Boolean = false,
    val isAdding: Boolean = false,
    val tutorial: FeedSearchTutorial? = null,
)

enum class FeedSearchTutorial { SEARCH, ADD }

sealed interface FeedSearchEvent {
    data class LoadPage(val url: String) : FeedSearchEvent

    /** The RSS was added, and the screen should be closed. */
    data object Added : FeedSearchEvent

    /** The RSS could not be added, and the screen should be closed. */
    data class AddingFailed(val url: String, val isInvalidUrl: Boolean) : FeedSearchEvent
}

@HiltViewModel
class FeedSearchViewModel @Inject constructor(
    private val helper: PreferenceHelper,
    private val networkTaskManager: NetworkTaskManager,
    private val rssRepository: RssRepository,
    private val executor: RssParseExecutor,
) : ViewModel() {

    val query: TextFieldState = TextFieldState()

    /** URL of the page shown last, to show it again when the screen is recreated. */
    var pageUrl: String? = null
        private set

    private val _uiState = MutableStateFlow(FeedSearchUiState())
    val uiState: StateFlow<FeedSearchUiState> = _uiState.asStateFlow()

    private val eventChannel = Channel<FeedSearchEvent>(Channel.UNLIMITED)
    val events: Flow<FeedSearchEvent> = eventChannel.receiveAsFlow()

    private var loadJob: Job? = null
    private var addJob: Job? = null

    /** Starts the tutorial for a new user, or else the search. Later calls do nothing. */
    fun load(isTutorialEnabled: Boolean) {
        if (loadJob != null) return
        loadJob = viewModelScope.launch {
            val showsTutorial = isTutorialEnabled && !helper.isFeedSearchTutorialFinished &&
                    // Users of the versions without the flag have seen the tutorial when they added an RSS
                    rssRepository.getAllFeeds().isEmpty()
            _uiState.update {
                if (showsTutorial) it.copy(tutorial = FeedSearchTutorial.SEARCH) else it.copy(isSearching = true)
            }
        }
    }

    fun onTutorialDismiss() {
        when (_uiState.value.tutorial) {
            FeedSearchTutorial.SEARCH -> _uiState.update { it.copy(tutorial = FeedSearchTutorial.ADD) }
            FeedSearchTutorial.ADD -> {
                helper.isFeedSearchTutorialFinished = true
                _uiState.update { it.copy(tutorial = null) }
            }
            null -> Unit
        }
    }

    fun startSearch() = _uiState.update { it.copy(isSearching = true) }

    /** Clears the query, or closes the search field if it is already empty. */
    fun clearSearch() {
        if (query.text.isEmpty()) _uiState.update { it.copy(isSearching = false) } else query.clearText()
    }

    /** Adds the RSS if the query is a URL, or else searches it with Google. */
    fun search() {
        val query = query.text.toString()
        when {
            query.isBlank() -> Unit
            UrlUtil.isCorrectUrl(query) -> addFeed(query)
            else -> {
                val url = "https://www.google.co.jp/search?q=${URLEncoder.encode(query, "utf-8")}"
                onPageStarted(url)
                eventChannel.trySend(FeedSearchEvent.LoadPage(url))
            }
        }
    }

    fun onPageStarted(url: String) {
        pageUrl = url
        query.setTextAndPlaceCursorAtEnd(url)
    }

    private fun addFeed(url: String) {
        if (addJob?.isActive == true) return
        addJob = viewModelScope.launch {
            _uiState.update { it.copy(isAdding = true) }
            // Do not stop halfway when the screen is closed
            val event = withContext(NonCancellable) { storeFeed(url) }
            _uiState.update { it.copy(isAdding = false) }
            eventChannel.send(event)
        }
    }

    private suspend fun storeFeed(url: String): FeedSearchEvent {
        var storedUrl: String? = null
        var failure = FeedSearchEvent.AddingFailed(url, isInvalidUrl = false)
        executor.start(url, object : RssParseExecutor.RssParseCallback {
            override fun succeeded(rssUrl: String) {
                storedUrl = rssUrl
            }

            override fun failed(reason: RssParseResult.FailedReason, url: String) {
                failure = FeedSearchEvent.AddingFailed(
                    url = url,
                    isInvalidUrl = reason == RssParseResult.FailedReason.INVALID_URL,
                )
            }
        })
        val feed = storedUrl?.let { rssRepository.getFeedByUrl(it) } ?: return failure
        networkTaskManager.updateFeed(feed)
        return FeedSearchEvent.Added
    }
}
