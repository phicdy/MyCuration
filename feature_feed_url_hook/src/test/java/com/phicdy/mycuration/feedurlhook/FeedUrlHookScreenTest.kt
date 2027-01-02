package com.phicdy.mycuration.feedurlhook

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.resource.MyCurationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedUrlHookScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `message is shown while rss is being added`() {
        // The progress indicator never stops animating
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MyCurationTheme { FeedUrlHookScreen() }
        }

        val context: Context = ApplicationProvider.getApplicationContext()
        composeRule.onNodeWithText(context.getString(R.string.adding_rss)).assertIsDisplayed()
    }
}
