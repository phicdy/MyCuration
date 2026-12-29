package com.phicdy.mycuration.curationlist

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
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
class CurationListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<String>()

    @Test
    fun `when curation is tapped then it is opened`() {
        setScreen(LOADED)

        composeRule.onNodeWithText("120").assertIsDisplayed()
        composeRule.onNodeWithText("Android").performClick()

        assertThat(events).containsExactly("open:2")
    }

    @Test
    fun `when curation is long pressed then it can be edited and deleted`() {
        setScreen(LOADED)

        composeRule.onNodeWithText("Kotlin").performTouchInput { longClick() }
        composeRule.onNodeWithText(context.getString(R.string.edit_curation)).performClick()
        composeRule.onNodeWithText("Kotlin").performTouchInput { longClick() }
        composeRule.onNodeWithText(context.getString(R.string.delete_curation)).performClick()

        assertThat(events).containsExactly("edit:1", "delete:1")
    }

    @Test
    fun `when there is no curation then message is shown`() {
        setScreen(CurationListUiState.Empty(hasRss = true))

        composeRule.onNodeWithText(context.getString(R.string.no_curation_message)).assertIsDisplayed()
    }

    @Test
    fun `when there is no rss then message is shown`() {
        setScreen(CurationListUiState.Empty(hasRss = false))

        composeRule.onNodeWithText(context.getString(R.string.no_rss_message)).assertIsDisplayed()
    }

    private fun setScreen(uiState: CurationListUiState) = composeRule.setContent {
        MyCurationTheme {
            CurationListScreen(
                uiState = uiState,
                onCurationClick = { events += "open:$it" },
                onEditClick = { events += "edit:$it" },
                onDeleteClick = { events += "delete:$it" },
            )
        }
    }

    private companion object {
        val LOADED = CurationListUiState.Loaded(
            listOf(CurationListItem(1, "Kotlin", 3), CurationListItem(2, "Android", 120))
        )
    }
}
