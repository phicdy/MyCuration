package com.phicdy.mycuration.setting

import android.content.Context
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.AdditionalSettingApi
import com.phicdy.mycuration.domain.setting.SettingInitialData
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File


class SettingPresenterTest {

    private lateinit var mockView: SettingView
    private lateinit var helper: PreferenceHelper
    private lateinit var mockContext: Context
    private val additionalSettingApi = mock<AdditionalSettingApi>()

    @Before
    fun setup() {
        mockView = mock()

        mockContext = mock()
        whenever(mockContext.getSharedPreferences("FilterPref", Context.MODE_PRIVATE))
                .thenReturn(mock())
        PreferenceHelper.setUp(mockContext)
        helper = PreferenceHelper
    }

    @Test
    fun initViewIsCalledWhenActivityCreated() {
        val presenter = SettingPresenter(mockView, helper, additionalSettingApi, SettingInitialData(arrayOf(), arrayOf(), arrayOf(),
                arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf()))
        presenter.activityCreate()
        verify(mockView, times(1)).initView()
    }

    @Test
    fun externalBrowserAdjacentIsOffByDefaultWhenActivityCreated() {
        val presenter = SettingPresenter(mockView, helper, additionalSettingApi, SettingInitialData(arrayOf(), arrayOf(), arrayOf(),
                arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf()))
        presenter.activityCreate()
        verify(mockView, times(1)).setExternalBrowserAdjacent(false)
    }

    @Test
    fun initListenerIsCalledWhenActivityCreated() {
        val presenter = SettingPresenter(mockView, helper, additionalSettingApi, SettingInitialData(arrayOf(), arrayOf(), arrayOf(),
                arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf()))
        presenter.activityCreate()
        verify(mockView, times(1)).initListener()
    }

    @Test
    fun importDatabaseReturnsResultOfApi(): Unit = runBlocking {
        val presenter = SettingPresenter(mockView, helper, additionalSettingApi, SettingInitialData(arrayOf(), arrayOf(), arrayOf(),
                arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf()))
        val currentDb = File("rss_manage")
        val source = ByteArrayInputStream(ByteArray(0))
        whenever(additionalSettingApi.importDb(currentDb, source)).thenReturn(true)

        assertThat(presenter.importDatabase(currentDb, source)).isTrue()
    }

    @Test
    fun exportDatabaseReturnsResultOfApi(): Unit = runBlocking {
        val presenter = SettingPresenter(mockView, helper, additionalSettingApi, SettingInitialData(arrayOf(), arrayOf(), arrayOf(),
                arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf(), arrayOf()))
        val currentDb = File("rss_manage")
        val destination = ByteArrayOutputStream()
        whenever(additionalSettingApi.exportDb(currentDb, destination)).thenReturn(true)

        assertThat(presenter.exportDatabase(currentDb, destination)).isTrue()
    }
}
