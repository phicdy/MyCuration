package com.phicdy.mycuration.articlelist

import androidx.lifecycle.SavedStateHandle
import com.phicdy.action.articlelist.ReadAllArticlesAction
import com.phicdy.mycuration.articlelist.action.FetchAllArticleListActionCreator
import com.phicdy.mycuration.articlelist.action.FetchArticleAction
import com.phicdy.mycuration.articlelist.action.FetchArticleListOfRssActionCreator
import com.phicdy.mycuration.articlelist.action.FetchCuratedArticleListActionCreator
import com.phicdy.mycuration.articlelist.action.FetchFavoriteArticleListActionCreator
import com.phicdy.mycuration.articlelist.action.FinishStateActionCreator
import com.phicdy.mycuration.articlelist.action.OpenUrlActionCreator
import com.phicdy.mycuration.articlelist.action.ReadAllArticlesActionCreator
import com.phicdy.mycuration.articlelist.action.ReadAllCuratedArticlesActionCreator
import com.phicdy.mycuration.articlelist.action.ReadAllFavoriteArticlesActionCreator
import com.phicdy.mycuration.articlelist.action.ReadArticleActionCreator
import com.phicdy.mycuration.articlelist.action.ReadArticlePositionAction
import com.phicdy.mycuration.articlelist.action.ScrollAction
import com.phicdy.mycuration.articlelist.action.ScrollActionCreator
import com.phicdy.mycuration.articlelist.action.SearchArticleListActionCreator
import com.phicdy.mycuration.articlelist.action.ShareUrlActionCreator
import com.phicdy.mycuration.articlelist.action.SwipeAction
import com.phicdy.mycuration.articlelist.action.SwipeActionCreator
import com.phicdy.mycuration.articlelist.action.UpdateFavoriteStatusActionCreator
import com.phicdy.mycuration.articlelist.ui.ArticleListUiState
import com.phicdy.mycuration.articlelist.ui.ArticleRowUi
import com.phicdy.mycuration.core.Action
import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.entity.Article
import com.phicdy.mycuration.entity.FavoritableArticle
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.entity.ReadAllArticles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.clearInvocations
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class ArticleListViewModelTest {

    private val dispatcher = Dispatcher()
    private val fetchArticleListOfRssActionCreator = mock<FetchArticleListOfRssActionCreator>()
    private val fetchAllArticleListActionCreator = mock<FetchAllArticleListActionCreator>()
    private val searchArticleListActionCreator = mock<SearchArticleListActionCreator>()
    private val fetchFavoriteArticleListActionCreator = mock<FetchFavoriteArticleListActionCreator>()
    private val fetchCuratedArticleListActionCreator = mock<FetchCuratedArticleListActionCreator>()
    private val updateFavoriteStatusActionCreator = mock<UpdateFavoriteStatusActionCreator>()
    private val finishStateActionCreator = mock<FinishStateActionCreator>()
    private val swipeActionCreator = mock<SwipeActionCreator>()
    private val readAllArticlesActionCreator = mock<ReadAllArticlesActionCreator>()
    private val readAllFavoriteArticlesActionCreator = mock<ReadAllFavoriteArticlesActionCreator>()
    private val readAllCuratedArticlesActionCreator = mock<ReadAllCuratedArticlesActionCreator>()
    private val readArticleActionCreator = mock<ReadArticleActionCreator>()
    private val openUrlActionCreator = mock<OpenUrlActionCreator>()
    private val shareUrlActionCreator = mock<ShareUrlActionCreator>()
    private val scrollActionCreator = mock<ScrollActionCreator>()
    private val preferenceHelper = mock<PreferenceHelper>()
    private lateinit var viewModel: ArticleListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = createViewModel(SavedStateHandle())
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle): ArticleListViewModel = ArticleListViewModel(
        savedStateHandle = savedStateHandle,
        fetchArticleListOfRssActionCreator = fetchArticleListOfRssActionCreator,
        fetchAllArticleListActionCreator = fetchAllArticleListActionCreator,
        searchArticleListActionCreator = searchArticleListActionCreator,
        fetchFavoriteArticleListActionCreator = fetchFavoriteArticleListActionCreator,
        fetchCuratedArticleListActionCreator = fetchCuratedArticleListActionCreator,
        updateFavoriteStatusActionCreator = updateFavoriteStatusActionCreator,
        finishStateActionCreator = finishStateActionCreator,
        swipeActionCreator = swipeActionCreator,
        readAllArticlesActionCreator = readAllArticlesActionCreator,
        readAllFavoriteArticlesActionCreator = readAllFavoriteArticlesActionCreator,
        readAllCuratedArticlesActionCreator = readAllCuratedArticlesActionCreator,
        readArticleActionCreator = readArticleActionCreator,
        openUrlActionCreator = openUrlActionCreator,
        shareUrlActionCreator = shareUrlActionCreator,
        scrollActionCreator = scrollActionCreator,
        preferenceHelper = preferenceHelper,
        dispatcher = dispatcher
    )

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun article(id: Int) = FavoritableArticle(
        id = id,
        title = "title$id",
        url = "url$id",
        status = Article.UNREAD,
        point = "1",
        postedDate = 0,
        feedId = 1,
        feedTitle = "feed",
        feedIconPath = "icon",
        isFavorite = false
    )

    private fun readFlags(): List<Boolean> =
        (viewModel.uiState.value as ArticleListUiState.Loaded).rows
            .filterIsInstance<ArticleRowUi.Content>()
            .map { it.isRead }

    @Test
    fun `initial state is loading`() {
        assertThat(viewModel.uiState.value).isEqualTo(ArticleListUiState.Loading)
    }

    @Test
    fun `when articles are fetched then rows are emitted`() = runTest {
        dispatcher.dispatch(FetchArticleAction(listOf(ArticleItem.Content(article(1)), ArticleItem.Advertisement)))
        val state = viewModel.uiState.value as ArticleListUiState.Loaded
        assertThat(state.rows).hasSize(2)
        assertThat(state.rows[1]).isInstanceOf(ArticleRowUi.Advertisement::class.java)
    }

    @Test
    fun `when empty list is fetched then no article state is emitted`() = runTest {
        dispatcher.dispatch(FetchArticleAction(emptyList()))
        assertThat(viewModel.uiState.value)
            .isEqualTo(ArticleListUiState.Empty(ArticleListUiState.EmptyReason.NO_ARTICLE))
    }

    @Test
    fun `when article is read in place then new state is emitted`() =
        assertReSnapshotAfter { ReadArticlePositionAction(0) }

    @Test
    fun `when article is swiped in place then new state is emitted`() =
        assertReSnapshotAfter { SwipeAction(0) }

    @Test
    fun `when articles are read by scroll in place then new state is emitted`() =
        assertReSnapshotAfter { ScrollAction(1) }

    @Test
    fun `when all articles are read in place then new state is emitted`() =
        assertReSnapshotAfter { ReadAllArticlesAction(ReadAllArticles(1)) }

    @Test
    fun `when created without feed ID then all articles are fetched once`() = runTest {
        // The view model of setUp() has no feed ID
        verify(preferenceHelper).setSearchFeedId(Feed.ALL_FEED_ID)
        verify(fetchAllArticleListActionCreator, times(1)).run()
        verifyNoInteractions(fetchArticleListOfRssActionCreator, searchArticleListActionCreator)
    }

    @Test
    fun `when created with feed ID then articles of the feed are fetched`() = runTest {
        clearFetchInvocations()
        createViewModel(SavedStateHandle(mapOf(ArticleListViewModel.RSS_ID to 3)))
        verify(preferenceHelper).setSearchFeedId(3)
        verify(fetchArticleListOfRssActionCreator).run(3)
        verifyNoInteractions(fetchAllArticleListActionCreator, searchArticleListActionCreator)
    }

    @Test
    fun `when created with search query then articles are searched`() = runTest {
        clearFetchInvocations()
        createViewModel(SavedStateHandle(mapOf(ArticleListViewModel.SEARCH_QUERY to "query")))
        verify(searchArticleListActionCreator).run("query")
        verifyNoInteractions(fetchAllArticleListActionCreator, fetchArticleListOfRssActionCreator)
    }

    @Test
    fun `when created for favorites then favorite articles are fetched without changing search feed`() = runTest {
        clearFetchInvocations()
        createViewModel(SavedStateHandle(mapOf(ArticleListViewModel.IS_FAVORITE to true)))
        verify(fetchFavoriteArticleListActionCreator, times(1)).run()
        verifyNoInteractions(
            preferenceHelper,
            fetchAllArticleListActionCreator,
            fetchArticleListOfRssActionCreator,
            searchArticleListActionCreator,
        )
    }

    @Test
    fun `when all favorites are marked as read then rows are refreshed and the screen stays open`() = runTest {
        viewModel = createViewModel(SavedStateHandle(mapOf(ArticleListViewModel.IS_FAVORITE to true)))
        val items = fetchArticles()
        whenever(readAllFavoriteArticlesActionCreator.run(items)).doSuspendableAnswer {
            // The action creator mutates the status in place without dispatching an action
            items.forEach { (it as ArticleItem.Content).value.status = Article.READ }
        }
        assertThat(readFlags()).containsExactly(false, false)

        viewModel.markAllAsRead(isTwoPane = false)

        verify(readAllFavoriteArticlesActionCreator).run(items)
        assertThat(readFlags()).containsExactly(true, true)
        verifyNoInteractions(readAllArticlesActionCreator, finishStateActionCreator)
    }

    @Test
    fun `when created with curation ID then articles of the curation are fetched without changing search feed`() = runTest {
        clearFetchInvocations()
        createViewModel(SavedStateHandle(mapOf(ArticleListViewModel.CURATION_ID to 5)))
        verify(fetchCuratedArticleListActionCreator, times(1)).run(5)
        verifyNoInteractions(
            preferenceHelper,
            fetchAllArticleListActionCreator,
            fetchArticleListOfRssActionCreator,
            searchArticleListActionCreator,
            fetchFavoriteArticleListActionCreator,
        )
    }

    @Test
    fun `when all curated articles are marked as read then rows are refreshed and finish state is checked`() = runTest {
        viewModel = createViewModel(SavedStateHandle(mapOf(ArticleListViewModel.CURATION_ID to 5)))
        val items = fetchArticles()
        whenever(readAllCuratedArticlesActionCreator.run(items)).doSuspendableAnswer {
            // The action creator mutates the status in place without dispatching a list action
            items.forEach { (it as ArticleItem.Content).value.status = Article.READ }
        }

        viewModel.markAllAsRead(isTwoPane = false)

        assertThat(readFlags()).containsExactly(true, true)
        val order = inOrder(readAllCuratedArticlesActionCreator, finishStateActionCreator)
        order.verify(readAllCuratedArticlesActionCreator).run(items)
        order.verify(finishStateActionCreator).run(items, false)
        verifyNoInteractions(readAllArticlesActionCreator, readAllFavoriteArticlesActionCreator)
    }

    @Test
    fun `when article is tapped then it is read and opened`() = runTest {
        val items = fetchArticles()
        viewModel.readAndOpenArticle(position = 1, isTwoPane = true)
        verify(readArticleActionCreator).run(1, items)
        verify(openUrlActionCreator).run(items[1], true)
    }

    @Test
    fun `when article is long tapped then its URL is shared`() = runTest {
        val items = fetchArticles()
        viewModel.shareArticleUrl(position = 0)
        verify(shareUrlActionCreator).run(0, items)
    }

    @Test
    fun `when favorite is toggled then favorite status is updated`() = runTest {
        val items = fetchArticles()
        viewModel.toggleFavorite(position = 1)
        verify(updateFavoriteStatusActionCreator).run(1, items)
    }

    @Test
    fun `when article is swiped then swipe action is applied`() = runTest {
        val items = fetchArticles()
        viewModel.applySwipeAction(position = 0, direction = 4, isTwoPane = false)
        verify(swipeActionCreator).run(0, 4, items)
    }

    @Test
    fun `when article is swiped then finish state is checked after the swipe with pane state`() = runTest {
        val items = fetchArticles()
        viewModel.applySwipeAction(position = 0, direction = 4, isTwoPane = true)
        val order = inOrder(swipeActionCreator, finishStateActionCreator)
        order.verify(swipeActionCreator).run(0, 4, items)
        order.verify(finishStateActionCreator).run(items, true)
    }

    @Test
    fun `when all articles are marked as read then articles of the feed are read`() = runTest {
        val viewModel = createViewModel(SavedStateHandle(mapOf(ArticleListViewModel.RSS_ID to 3)))
        val items = fetchArticles()
        viewModel.markAllAsRead(isTwoPane = false)
        verify(readAllArticlesActionCreator).run(3, items)
    }

    @Test
    fun `when all articles are marked as read then finish state is checked after reading with pane state`() = runTest {
        val items = fetchArticles()
        viewModel.markAllAsRead(isTwoPane = false)
        val order = inOrder(readAllArticlesActionCreator, finishStateActionCreator)
        order.verify(readAllArticlesActionCreator).run(Feed.ALL_FEED_ID, items)
        order.verify(finishStateActionCreator).run(items, false)
    }

    @Test
    fun `when finish is requested then finish state is checked with pane state`() = runTest {
        val items = fetchArticles()
        viewModel.finishIfAllRead(isTwoPane = true)
        verify(finishStateActionCreator).run(items, true)
    }

    @Test
    fun `when scrolled down then visible articles are read`() = runTest {
        val items = fetchArticles()
        viewModel.scrollDownAndMarkAsRead(firstVisibleItemPosition = 0, lastCompletelyVisibleItemPosition = 1)
        verify(scrollActionCreator).run(0, 1, items)
    }

    /** Forgets the fetch of the view model of setUp(). */
    private fun clearFetchInvocations() {
        clearInvocations(
            preferenceHelper,
            fetchAllArticleListActionCreator,
            fetchArticleListOfRssActionCreator,
            searchArticleListActionCreator,
        )
    }

    private suspend fun fetchArticles(): List<ArticleItem> {
        val items = listOf(ArticleItem.Content(article(1)), ArticleItem.Content(article(2)))
        dispatcher.dispatch(FetchArticleAction(items))
        return items
    }

    private fun assertReSnapshotAfter(action: () -> Action<*>) = runTest {
        val first = article(1)
        val second = article(2)
        dispatcher.dispatch(FetchArticleAction(listOf(ArticleItem.Content(first), ArticleItem.Content(second))))
        val before = viewModel.uiState.value
        assertThat(readFlags()).containsExactly(false, false)

        // Simulate action creators which mutate the status in place
        first.status = Article.READ
        dispatcher.dispatch(action())

        assertThat(viewModel.uiState.value).isNotSameAs(before)
        assertThat(readFlags()).containsExactly(true, false)
    }
}
