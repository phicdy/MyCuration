package com.phicdy.mycuration.articlelist

import android.app.SearchManager
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phicdy.mycuration.articlelist.action.FetchAllArticleListActionCreator
import com.phicdy.mycuration.articlelist.action.FetchArticleListOfRssActionCreator
import com.phicdy.mycuration.articlelist.action.FetchCuratedArticleListActionCreator
import com.phicdy.mycuration.articlelist.action.FetchFavoriteArticleListActionCreator
import com.phicdy.mycuration.articlelist.action.FinishStateActionCreator
import com.phicdy.mycuration.articlelist.action.OpenUrlActionCreator
import com.phicdy.mycuration.articlelist.action.ReadAllArticlesActionCreator
import com.phicdy.mycuration.articlelist.action.ReadAllCuratedArticlesActionCreator
import com.phicdy.mycuration.articlelist.action.ReadAllFavoriteArticlesActionCreator
import com.phicdy.mycuration.articlelist.action.ReadArticleActionCreator
import com.phicdy.mycuration.articlelist.action.ScrollActionCreator
import com.phicdy.mycuration.articlelist.action.SearchArticleListActionCreator
import com.phicdy.mycuration.articlelist.action.ShareUrlActionCreator
import com.phicdy.mycuration.articlelist.action.SwipeActionCreator
import com.phicdy.mycuration.articlelist.action.UpdateFavoriteStatusActionCreator
import com.phicdy.mycuration.articlelist.ui.ArticleListUiState
import com.phicdy.mycuration.articlelist.ui.toUiState
import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.entity.Feed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Logic of the article list screen. Works with any owner whose [SavedStateHandle] has [RSS_ID],
 * [SEARCH_QUERY], [IS_FAVORITE] or [CURATION_ID], such as an activity (its intent extras). The
 * articles are fetched once when the view model is created, so they survive configuration
 * changes.
 *
 * Transitions that need a Context, like opening a browser or the share sheet, and scroll requests
 * are sent to the UI through [interactionEvents] (see [handleInteraction]).
 */
@HiltViewModel
class ArticleListViewModel @Inject constructor(
        savedStateHandle: SavedStateHandle,
        private val fetchArticleListOfRssActionCreator: FetchArticleListOfRssActionCreator,
        private val fetchAllArticleListActionCreator: FetchAllArticleListActionCreator,
        private val searchArticleListActionCreator: SearchArticleListActionCreator,
        private val fetchFavoriteArticleListActionCreator: FetchFavoriteArticleListActionCreator,
        private val fetchCuratedArticleListActionCreator: FetchCuratedArticleListActionCreator,
        private val updateFavoriteStatusActionCreator: UpdateFavoriteStatusActionCreator,
        private val finishStateActionCreator: FinishStateActionCreator,
        private val swipeActionCreator: SwipeActionCreator,
        private val readAllArticlesActionCreator: ReadAllArticlesActionCreator,
        private val readAllFavoriteArticlesActionCreator: ReadAllFavoriteArticlesActionCreator,
        private val readAllCuratedArticlesActionCreator: ReadAllCuratedArticlesActionCreator,
        private val readArticleActionCreator: ReadArticleActionCreator,
        private val openUrlActionCreator: OpenUrlActionCreator,
        private val shareUrlActionCreator: ShareUrlActionCreator,
        private val scrollActionCreator: ScrollActionCreator,
        private val preferenceHelper: PreferenceHelper,
        private val dispatcher: Dispatcher
): ViewModel() {

    companion object {
        const val RSS_ID = "RSS_ID"

        /** Query to search articles by. The same key as the extra of a search intent. */
        const val SEARCH_QUERY: String = SearchManager.QUERY

        /** Whether to show the favorite articles of all feeds. */
        const val IS_FAVORITE = "IS_FAVORITE"

        /** ID of the curation to show the articles of. */
        const val CURATION_ID = "CURATION_ID"
    }

    private val rssId: Int = savedStateHandle[RSS_ID] ?: Feed.ALL_FEED_ID

    private val searchQuery: String? = savedStateHandle[SEARCH_QUERY]

    private val isFavorite: Boolean = savedStateHandle[IS_FAVORITE] ?: false

    private val curationId: Int? = savedStateHandle[CURATION_ID]

    private val mutableChannel = Channel<Interation>(Channel.UNLIMITED)
    val interactionEvents: Flow<Interation> = mutableChannel.receiveAsFlow()

    private val mutableBinding = MutableStateFlow<ArticleListUiBinding>(ArticleListUiBinding.Init)

    private val mutableUiState = MutableStateFlow<ArticleListUiState>(ArticleListUiState.Loading)

    /**
     * Immutable snapshot of the list for rendering. Re-emitted after every action that changes
     * an item, including in-place status mutations by action creators.
     */
    val uiState: StateFlow<ArticleListUiState> = mutableUiState

    private val reducer = ArticleListReducer(viewModelScope, mutableChannel, mutableBinding, mutableUiState)

    /** Raw list that corresponds to the rows of the list, for position based action creators. */
    private val currentArticles: List<ArticleItem>
        get() = mutableBinding.value.toArticleItems()

    init {
        dispatcher.register(reducer)
        fetchArticles()
    }

    /**
     * Fetches the favorite articles if [isFavorite], the articles of the curation if [curationId]
     * is not null, searches articles by [searchQuery] if it is not null, otherwise fetches the
     * articles of the feed.
     */
    private fun fetchArticles() {
        if (isFavorite) {
            viewModelScope.launch { fetchFavoriteArticleListActionCreator.run() }
            return
        }
        if (curationId != null) {
            viewModelScope.launch { fetchCuratedArticleListActionCreator.run(curationId) }
            return
        }
        preferenceHelper.setSearchFeedId(rssId)
        viewModelScope.launch {
            when {
                searchQuery != null -> searchArticleListActionCreator.run(searchQuery)
                rssId == Feed.ALL_FEED_ID -> fetchAllArticleListActionCreator.run()
                else -> fetchArticleListOfRssActionCreator.run(rssId)
            }
        }
    }

    fun readAndOpenArticle(position: Int, isTwoPane: Boolean) {
        val articles = currentArticles
        viewModelScope.launch {
            readArticleActionCreator.run(position, articles)
            openUrlActionCreator.run(articles[position], isTwoPane)
        }
    }

    fun shareArticleUrl(position: Int) {
        val articles = currentArticles
        viewModelScope.launch {
            shareUrlActionCreator.run(position, articles)
        }
    }

    fun toggleFavorite(position: Int) {
        val articles = currentArticles
        viewModelScope.launch {
            updateFavoriteStatusActionCreator.run(position, articles)
        }
    }

    /** Applies the swipe action and then finishes the screen if all articles are read. */
    fun applySwipeAction(position: Int, direction: Int, isTwoPane: Boolean) {
        val articles = currentArticles
        viewModelScope.launch {
            swipeActionCreator.run(position, direction, articles)
            // The action creator updates the status of the articles in place
            finishStateActionCreator.run(articles, isTwoPane)
        }
    }

    /**
     * Marks all articles as read and then finishes the screen if the setting allows it. The
     * favorites stay open.
     */
    fun markAllAsRead(isTwoPane: Boolean) {
        val articles = currentArticles
        if (isFavorite) {
            viewModelScope.launch {
                readAllFavoriteArticlesActionCreator.run(articles)
                // The action creator updates the status of the articles in place and dispatches no
                // action for the list, so refresh the rows here
                mutableUiState.value = mutableBinding.value.toUiState()
            }
            return
        }
        if (curationId != null) {
            viewModelScope.launch {
                readAllCuratedArticlesActionCreator.run(articles)
                // Same as the favorites, no action is dispatched for the list
                mutableUiState.value = mutableBinding.value.toUiState()
                finishStateActionCreator.run(articles, isTwoPane)
            }
            return
        }
        viewModelScope.launch {
            readAllArticlesActionCreator.run(rssId, articles)
            // The action creator updates the status of the articles in place
            finishStateActionCreator.run(articles, isTwoPane)
        }
    }

    /** Finishes the screen if all articles are read and the setting allows it. */
    fun finishIfAllRead(isTwoPane: Boolean) {
        viewModelScope.launch {
            finishStateActionCreator.run(currentArticles, isTwoPane)
        }
    }

    fun scrollDownAndMarkAsRead(firstVisibleItemPosition: Int, lastCompletelyVisibleItemPosition: Int) {
        viewModelScope.launch {
            scrollActionCreator.run(
                    firstVisibleItemPosition,
                    lastCompletelyVisibleItemPosition,
                    currentArticles
            )
        }
    }

    override fun onCleared() {
        dispatcher.unregister(reducer)
        super.onCleared()
    }
}