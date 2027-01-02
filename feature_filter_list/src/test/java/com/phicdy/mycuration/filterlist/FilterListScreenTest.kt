package com.phicdy.mycuration.filterlist

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.resource.MyCurationTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FilterListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<String>()

    @Test
    fun `filters are shown with their conditions`() {
        setScreen(LOADED)

        composeRule.onNodeWithText("feed1").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.filter_keyword, "PR")).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.multiple_target_rss)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.url, "http://example.com")).assertIsDisplayed()
    }

    @Test
    fun `when switch is tapped then the filter is changed`() {
        setScreen(LOADED)

        composeRule.onNodeWithContentDescription("title1").performClick()
        composeRule.onNodeWithContentDescription("title2").performClick()

        assertThat(events).containsExactly("1:false", "2:true")
    }

    @Test
    fun `when filter is long pressed then it can be edited and deleted`() {
        setScreen(LOADED)

        composeRule.onNodeWithText("title1").performTouchInput { longClick() }
        composeRule.onNodeWithText(context.getString(R.string.edit_filter)).performClick()
        composeRule.onNodeWithText("title2").performTouchInput { longClick() }
        composeRule.onNodeWithText(context.getString(R.string.delete_filter)).performClick()

        assertThat(events).containsExactly("edit:1", "delete:2")
    }

    @Test
    fun `when there is no filter then message is shown`() {
        setScreen(FilterListUiState.Empty(hasRss = true))

        composeRule.onNodeWithText(context.getString(R.string.no_filter)).assertIsDisplayed()
    }

    @Test
    fun `when there is no rss then message is shown`() {
        setScreen(FilterListUiState.Empty(hasRss = false))

        composeRule.onNodeWithText(context.getString(R.string.no_rss_message)).assertIsDisplayed()
    }

    private fun setScreen(uiState: FilterListUiState) = composeRule.setContent {
        MyCurationTheme {
            FilterListScreen(
                uiState = uiState,
                onEnabledChange = { id, isEnabled -> events += "$id:$isEnabled" },
                onEditClick = { events += "edit:$it" },
                onDeleteClick = { events += "delete:$it" },
            )
        }
    }

    private companion object {
        val LOADED = FilterListUiState.Loaded(
            listOf(
                FilterListItem(1, "title1", "feed1", "PR", "", isEnabled = true),
                FilterListItem(2, "title2", null, "", "http://example.com", isEnabled = false),
            )
        )
    }
}
