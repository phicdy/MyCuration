package com.phicdy.feature_register_filter

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.resource.MyCurationTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SelectFilterTargetRssScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val feed1 = Feed(id = 1, title = "feed1")
    private val feed2 = Feed(id = 2, title = "feed2")
    private val events = mutableListOf<String>()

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
