package com.phicdy.mycuration.articlelist.ui

import android.content.Context
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import com.phicdy.mycuration.articlelist.R
import com.phicdy.mycuration.resource.MyCurationTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ArticlesListScaffoldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = RuntimeEnvironment.getApplication()
    private val snackbarHostState = SnackbarHostState()
    private val events = mutableListOf<String>()

    @Test
    fun `search result shows title and content without actions`() {
        setSearchResult()

        composeRule.onNodeWithText(context.getString(R.string.search_result)).assertIsDisplayed()
        composeRule.onNodeWithText(CONTENT).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(R.string.all_read)).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(context.getString(R.string.search_article)).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(context.getString(R.string.scroll_article_list)).assertDoesNotExist()
    }

    @Test
    fun `when back arrow of search result is tapped then navigates up`() {
        setSearchResult()

        clickIcon(R.string.navigate_up)

        assertThat(events).containsExactly("up")
    }

    @Test
    fun `search result shows snackbar`() {
        setSearchResult()

        CoroutineScope(Dispatchers.Main).launch { snackbarHostState.showSnackbar("error") }

        composeRule.onNodeWithText("error").assertIsDisplayed()
    }

    @Test
    fun `when actions of article list are tapped then callbacks are called`() {
        setArticlesList()

        clickIcon(R.string.all_read)
        clickIcon(R.string.scroll_article_list)
        clickIcon(R.string.navigate_up)

        assertThat(events).containsExactly("readAll", "fab", "up")
    }

    @Test
    fun `when query is submitted then articles are searched and the title comes back`() {
        setArticlesList()

        clickIcon(R.string.search_article)
        composeRule.onNodeWithText(TITLE).assertDoesNotExist()
        composeRule.onNode(hasSetTextAction()).performTextInput("Kotlin")
        composeRule.onNode(hasSetTextAction()).performImeAction()

        assertThat(events).containsExactly("search:Kotlin")
        composeRule.onNodeWithText(TITLE).assertIsDisplayed()
    }

    @Test
    fun `when back arrow is tapped while searching then only the search is cancelled`() {
        setArticlesList()

        clickIcon(R.string.search_article)
        clickIcon(R.string.navigate_up)

        assertThat(events).isEmpty()
        composeRule.onNodeWithText(TITLE).assertIsDisplayed()
    }

    private fun clickIcon(descriptionRes: Int) {
        composeRule.onNodeWithContentDescription(context.getString(descriptionRes)).performClick()
    }

    private fun setSearchResult() = composeRule.setContent {
        MyCurationTheme {
            ArticleSearchResultScaffold(
                snackbarHostState = snackbarHostState,
                onNavigateUp = { events += "up" },
            ) { Text(CONTENT) }
        }
    }

    private fun setArticlesList() = composeRule.setContent {
        MyCurationTheme {
            ArticlesListScaffold(
                title = TITLE,
                snackbarHostState = snackbarHostState,
                onNavigateUp = { events += "up" },
                onReadAllClick = { events += "readAll" },
                onSearch = { query -> events += "search:$query" },
                onFabClick = { events += "fab" },
            ) { Text(CONTENT) }
        }
    }

    private companion object {
        const val TITLE = "All articles"
        const val CONTENT = "content"
    }
}
