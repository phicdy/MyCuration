package com.phicdy.mycuration.setting

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.resource.MyCurationTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.verifyNoMoreInteractions

@RunWith(AndroidJUnit4::class)
class SettingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val actions = mock<SettingActions>()

    @Test
    fun `current settings are shown`() {
        setScreen()

        listOf("3時間", "RSS", "ライト", "RSS一覧に戻る", "左から右で記事を既読", VERSION, COMMIT).forEach {
            composeRule.onNodeWithText(it, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        }
        item(R.string.auto_update_in_main_ui).assertIsOff()
        item(R.string.article_sort).assertIsOn()
    }

    @Test
    fun `when another entry is selected then it is changed and the dialog is closed`() {
        setScreen()

        item(R.string.interval).performClick()
        dialogEntry("3時間").assertIsSelected()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("24時間"))
        dialogEntry("24時間").performClick()

        verify(actions).onUpdateIntervalChange(24)
        dialogEntry("24時間").assertDoesNotExist()
    }

    @Test
    fun `when the current entry is selected then nothing is changed`() {
        setScreen()

        item(R.string.theme).performClick()
        dialogEntry("ライト").performClick()

        verifyNoInteractions(actions)
        dialogEntry("ライト").assertDoesNotExist()
    }

    @Test
    fun `when dialog is cancelled then nothing is changed`() {
        setScreen()

        item(R.string.launch_tab).performClick()
        composeRule.onNodeWithText(context.getString(android.R.string.cancel)).performClick()

        verifyNoInteractions(actions)
        dialogEntry("RSS").assertDoesNotExist()
    }

    @Test
    fun `entries of lists are passed with their values`() {
        setScreen()

        select(R.string.launch_tab, "キュレーション")
        select(R.string.theme, "ダーク")
        select(R.string.all_read_behavior, "RSS一覧に戻らない")
        select(R.string.swipe_direction, "右から左で記事を既読")

        verify(actions).onLaunchTabChange(0)
        verify(actions).onThemeChange(1)
        verify(actions).onAllReadBehaviorChange(false)
        verify(actions).onSwipeDirectionChange(0)
    }

    @Test
    fun `when switches are tapped then settings are changed`() {
        setScreen()

        item(R.string.auto_update_in_main_ui).performClick()
        item(R.string.article_sort).performClick()
        item(R.string.open_internal).performClick()
        item(R.string.open_external_browser_adjacent).assertIsEnabled().performClick()

        verify(actions).onAutoUpdateInMainUiChange(true)
        verify(actions).onArticleSortChange(false)
        verify(actions).onInternalBrowserChange(true)
        verify(actions).onExternalBrowserAdjacentChange(true)
    }

    @Test
    fun `when internal browser is used then the external browser setting is disabled`() {
        setScreen(UI_STATE.copy(isInternalBrowser = true))

        item(R.string.open_external_browser_adjacent).assertIsNotEnabled()
    }

    @Test
    fun `when other items are tapped then callbacks are called`() {
        setScreen()

        listOf(
            R.string.review_on_google_play,
            R.string.license_info,
            R.string.import_db,
            R.string.export_db,
            R.string.add_test_rss,
            R.string.delete_all_articles,
        ).forEach { item(it).performClick() }
        composeRule.onNodeWithContentDescription(context.getString(R.string.navigate_up)).performClick()

        verify(actions).onReviewClick()
        verify(actions).onLicenseClick()
        verify(actions).onImportDatabaseClick()
        verify(actions).onExportDatabaseClick()
        verify(actions).onAddTestRssClick()
        verify(actions).onDeleteAllArticlesClick()
        verify(actions).onNavigateUp()
        verifyNoMoreInteractions(actions)
    }

    @Test
    fun `debug items are hidden without git commit`() {
        setScreen(gitLastCommit = null)

        listOf(R.string.git_last_commit, R.string.debug, R.string.import_db, R.string.delete_all_articles).forEach {
            composeRule.onNodeWithText(context.getString(it)).assertDoesNotExist()
        }
        assertThat(item(R.string.app_version).fetchSemanticsNode()).isNotNull()
    }

    private fun item(@StringRes title: Int) =
        composeRule.onNodeWithText(context.getString(title)).performScrollTo()

    private fun dialogEntry(label: String) = composeRule.onNode(hasText(label) and isSelectable())

    private fun select(@StringRes title: Int, label: String) {
        item(title).performClick()
        dialogEntry(label).performClick()
    }

    private fun setScreen(uiState: SettingUiState = UI_STATE, gitLastCommit: String? = COMMIT) =
        composeRule.setContent {
            MyCurationTheme {
                SettingScreen(uiState, VERSION, gitLastCommit, actions)
            }
        }

    private companion object {
        const val VERSION = "1.2.3"
        const val COMMIT = "abcdef0 Commit"
        val UI_STATE = SettingUiState(
            updateIntervalHour = 3,
            launchTab = 1,
            isAutoUpdateInMainUi = false,
            theme = 0,
            isNewArticleTop = true,
            isInternalBrowser = false,
            isExternalBrowserAdjacent = false,
            isAllReadBack = true,
            swipeDirection = 1,
        )
    }
}
