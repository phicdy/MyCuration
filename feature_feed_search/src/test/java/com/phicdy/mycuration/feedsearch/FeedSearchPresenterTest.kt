package com.phicdy.mycuration.feedsearch

import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.domain.rss.RssParseExecutor
import com.phicdy.mycuration.domain.rss.RssParseResult
import com.phicdy.mycuration.domain.rss.RssParser
import com.phicdy.mycuration.domain.task.NetworkTaskManager
import com.phicdy.mycuration.entity.Feed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class FeedSearchPresenterTest {

    private lateinit var networkTaskManager: NetworkTaskManager
    private lateinit var parser: RssParser
    private lateinit var executor: RssParseExecutor
    private val rssRepository = mock<RssRepository>()
    private lateinit var view: FeedSearchView

    @Before
    fun setup() {
        networkTaskManager = mock()
        parser = mock()
        executor = mock()
        view = mock()
    }

    @Test
    fun `when fab is clicked in empty then feed hook activity does not show`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.onFabClicked("")
        verify(view, times(0)).startFeedUrlHookActivity("")
    }

    @Test
    fun `when fab is clicked with url then feed hook activity shows`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.onFabClicked("http://www.google.com")
        verify(view, times(1)).startFeedUrlHookActivity("http://www.google.com")
    }

    @Test
    fun `when handle url then progress dialog shows`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.handle("http://www.google.com")
        verify(view, times(1)).showProgressBar()
    }

    @Test
    fun `when handle url then the url is not Loaded in web view`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.handle("http://www.google.com")
        verify(view, times(0)).load("http://www.google.com")
    }

    @Test
    fun `when handle not url then google search is executed in web view`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.handle("abc")
        val url = "https://www.google.co.jp/search?q=abc"
        verify(view, times(1)).load(url)
    }

    @Test
    fun `when handle not url Japanese then google search is executed in web view`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.handle("あいうえお")
        val url = "https://www.google.co.jp/search?q=%E3%81%82%E3%81%84%E3%81%86%E3%81%88%E3%81%8A"
        verify(view, times(1)).load(url)
    }

    @Test
    fun `when handle empty google search is executed in web view`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.handle("")
        val url = "https://www.google.co.jp/search?q="
        verify(view, times(1)).load(url)
    }

    @Test
    fun `when handle not url then progress dialog does not show`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.handle("abc")
        verify(view, times(0)).showProgressBar()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when new feed is added then success toast shows`() = runTest {
        // Mock test feed returns
        val testUrl = "http://www.google.com"
        val testFeed = Feed(1, "hoge", testUrl, "", "", 0, "")
        whenever(rssRepository.getFeedByUrl(testUrl)).thenReturn(testFeed)
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)

        presenter.callback.succeeded(testUrl)
        advanceUntilIdle()
        verify(view, times(1)).showAddFeedSuccessToast()
    }

    @Test
    fun `when new feed is added then progress dialog dismisses`() = runTest {
        // Mock test feed returns
        val testUrl = "http://www.google.com"
        val testFeed = Feed(1, "hoge", testUrl, "", "", 0, "")
        whenever(rssRepository.getFeedByUrl(testUrl)).thenReturn(testFeed)
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)

        presenter.onFinishAddFeed(testUrl, RssParseResult.FailedReason.NOT_FAILED).join()
        verify(view, times(1)).dismissProgressBar()
    }

    @Test
    fun `when new feed is added then view finishes`() = runTest {
        // Mock test feed returns
        val testUrl = "http://www.google.com"
        val testFeed = Feed(1, "hoge", testUrl, "", "", 0, "")
        whenever(rssRepository.getFeedByUrl(testUrl)).thenReturn(testFeed)
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)

        presenter.onFinishAddFeed(testUrl, RssParseResult.FailedReason.NOT_FAILED).join()
        verify(view, times(1)).finishView()
    }

    @Test
    fun `when invalid url comes then toast shows`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        val testUrl = "http://hogeagj.com"
        presenter.onFinishAddFeed(testUrl, RssParseResult.FailedReason.INVALID_URL).join()
        verify(view, times(1)).showInvalidUrlErrorToast()
    }

    @Test
    fun `when not html error occurs then toast shows`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        val testUrl = "http://hogeagj.com"
        presenter.onFinishAddFeed(testUrl, RssParseResult.FailedReason.NON_RSS_HTML).join()
        verify(view, times(1)).showGenericErrorToast()
    }

    @Test
    fun `when not found error occurs then toast shows`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        val testUrl = "http://hogeagj.com"
        presenter.onFinishAddFeed(testUrl, RssParseResult.FailedReason.NOT_FOUND).join()
        verify(view, times(1)).showGenericErrorToast()
    }

    @Test
    fun `when new feed is not saved then toast shows`() = runTest {
        // Mock null returns
        val testUrl = "http://www.google.com"
        whenever(rssRepository.getFeedByUrl(testUrl)).thenReturn(null)
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)

        presenter.onFinishAddFeed(testUrl, RssParseResult.FailedReason.NOT_FOUND).join()
        verify(view, times(1)).showGenericErrorToast()
    }

    @Test
    fun `when search Google then search url is set`() = runTest {
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.handle("hoge")
        verify(view, times(1)).setSearchViewTextFrom("https://www.google.co.jp/search?q=hoge")
    }

    @Test
    fun `when failed then the url will be tracked`() = runTest {
        val testUrl = "http://hogeagj.com"
        val presenter = FeedSearchPresenter(view, networkTaskManager, rssRepository, this, executor)
        presenter.onFinishAddFeed(testUrl, RssParseResult.FailedReason.INVALID_URL).join()
        verify(view, times(1)).trackFailedUrl(testUrl)
    }
}
