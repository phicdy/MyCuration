package com.phicdy.feature_register_filter

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import com.phicdy.mycuration.data.repository.FilterRepository
import com.phicdy.mycuration.entity.Feed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Logic of the screen that adds a filter, or edits the one whose ID is in
 * [RegisterFilterActivity.KEY_EDIT_FILTER_ID]. The input is kept in [SavedStateHandle], so it
 * survives the process death while the target RSS is selected on another screen.
 */
@HiltViewModel
class RegisterFilterViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val filterRepository: FilterRepository,
) : ViewModel() {

    private val editFilterId: Int? = savedStateHandle[RegisterFilterActivity.KEY_EDIT_FILTER_ID]

    val title: TextFieldState = savedStateHandle.saveable("title", saver = TextFieldState.Saver) { TextFieldState() }
    val keyword: TextFieldState = savedStateHandle.saveable("keyword", saver = TextFieldState.Saver) { TextFieldState() }
    val url: TextFieldState = savedStateHandle.saveable("url", saver = TextFieldState.Saver) { TextFieldState() }

    val targetFeeds: StateFlow<ArrayList<Feed>> = savedStateHandle.getStateFlow(KEY_TARGET_FEEDS, arrayListOf())

    private val eventChannel = Channel<RegisterFilterEvent>(Channel.UNLIMITED)
    val events: Flow<RegisterFilterEvent> = eventChannel.receiveAsFlow()

    private var loadJob: Job? = null
    private var saveJob: Job? = null

    /** Shows the filter to edit. Later calls do nothing, so that they do not overwrite the input. */
    fun load() {
        if (editFilterId == null || savedStateHandle.get<Boolean>(KEY_IS_LOADED) == true) return
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch { loadFilter(editFilterId) }
    }

    private suspend fun loadFilter(filterId: Int) {
        val filter = filterRepository.getFilterById(filterId) ?: return
        title.setTextAndPlaceCursorAtEnd(filter.title)
        keyword.setTextAndPlaceCursorAtEnd(filter.keyword)
        url.setTextAndPlaceCursorAtEnd(filter.url)
        setTargetFeeds(filter.feeds)
        savedStateHandle[KEY_IS_LOADED] = true
    }

    fun setTargetFeeds(feeds: List<Feed>) {
        savedStateHandle[KEY_TARGET_FEEDS] = ArrayList(feeds)
    }

    fun save() {
        if (saveJob?.isActive == true) return
        saveJob = viewModelScope.launch {
            val error = findInputError()
            if (error != null) {
                eventChannel.send(error)
                return@launch
            }
            val isEdit = editFilterId != null
            eventChannel.send(RegisterFilterEvent.Saved(isEdit = isEdit, isSucceeded = saveFilter()))
        }
    }

    private fun findInputError(): RegisterFilterEvent.InputError? = when {
        title.text.isBlank() -> RegisterFilterEvent.InputError.EMPTY_TITLE
        keyword.text.isBlank() && url.text.isBlank() -> RegisterFilterEvent.InputError.EMPTY_CONDITION
        keyword.text.toString() == "%" || url.text.toString() == "%" -> RegisterFilterEvent.InputError.PERCENT_ONLY
        targetFeeds.value.isEmpty() -> RegisterFilterEvent.InputError.EMPTY_TARGET_RSS
        else -> null
    }

    private suspend fun saveFilter(): Boolean {
        val title = title.text.toString()
        val keyword = keyword.text.toString()
        val url = url.text.toString()
        val feeds = targetFeeds.value
        return if (editFilterId != null) {
            filterRepository.updateFilter(editFilterId, title, keyword, url, feeds)
        } else {
            filterRepository.saveNewFilter(title, feeds, keyword, url)
        }
    }

    private companion object {
        const val KEY_TARGET_FEEDS = "targetFeeds"
        const val KEY_IS_LOADED = "isLoaded"
    }
}

sealed interface RegisterFilterEvent {
    enum class InputError : RegisterFilterEvent { EMPTY_TITLE, EMPTY_CONDITION, PERCENT_ONLY, EMPTY_TARGET_RSS }

    /** The filter was saved or failed to be saved, and the screen should be closed. */
    data class Saved(val isEdit: Boolean, val isSucceeded: Boolean) : RegisterFilterEvent
}
