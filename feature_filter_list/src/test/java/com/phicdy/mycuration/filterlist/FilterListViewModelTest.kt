package com.phicdy.mycuration.filterlist

import com.phicdy.mycuration.data.repository.FilterRepository
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.entity.Filter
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class FilterListViewModelTest {

    private val filterRepository = mock<FilterRepository>()
    private val rssRepository = mock<RssRepository>()
    private lateinit var viewModel: FilterListViewModel

    private val feed1 = Feed(id = 1, title = "feed1")
    private val feed2 = Feed(id = 2, title = "feed2")
    private val filter1 = Filter(1, "test1", "keyword", "", arrayListOf(feed1), -1, Filter.TRUE)
    private val filter2 = Filter(2, "test2", "", "http://example.com", arrayListOf(feed1, feed2), -1, Filter.FALSE)
    private val item1 = FilterListItem(1, "test1", "feed1", "keyword", "", isEnabled = true)
    private val item2 = FilterListItem(2, "test2", null, "", "http://example.com", isEnabled = false)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = FilterListViewModel(rssRepository, filterRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when there are filters then they are shown`() = runTest {
        whenever(filterRepository.getAllFilters()).thenReturn(listOf(filter1, filter2))

        viewModel.load()

        assertThat(viewModel.uiState.value).isEqualTo(FilterListUiState.Loaded(listOf(item1, item2)))
    }

    @Test
    fun `when there is no filter then empty state is shown`() = runTest {
        whenever(filterRepository.getAllFilters()).thenReturn(emptyList())
        whenever(rssRepository.getNumOfRss()).thenReturn(1L)

        viewModel.load()

        assertThat(viewModel.uiState.value).isEqualTo(FilterListUiState.Empty(hasRss = true))
    }

    @Test
    fun `when filter is deleted then the rest are shown`() = runTest {
        whenever(filterRepository.getAllFilters()).thenReturn(listOf(filter2))

        viewModel.delete(1)

        verify(filterRepository).deleteFilter(1)
        assertThat(viewModel.uiState.value).isEqualTo(FilterListUiState.Loaded(listOf(item2)))
    }

    @Test
    fun `when switch is changed then only the filter is updated`() = runTest {
        whenever(filterRepository.getAllFilters()).thenReturn(listOf(filter1, filter2))
        viewModel.load()

        viewModel.setEnabled(1, false)

        verify(filterRepository).updateEnabled(1, false)
        assertThat(viewModel.uiState.value)
            .isEqualTo(FilterListUiState.Loaded(listOf(item1.copy(isEnabled = false), item2)))
    }
}
