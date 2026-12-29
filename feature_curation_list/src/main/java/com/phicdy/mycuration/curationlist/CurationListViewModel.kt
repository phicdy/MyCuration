package com.phicdy.mycuration.curationlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phicdy.mycuration.data.repository.CurationRepository
import com.phicdy.mycuration.data.repository.RssRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurationListViewModel @Inject constructor(
    private val rssRepository: RssRepository,
    private val curationRepository: CurationRepository,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow<CurationListUiState>(CurationListUiState.Loading)
    val uiState: StateFlow<CurationListUiState> = mutableUiState.asStateFlow()

    private var loadJob: Job? = null

    /** Loads the curations again, because they and their unread counts are changed on other screens. */
    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { mutableUiState.value = fetchUiState() }
    }

    fun delete(curationId: Int) {
        viewModelScope.launch {
            curationRepository.delete(curationId)
            load()
        }
    }

    private suspend fun fetchUiState(): CurationListUiState {
        val items = curationRepository.getAllCurations().map { curation ->
            CurationListItem(
                id = curation.id,
                name = curation.name,
                unreadCount = curationRepository.calcNumOfAllUnreadArticlesOfCuration(curation.id),
            )
        }
        if (items.isNotEmpty()) return CurationListUiState.Loaded(items)
        return CurationListUiState.Empty(hasRss = rssRepository.getNumOfRss() > 0)
    }
}

sealed interface CurationListUiState {
    data object Loading : CurationListUiState
    data class Empty(val hasRss: Boolean) : CurationListUiState
    data class Loaded(val items: List<CurationListItem>) : CurationListUiState
}

data class CurationListItem(val id: Int, val name: String, val unreadCount: Int)
