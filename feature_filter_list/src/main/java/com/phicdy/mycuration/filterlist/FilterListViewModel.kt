package com.phicdy.mycuration.filterlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phicdy.mycuration.data.repository.FilterRepository
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.entity.Filter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FilterListViewModel @Inject constructor(
    private val rssRepository: RssRepository,
    private val filterRepository: FilterRepository,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow<FilterListUiState>(FilterListUiState.Loading)
    val uiState: StateFlow<FilterListUiState> = mutableUiState.asStateFlow()

    private var loadJob: Job? = null

    /** Loads the filters again, because they are added and edited on another screen. */
    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { mutableUiState.value = fetchUiState() }
    }

    fun delete(filterId: Int) {
        viewModelScope.launch {
            filterRepository.deleteFilter(filterId)
            load()
        }
    }

    fun setEnabled(filterId: Int, isEnabled: Boolean) {
        // Move the switch immediately, without waiting for the database
        mutableUiState.update { it.withEnabled(filterId, isEnabled) }
        viewModelScope.launch { filterRepository.updateEnabled(filterId, isEnabled) }
    }

    private suspend fun fetchUiState(): FilterListUiState {
        val filters = filterRepository.getAllFilters()
        if (filters.isNotEmpty()) return FilterListUiState.Loaded(filters.map { it.toItem() })
        return FilterListUiState.Empty(hasRss = rssRepository.getNumOfRss() > 0)
    }

    private fun Filter.toItem() = FilterListItem(
        id = id,
        title = title,
        targetRssTitle = if (feeds.size > 1) null else feedTitle,
        keyword = keyword,
        url = url,
        isEnabled = isEnabled,
    )
}

sealed interface FilterListUiState {
    data object Loading : FilterListUiState
    data class Empty(val hasRss: Boolean) : FilterListUiState
    data class Loaded(val items: List<FilterListItem>) : FilterListUiState
}

private fun FilterListUiState.withEnabled(filterId: Int, isEnabled: Boolean): FilterListUiState = when (this) {
    is FilterListUiState.Loaded -> copy(
        items = items.map { if (it.id == filterId) it.copy(isEnabled = isEnabled) else it }
    )
    is FilterListUiState.Empty, FilterListUiState.Loading -> this
}

/**
 * @param targetRssTitle null if the filter is for multiple RSS
 */
data class FilterListItem(
    val id: Int,
    val title: String,
    val targetRssTitle: String?,
    val keyword: String,
    val url: String,
    val isEnabled: Boolean,
)
