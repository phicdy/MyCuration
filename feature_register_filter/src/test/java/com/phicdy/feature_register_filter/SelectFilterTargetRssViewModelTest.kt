package com.phicdy.feature_register_filter

import androidx.lifecycle.SavedStateHandle
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.entity.Feed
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
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class SelectFilterTargetRssViewModelTest {

    private val rssRepository = mock<RssRepository>()
    private val feed1 = Feed(id = 1, title = "feed1")
    private val feed2 = Feed(id = 2, title = "feed2")

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when loaded then feeds are shown and the given ones are selected`() = runTest {
        val viewModel = createLoadedViewModel(listOf(feed1, feed2))

        assertThat(viewModel.feeds.value).containsExactly(feed1, feed2)
        assertThat(viewModel.selection.value.toList()).containsExactly(feed1)
    }

    @Test
    fun `when feeds are toggled then selection is changed`() = runTest {
        val viewModel = createLoadedViewModel(listOf(feed1, feed2))

        viewModel.toggle(feed1)
        viewModel.toggle(feed2)

        assertThat(viewModel.selection.value.toList()).containsExactly(feed2)
    }

    @Test
    fun `when all feeds are toggled then every feed is selected`() = runTest {
        val viewModel = createLoadedViewModel(listOf(feed1, feed2))

        viewModel.toggleAll()

        assertThat(viewModel.selection.value.toList()).containsExactly(feed1, feed2)
    }

    @Test
    fun `when feeds are not loaded then toggling all keeps the selection`() = runTest {
        val viewModel = createLoadedViewModel(emptyList())

        viewModel.toggleAll()

        assertThat(viewModel.selection.value.toList()).containsExactly(feed1)
    }

    private suspend fun createLoadedViewModel(feeds: List<Feed>): SelectFilterTargetRssViewModel {
        whenever(rssRepository.getAllFeeds()).thenReturn(feeds)
        return SelectFilterTargetRssViewModel(
            SavedStateHandle(mapOf(SelectFilterTargetRssActivity.TARGET_RSS to arrayListOf(feed1))),
            rssRepository,
        ).apply { load() }
    }
}
