package com.phicdy.feature_register_filter

import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.resource.MyCurationTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterFilterScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val feed1 = Feed(id = 1, title = "feed1")
    private val feed2 = Feed(id = 2, title = "feed2")
    private val titleState = TextFieldState()
    private val events = mutableListOf<String>()

    @Test
    fun `when filter is input then callbacks are called`() {
        setRegisterFilterScreen(targetFeeds = emptyList())

        composeRule.onNodeWithText(context.getString(R.string.filter_name)).performTextInput("PR")
        composeRule.onNodeWithText(context.getString(R.string.target_rss)).performScrollTo().performClick()
        composeRule.onNodeWithContentDescription(context.getString(R.string.add_filter)).performClick()
        composeRule.onNodeWithContentDescription(context.getString(R.string.navigate_up)).performClick()

        assertThat(titleState.text.toString()).isEqualTo("PR")
        assertThat(events).containsExactly("target", "save", "up")
    }

    @Test
    fun `when one rss is selected then its title is shown`() {
        setRegisterFilterScreen(targetFeeds = listOf(feed1))

        composeRule.onNodeWithText("feed1").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `when some rss are selected then multiple target is shown`() {
        setRegisterFilterScreen(targetFeeds = listOf(feed1, feed2))

        composeRule.onNodeWithText(context.getString(R.string.multiple_target_rss)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `when target rss are operated then callbacks are called`() {
        setSelectFilterTargetRssScreen(selected = listOf(feed1))

        composeRule.onNodeWithText("feed1").assertIsOn()
        composeRule.onNodeWithText("feed2").assertIsOff().performClick()
        composeRule.onNodeWithContentDescription(context.getString(R.string.other_options)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.select_all)).performClick()
        composeRule.onNodeWithContentDescription(context.getString(R.string.done)).performClick()

        assertThat(events).containsExactly("feed2", "toggleAll", "done")
    }

    @Test
    fun `when every rss is selected then menu is to deselect all`() {
        setSelectFilterTargetRssScreen(selected = listOf(feed1, feed2))

        composeRule.onNodeWithContentDescription(context.getString(R.string.other_options)).performClick()

        composeRule.onNodeWithText(context.getString(R.string.deselect_all)).assertIsDisplayed()
    }

    private fun setRegisterFilterScreen(targetFeeds: List<Feed>) = composeRule.setContent {
        MyCurationTheme {
            RegisterFilterScreen(
                title = titleState,
                keyword = TextFieldState(),
                url = TextFieldState(),
                targetFeeds = targetFeeds,
                onNavigateUp = { events += "up" },
                onSaveClick = { events += "save" },
                onTargetRssClick = { events += "target" },
            )
        }
    }

    private fun setSelectFilterTargetRssScreen(selected: List<Feed>) = composeRule.setContent {
        MyCurationTheme {
            SelectFilterTargetRssScreen(
                feeds = listOf(feed1, feed2),
                selection = FeedSelection(selected),
                onNavigateUp = { events += "up" },
                onFeedClick = { events += it.title },
                onToggleAllClick = { events += "toggleAll" },
                onDoneClick = { events += "done" },
            )
        }
    }
}
