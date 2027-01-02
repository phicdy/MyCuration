package com.phicdy.mycuration.setting

import androidx.lifecycle.ViewModel
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.AdditionalSettingApi
import com.phicdy.mycuration.domain.alarm.AlarmManagerTaskManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

data class SettingUiState(
    val updateIntervalHour: Int,
    val launchTab: Int,
    val isAutoUpdateInMainUi: Boolean,
    val theme: Int,
    val isNewArticleTop: Boolean,
    val isInternalBrowser: Boolean,
    val isExternalBrowserAdjacent: Boolean,
    val isAllReadBack: Boolean,
    val swipeDirection: Int,
)

/** Every function that changes a setting saves it and then shows the saved settings. */
@HiltViewModel
class SettingViewModel @Inject constructor(
    private val helper: PreferenceHelper,
    private val additionalSettingApi: AdditionalSettingApi,
    private val alarmManager: AlarmManagerTaskManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingUiState?>(null)

    /** Null until [load] is called. */
    val uiState: StateFlow<SettingUiState?> = _uiState.asStateFlow()

    fun load() {
        _uiState.value = SettingUiState(
            updateIntervalHour = helper.autoUpdateIntervalSecond / SECONDS_PER_HOUR,
            launchTab = helper.launchTab,
            isAutoUpdateInMainUi = helper.autoUpdateInMainUi,
            theme = helper.theme,
            isNewArticleTop = helper.sortNewArticleTop,
            isInternalBrowser = helper.isOpenInternal,
            isExternalBrowserAdjacent = helper.isOpenExternalBrowserAdjacent,
            isAllReadBack = helper.allReadBack,
            swipeDirection = helper.swipeDirection,
        )
    }

    fun setUpdateInterval(hour: Int) {
        val intervalSecond = hour * SECONDS_PER_HOUR
        save { autoUpdateIntervalSecond = intervalSecond }
        alarmManager.setNewAlarm(intervalSecond)
    }

    fun setLaunchTab(tab: Int) = save { launchTab = tab }

    fun setAutoUpdateInMainUi(isEnabled: Boolean) = save { autoUpdateInMainUi = isEnabled }

    fun setTheme(theme: Int) = save { this.theme = theme }

    fun setNewArticleTop(isNewArticleTop: Boolean) = save { sortNewArticleTop = isNewArticleTop }

    fun setInternalBrowser(isInternal: Boolean) = save { isOpenInternal = isInternal }

    fun setExternalBrowserAdjacent(isAdjacent: Boolean) = save { isOpenExternalBrowserAdjacent = isAdjacent }

    fun setAllReadBack(isAllReadBack: Boolean) = save { allReadBack = isAllReadBack }

    fun setSwipeDirection(direction: Int) = save { swipeDirection = direction }

    suspend fun importDatabase(currentDb: File, source: InputStream): Boolean =
        additionalSettingApi.importDb(currentDb, source)

    suspend fun exportDatabase(currentDb: File, destination: OutputStream): Boolean =
        additionalSettingApi.exportDb(currentDb, destination)

    suspend fun addDebugRss() = additionalSettingApi.addDebugRss()

    suspend fun deleteAllArticles() = additionalSettingApi.deleteAllArticles()

    private inline fun save(change: PreferenceHelper.() -> Unit) {
        helper.change()
        load()
    }

    private companion object {
        const val SECONDS_PER_HOUR = 60 * 60
    }
}
