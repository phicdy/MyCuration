package com.phicdy.mycuration.articlelist.ui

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
import com.phicdy.mycuration.articlelist.R
import com.phicdy.mycuration.resource.MyCurationTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArticleRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<String>()

    @Test
    fun `row shows feed title and feed icon`() {
        setRow(feedTitle = FEED_TITLE)

        composeRule.onNodeWithText(FEED_TITLE, useUnmergedTree = true).assertIsDisplayed()
        feedIcon().assertIsDisplayed()
    }

    @Test
    fun `row without feed title does not show feed icon`() {
        setRow(feedTitle = null)

        feedIcon().assertDoesNotExist()
    }

    @Test
    fun `when favorite is tapped then the star changes and only the favorite callback is called`() {
        setRow(feedTitle = FEED_TITLE)
        val favorite = composeRule.onNodeWithContentDescription(context.getString(R.string.favorite))
        favorite.assertIsOff()

        favorite.performClick()

        favorite.assertIsOn()
        assertThat(events).containsExactly("favorite")
    }

    private fun feedIcon() =
        composeRule.onNodeWithContentDescription(context.getString(R.string.icon), useUnmergedTree = true)

    private fun setRow(feedTitle: String?) = composeRule.setContent {
        MyCurationTheme {
            ArticleRow(
                row = ArticleRowUi.Content(
                    id = 1,
                    title = "Article title",
                    url = "https://example.com/articles/1",
                    isRead = false,
                    isFavorite = false,
                    postedDate = 0L,
                    point = "100",
                    feedId = 1,
                    feedTitle = feedTitle,
                    feedIconPath = null,
                ),
                onClick = { events += "click" },
                onLongClick = { events += "longClick" },
                onFavoriteClick = { events += "favorite" },
            )
        }
    }

    private companion object {
        const val FEED_TITLE = "Feed title"
    }
}
