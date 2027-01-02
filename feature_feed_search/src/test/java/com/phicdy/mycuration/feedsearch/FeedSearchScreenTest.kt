package com.phicdy.mycuration.feedsearch

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.resource.MyCurationTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedSearchScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val query = TextFieldState()
    private val events = mutableListOf<String>()
    private var uiState by mutableStateOf(FeedSearchUiState())

    @Test
    fun `title, page and actions are shown`() {
        setScreen(FeedSearchUiState())

        composeRule.onNodeWithText(context.getString(R.string.add_rss)).assertIsDisplayed()
        composeRule.onNodeWithText(PAGE).assertIsDisplayed()
        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertDoesNotExist()
        clickIcon(R.string.search_rss)
        clickIcon(R.string.add_rss)
        clickIcon(R.string.navigate_up)

        assertThat(events).containsExactly("search", "add", "up")
    }

    @Test
    fun `when query is submitted then the keyboard is closed`() {
        setScreen(FeedSearchUiState(isSearching = true))
        val field = composeRule.onNode(hasSetTextAction()).assertIsFocused()

        field.performTextInput("Kotlin")
        field.performImeAction()

        assertThat(query.text.toString()).isEqualTo("Kotlin")
        assertThat(events).containsExactly("submit")
        field.assertIsNotFocused()
        clickIcon(R.string.clear_query)
        assertThat(events).containsExactly("submit", "clear")
        field.assertIsFocused()
    }

    @Test
    fun `progress is shown while rss is added`() {
        setScreen(FeedSearchUiState(isAdding = true))

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    @Test
    fun `tutorial covers the screen and is dismissed with its button`() {
        setScreen(FeedSearchUiState(tutorial = FeedSearchTutorial.SEARCH))

        composeRule.onNodeWithText(context.getString(R.string.tutorial_search_rss_description)).assertIsDisplayed()
        clickIcon(R.string.search_rss)
        composeRule.onNodeWithText(context.getString(R.string.tutorial_next)).performClick()
        uiState = FeedSearchUiState(tutorial = FeedSearchTutorial.ADD)
        composeRule.onNodeWithText(context.getString(R.string.tutorial_add_rss_description)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.tutorial_close)).performClick()

        assertThat(events).containsExactly("dismiss", "dismiss")
    }

    private fun clickIcon(@StringRes description: Int) {
        composeRule.onNodeWithContentDescription(context.getString(description)).performClick()
    }

    private fun setScreen(state: FeedSearchUiState) {
        uiState = state
        composeRule.setContent {
            MyCurationTheme {
                FeedSearchScreen(
                    uiState = uiState,
                    query = query,
                    onNavigateUp = { events += "up" },
                    onSearchClick = { events += "search" },
                    onClearClick = { events += "clear" },
                    onSubmit = { events += "submit" },
                    onAddClick = { events += "add" },
                    onTutorialDismiss = { events += "dismiss" },
                    webPage = { Text(PAGE, it) },
                )
            }
        }
    }

    private companion object {
        const val PAGE = "page"
    }
}
