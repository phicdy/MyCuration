package com.phicdy.feature_register_filter

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import com.phicdy.mycuration.data.repository.FilterRepository
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.entity.Filter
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
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class RegisterFilterViewModelTest {

    private val filterRepository = mock<FilterRepository>()
    private val feeds = arrayListOf(Feed(id = 1, title = "feed1"), Feed(id = 2, title = "feed2"))
    private val filter = Filter(FILTER_ID, "title", "keyword", "http://example.com", feeds)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when filter is edited then its values are shown`() = runTest {
        val viewModel = createEditViewModel()

        assertThat(viewModel.title.text.toString()).isEqualTo("title")
        assertThat(viewModel.keyword.text.toString()).isEqualTo("keyword")
        assertThat(viewModel.url.text.toString()).isEqualTo("http://example.com")
        assertThat(viewModel.targetFeeds.value).isEqualTo(feeds)
    }

    @Test
    fun `when edited input is restored then it is not overwritten`() = runTest {
        whenever(filterRepository.getFilterById(FILTER_ID)).thenReturn(filter)
        val savedStateHandle = SavedStateHandle(mapOf(RegisterFilterActivity.KEY_EDIT_FILTER_ID to FILTER_ID))
        createViewModel(savedStateHandle).apply { load() }.setTargetFeeds(emptyList())

        val restored = createViewModel(savedStateHandle).apply { load() }

        assertThat(restored.targetFeeds.value).isEmpty()
    }

    @Test
    fun `when title is empty then error is sent`() = runTest {
        assertError(RegisterFilterEvent.InputError.EMPTY_TITLE, title = " ", keyword = "a")
    }

    @Test
    fun `when both keyword and url are empty then error is sent`() = runTest {
        assertError(RegisterFilterEvent.InputError.EMPTY_CONDITION, title = "a")
    }

    @Test
    fun `when keyword or url is only percent then error is sent`() = runTest {
        assertError(RegisterFilterEvent.InputError.PERCENT_ONLY, title = "a", keyword = "%")
        assertError(RegisterFilterEvent.InputError.PERCENT_ONLY, title = "a", url = "%")
    }

    @Test
    fun `when no rss is selected then error is sent`() = runTest {
        assertError(RegisterFilterEvent.InputError.EMPTY_TARGET_RSS, title = "a", keyword = "b", feeds = emptyList())
    }

    @Test
    fun `when new filter is valid then it is saved`() = runTest {
        whenever(filterRepository.saveNewFilter("title", feeds, "keyword", "")).thenReturn(true)
        val viewModel = createViewModel()
        viewModel.input(title = "title", keyword = "keyword", feeds = feeds)

        viewModel.save()

        assertThat(viewModel.events.first()).isEqualTo(RegisterFilterEvent.Saved(isEdit = false, isSucceeded = true))
    }

    @Test
    fun `when edited filter cannot be saved then failure is sent`() = runTest {
        val viewModel = createEditViewModel()
        whenever(filterRepository.updateFilter(FILTER_ID, "new title", "keyword", "http://example.com", feeds))
            .thenReturn(false)
        viewModel.title.setTextAndPlaceCursorAtEnd("new title")

        viewModel.save()

        assertThat(viewModel.events.first()).isEqualTo(RegisterFilterEvent.Saved(isEdit = true, isSucceeded = false))
        verify(filterRepository).updateFilter(FILTER_ID, "new title", "keyword", "http://example.com", feeds)
    }

    private suspend fun assertError(
        expected: RegisterFilterEvent.InputError,
        title: String,
        keyword: String = "",
        url: String = "",
        feeds: List<Feed> = this.feeds,
    ) {
        val viewModel = createViewModel()
        viewModel.input(title, keyword, url, feeds)

        viewModel.save()

        assertThat(viewModel.events.first()).isEqualTo(expected)
        verify(filterRepository, never()).saveNewFilter(any(), any(), any(), any())
    }

    private fun RegisterFilterViewModel.input(
        title: String,
        keyword: String,
        url: String = "",
        feeds: List<Feed>,
    ) {
        this.title.setTextAndPlaceCursorAtEnd(title)
        this.keyword.setTextAndPlaceCursorAtEnd(keyword)
        this.url.setTextAndPlaceCursorAtEnd(url)
        setTargetFeeds(feeds)
    }

    private suspend fun createEditViewModel(): RegisterFilterViewModel {
        whenever(filterRepository.getFilterById(FILTER_ID)).thenReturn(filter)
        return createViewModel(SavedStateHandle(mapOf(RegisterFilterActivity.KEY_EDIT_FILTER_ID to FILTER_ID)))
            .apply { load() }
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        RegisterFilterViewModel(savedStateHandle, filterRepository)

    private companion object {
        const val FILTER_ID = 1
    }
}
