package com.phicdy.mycuration.uitest

import android.webkit.WebView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.phicdy.mycuration.BuildConfig
import com.phicdy.mycuration.top.TopActivity
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 18)
class SettingTest : UiTest() {

    @get:Rule
    var activityTestRule = createAndroidComposeRule<TopActivity>()


    @Before
    fun setup() {
        super.setup(activityTestRule.activity)

        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        device.wait(Until.findObject(By.res(BuildConfig.APPLICATION_ID, "add")), 5000)

    }

    @After
    public override fun tearDown() {
        super.tearDown()
    }

    @Ignore("TODO: Initialize Chrome")
    @Test
    fun openWithInternalBrowser() {
        addYahoo()
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        TopActivityControl.goToSetting()

        setInternalBrowser(true)
        device.pressBack()

        clickYahoo()

        clickFirstArticle(device)

        // Assert share button in internal browser exist
        val shareButton = device.wait(Until.findObject(By.res("com.android.chrome", "action_buttons")), 5000)
        assertNotNull(shareButton)
    }

    @Ignore("Skip until it is faxed on CI")
    @Test
    fun openWithExternalBrowser() {
        addYahoo()
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        TopActivityControl.goToSetting()

        setInternalBrowser(false)
        device.pressBack()

        clickYahoo()
        clickFirstArticle(device)

        // Assert share button in internal browser does not exist
        val shareButton = device.wait(Until.findObject(By.res("com.android.chrome", "action_buttons")), 5000)
        assertNull(shareButton)
    }

    @Ignore("Skip until it is faxed on CI")
    @Test
    fun goBackToTopWhenFinishAllOfTheArticles() {
        addYahoo()
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        TopActivityControl.goToSetting()

        setAllReadBehavior("RSS一覧に戻る")
        device.pressBack()

        clickYahoo()

        // Click fab
        // The article list toolbar and FAB are Compose, so they are found by content description
        val fab = device.wait(Until.findObject(By.desc("記事リストをスクロール")), 5000)
        fab.click()
        try {
            val fab2 = device.wait(Until.findObject(By.desc("記事リストをスクロール")), 5000)
            fab2.click()
        } catch (ignored: Exception) {
        }


        // Assert top activity is foreground
        val fabTop = device.wait(Until.findObjects(
            By.res(BuildConfig.APPLICATION_ID, "fab_top")), 5000)
        assertNotNull(fabTop)
    }

    @Ignore("Skip until it is faxed on CI")
    @Test
    fun notGoBackToTopWhenFinishAllOfTheArticles() {
        addYahoo()
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        TopActivityControl.goToSetting()

        setAllReadBehavior("RSS一覧に戻らない")
        device.pressBack()
        clickYahoo()

        // Click fab
        val fab = device.wait(Until.findObject(By.desc("記事リストをスクロール")), 5000)
        fab.click()
        Thread.sleep(2000)

        fab.click()

        // Assert article list is still foreground
        val allReadButton = device.findObject(By.desc("全て既読にする"))
        assertNotNull(allReadButton)
    }

    @Ignore("Skip until it is faxed on CI")
    @Test
    fun goLicenseActivity() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        TopActivityControl.goToSetting()

        activityTestRule.onNodeWithText("ライセンス情報").performScrollTo().performClick()

        val webview = device.wait(Until.findObject(By.clazz(WebView::class.java)), 5000)
        assertNotNull(webview)
    }

    private fun setInternalBrowser(isEnabled: Boolean) {
        val browserSwitch = activityTestRule.onNodeWithText("内蔵ブラウザで開く").performScrollTo()
        val state = browserSwitch.fetchSemanticsNode().config[SemanticsProperties.ToggleableState]
        if (state != ToggleableState(isEnabled)) browserSwitch.performClick()
    }

    private fun setAllReadBehavior(label: String) {
        activityTestRule.onNodeWithText("全ての記事を既読にした時の動作").performScrollTo().performClick()
        activityTestRule.onNode(hasText(label) and isSelectable()).performClick()
    }

    private fun addYahoo() {
        TopActivityControl.goToRssTab()
        TopActivityControl.clickAddRssButton()

        // Show edit text for URL if needed
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val searchButton = device.wait(Until.findObject(
            By.res(BuildConfig.APPLICATION_ID, "search_button")), 5000)
        searchButton?.click()

        // Open yahoo RSS URL
        val urlEditText = device.wait(Until.findObject(
            By.res(BuildConfig.APPLICATION_ID, "search_src_text")), 5000)
        assertNotNull("URL edit text was not found", urlEditText)
        urlEditText.text = "https://news.yahoo.co.jp/rss/topics/top-picks.xml"
        device.pressEnter()
    }

    private fun clickYahoo() {
        activityTestRule.onNodeWithText("Yahoo!ニュース・トピックス - 主要", useUnmergedTree = true).performClick()
    }

    private fun clickFirstArticle(device: UiDevice) {
        // Rows are Compose, so find the first row by its URL text instead of a view ID
        val firstArticle = device.wait(Until.findObject(By.textStartsWith("http")), 5000)
        firstArticle.click()
    }
}
