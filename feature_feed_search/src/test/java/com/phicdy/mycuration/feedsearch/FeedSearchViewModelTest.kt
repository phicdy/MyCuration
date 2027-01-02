package com.phicdy.mycuration.feedsearch

import android.content.Context
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.domain.rss.RssParseExecutor
import com.phicdy.mycuration.domain.rss.RssParseResult
import com.phicdy.mycuration.domain.task.NetworkTaskManager
import com.phicdy.mycuration.entity.Feed
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class FeedSearchViewModelTest {

    private val networkTaskManager = mock<NetworkTaskManager>()
    private val rssRepository = mock<RssRepository>()
    private val executor = mock<RssParseExecutor>()
    private val viewModel = createViewModel()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        PreferenceHelper.setUp(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `new user sees the tutorial only once`() = runTest {
        whenever(rssRepository.getAllFeeds()).thenReturn(emptyList())

        viewModel.load(isTutorialEnabled = true)
        assertThat(viewModel.uiState.value).isEqualTo(FeedSearchUiState(tutorial = FeedSearchTutorial.SEARCH))
        viewModel.onTutorialDismiss()
        assertThat(viewModel.uiState.value).isEqualTo(FeedSearchUiState(tutorial = FeedSearchTutorial.ADD))
        viewModel.onTutorialDismiss()
        assertThat(viewModel.uiState.value).isEqualTo(FeedSearchUiState())

        val reopened = createViewModel().apply { load(isTutorialEnabled = true) }
        assertThat(reopened.uiState.value).isEqualTo(FeedSearchUiState(isSearching = true))
    }

    @Test
    fun `user who has rss starts with search`() = runTest {
        whenever(rssRepository.getAllFeeds()).thenReturn(listOf(FEED))

        viewModel.load(isTutorialEnabled = true)

        assertThat(viewModel.uiState.value).isEqualTo(FeedSearchUiState(isSearching = true))
    }

    @Test
    fun `when screen is recreated then closed search field is not opened again`() = runTest {
        viewModel.load(isTutorialEnabled = false)
        viewModel.clearSearch()

        viewModel.load(isTutorialEnabled = false)

        assertThat(viewModel.uiState.value.isSearching).isFalse()
    }

    @Test
    fun `clear button clears the query and then closes the search field`() {
        viewModel.startSearch()
        viewModel.query.setTextAndPlaceCursorAtEnd("a")

        viewModel.clearSearch()
        assertThat(viewModel.query.text.toString()).isEmpty()
        assertThat(viewModel.uiState.value.isSearching).isTrue()

        viewModel.clearSearch()
        assertThat(viewModel.uiState.value.isSearching).isFalse()
    }

    @Test
    fun `when words are submitted then they are searched with Google`() = runTest {
        search("あい う")

        val url = "https://www.google.co.jp/search?q=%E3%81%82%E3%81%84+%E3%81%86"
        assertThat(viewModel.events.first()).isEqualTo(FeedSearchEvent.LoadPage(url))
        assertThat(viewModel.query.text.toString()).isEqualTo(url)
        assertThat(viewModel.pageUrl).isEqualTo(url)
        assertThat(viewModel.uiState.value.isAdding).isFalse()
        verify(executor, never()).start(any(), any())
    }

    @Test
    fun `when page is opened then its url is shown`() {
        viewModel.onPageStarted(URL)

        assertThat(viewModel.query.text.toString()).isEqualTo(URL)
        assertThat(viewModel.pageUrl).isEqualTo(URL)
    }

    @Test
    fun `when url is submitted then its rss is added`() = runTest {
        val parsing = CompletableDeferred<Unit>()
        whenExecuted {
            parsing.await()
            succeeded(URL)
        }
        whenever(rssRepository.getFeedByUrl(URL)).thenReturn(FEED)

        search(URL)
        assertThat(viewModel.uiState.value.isAdding).isTrue()
        parsing.complete(Unit)

        assertThat(viewModel.events.first()).isEqualTo(FeedSearchEvent.Added)
        assertThat(viewModel.uiState.value.isAdding).isFalse()
        verify(networkTaskManager).updateFeed(FEED)
    }

    @Test
    fun `when rss cannot be added then the failure is sent`() = runTest {
        whenExecuted { failed(RssParseResult.FailedReason.INVALID_URL, URL) }
        search(URL)
        assertThat(viewModel.events.first()).isEqualTo(FeedSearchEvent.AddingFailed(URL, isInvalidUrl = true))

        whenExecuted { failed(RssParseResult.FailedReason.NOT_FOUND, URL) }
        search(URL)
        assertThat(viewModel.events.first()).isEqualTo(FeedSearchEvent.AddingFailed(URL, isInvalidUrl = false))
    }

    @Test
    fun `when added rss is not stored then the failure is sent`() = runTest {
        whenExecuted { succeeded(URL) }
        whenever(rssRepository.getFeedByUrl(URL)).thenReturn(null)

        search(URL)

        assertThat(viewModel.events.first()).isEqualTo(FeedSearchEvent.AddingFailed(URL, isInvalidUrl = false))
        verify(networkTaskManager, never()).updateFeed(any())
    }

    private fun search(query: String) {
        viewModel.query.setTextAndPlaceCursorAtEnd(query)
        viewModel.search()
    }

    private suspend fun whenExecuted(answer: suspend RssParseExecutor.RssParseCallback.() -> Unit) {
        whenever(executor.start(any(), any())).doSuspendableAnswer {
            it.getArgument<RssParseExecutor.RssParseCallback>(1).answer()
        }
    }

    private fun createViewModel() =
        FeedSearchViewModel(PreferenceHelper, networkTaskManager, rssRepository, executor)

    private companion object {
        const val URL = "https://example.com/rss.xml"
        val FEED = Feed(id = 1, title = "feed", url = URL)
    }
}
