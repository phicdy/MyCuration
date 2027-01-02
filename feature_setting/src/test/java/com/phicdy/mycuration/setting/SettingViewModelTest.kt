package com.phicdy.mycuration.setting

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.AdditionalSettingApi
import com.phicdy.mycuration.domain.alarm.AlarmManagerTaskManager
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(AndroidJUnit4::class)
class SettingViewModelTest {

    private val additionalSettingApi = mock<AdditionalSettingApi>()
    private val alarmManager = mock<AlarmManagerTaskManager>()
    private val viewModel = SettingViewModel(PreferenceHelper, additionalSettingApi, alarmManager)

    @Before
    fun setUp() {
        PreferenceHelper.setUp(ApplicationProvider.getApplicationContext<Context>())
    }

    @Test
    fun `when nothing is saved then default settings are shown`() {
        assertThat(viewModel.uiState.value).isNull()

        viewModel.load()

        assertThat(viewModel.uiState.value).isEqualTo(DEFAULT)
    }

    @Test
    fun `when settings are changed then they are shown and saved`() {
        viewModel.setLaunchTab(PreferenceHelper.LAUNCH_RSS)
        viewModel.setAutoUpdateInMainUi(true)
        viewModel.setTheme(PreferenceHelper.THEME_DARK)
        viewModel.setNewArticleTop(false)
        viewModel.setInternalBrowser(true)
        viewModel.setExternalBrowserAdjacent(true)
        viewModel.setAllReadBack(false)
        viewModel.setSwipeDirection(PreferenceHelper.SWIPE_LEFT_TO_RIGHT)

        val expected = SettingUiState(
            updateIntervalHour = 3,
            launchTab = PreferenceHelper.LAUNCH_RSS,
            isAutoUpdateInMainUi = true,
            theme = PreferenceHelper.THEME_DARK,
            isNewArticleTop = false,
            isInternalBrowser = true,
            isExternalBrowserAdjacent = true,
            isAllReadBack = false,
            swipeDirection = PreferenceHelper.SWIPE_LEFT_TO_RIGHT,
        )
        assertThat(viewModel.uiState.value).isEqualTo(expected)
        val reopened = SettingViewModel(PreferenceHelper, additionalSettingApi, alarmManager).apply { load() }
        assertThat(reopened.uiState.value).isEqualTo(expected)
    }

    @Test
    fun `when update interval is changed then it is saved and the alarm is set`() {
        viewModel.setUpdateInterval(5)

        assertThat(viewModel.uiState.value?.updateIntervalHour).isEqualTo(5)
        assertThat(PreferenceHelper.autoUpdateIntervalSecond).isEqualTo(5 * 60 * 60)
        verify(alarmManager).setNewAlarm(5 * 60 * 60)
    }

    @Test
    fun `import and export return the result of the api`() = runTest {
        val currentDb = File("rss_manage")
        val source = ByteArrayInputStream(ByteArray(0))
        val destination = ByteArrayOutputStream()
        whenever(additionalSettingApi.importDb(currentDb, source)).thenReturn(true)
        whenever(additionalSettingApi.exportDb(currentDb, destination)).thenReturn(true)

        assertThat(viewModel.importDatabase(currentDb, source)).isTrue()
        assertThat(viewModel.exportDatabase(currentDb, destination)).isTrue()
    }

    private companion object {
        val DEFAULT = SettingUiState(
            updateIntervalHour = 3,
            launchTab = PreferenceHelper.LAUNCH_CURATION,
            isAutoUpdateInMainUi = false,
            theme = PreferenceHelper.THEME_LIGHT,
            isNewArticleTop = true,
            isInternalBrowser = false,
            isExternalBrowserAdjacent = false,
            isAllReadBack = true,
            swipeDirection = PreferenceHelper.SWIPE_RIGHT_TO_LEFT,
        )
    }
}
