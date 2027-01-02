package com.phicdy.mycuration.curationlist

import com.phicdy.mycuration.data.repository.CurationRepository
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.entity.Curation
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
class CurationListViewModelTest {

    private val curationRepository = mock<CurationRepository>()
    private val rssRepository = mock<RssRepository>()
    private lateinit var viewModel: CurationListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = CurationListViewModel(rssRepository, curationRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when there are curations then they are shown with unread count`() = runTest {
        whenever(curationRepository.getAllCurations()).thenReturn(listOf(Curation(1, "test")))
        whenever(curationRepository.calcNumOfAllUnreadArticlesOfCuration(1)).thenReturn(10)

        viewModel.load()

        assertThat(viewModel.uiState.value)
            .isEqualTo(CurationListUiState.Loaded(listOf(CurationListItem(1, "test", unreadCount = 10))))
    }

    @Test
    fun `when there is no curation then empty state is shown`() = runTest {
        whenever(curationRepository.getAllCurations()).thenReturn(emptyList())
        whenever(rssRepository.getNumOfRss()).thenReturn(1L)

        viewModel.load()

        assertThat(viewModel.uiState.value).isEqualTo(CurationListUiState.Empty(hasRss = true))
    }

    @Test
    fun `when there is no rss then empty state tells it`() = runTest {
        whenever(curationRepository.getAllCurations()).thenReturn(emptyList())
        whenever(rssRepository.getNumOfRss()).thenReturn(0L)

        viewModel.load()

        assertThat(viewModel.uiState.value).isEqualTo(CurationListUiState.Empty(hasRss = false))
    }

    @Test
    fun `when curation is deleted then the rest are shown`() = runTest {
        whenever(curationRepository.getAllCurations()).thenReturn(listOf(Curation(2, "rest")))
        whenever(curationRepository.calcNumOfAllUnreadArticlesOfCuration(2)).thenReturn(5)

        viewModel.delete(1)

        verify(curationRepository).delete(1)
        assertThat(viewModel.uiState.value)
            .isEqualTo(CurationListUiState.Loaded(listOf(CurationListItem(2, "rest", unreadCount = 5))))
    }
}
