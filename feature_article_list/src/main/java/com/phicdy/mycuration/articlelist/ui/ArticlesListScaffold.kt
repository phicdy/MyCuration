package com.phicdy.mycuration.articlelist.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Scaffold
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.phicdy.mycuration.articlelist.R
import com.phicdy.mycuration.feature.util.BackTopAppBar
import com.phicdy.mycuration.feature.util.SearchField
import com.phicdy.mycuration.feature.util.TOOLBAR_ICON_ALPHA
import com.phicdy.mycuration.feature.util.ToolbarAction
import com.phicdy.mycuration.feature.util.TopAppBarTitle

/**
 * Screen frame of ArticlesListActivity, FavoriteArticlesListActivity and
 * CuratedArticlesListActivity: top app bar with the "All read" and search actions, the FAB that
 * scrolls down and marks articles as read, and a snackbar host.
 *
 * The top app bar hides while the content is scrolled down and comes back when it is scrolled
 * up, except while searching.
 *
 * @param hidesTopBarOnScroll false to keep the top app bar in place while the content is scrolled
 */
@Composable
fun ArticlesListScaffold(
    title: String,
    snackbarHostState: SnackbarHostState,
    onNavigateUp: () -> Unit,
    onReadAllClick: () -> Unit,
    onSearch: (query: String) -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier,
    hidesTopBarOnScroll: Boolean = true,
    searchState: ArticlesListSearchState = rememberArticlesListSearchState(),
    topBarScrollState: TopBarScrollState = rememberTopBarScrollState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    LaunchedEffect(searchState.isSearching, hidesTopBarOnScroll) {
        topBarScrollState.isEnabled = hidesTopBarOnScroll && !searchState.isSearching
        if (searchState.isSearching) topBarScrollState.show()
    }
    Scaffold(
        modifier = modifier.nestedScroll(topBarScrollState.nestedScrollConnection),
        scaffoldState = rememberScaffoldState(snackbarHostState = snackbarHostState),
        topBar = {
            Box(modifier = Modifier.hideOnScroll(topBarScrollState)) {
                ArticlesListTopBar(
                    title = title,
                    searchState = searchState,
                    onNavigateUp = onNavigateUp,
                    onReadAllClick = onReadAllClick,
                    onSearch = onSearch,
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onFabClick,
                backgroundColor = colorResource(R.color.accent),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_down),
                    contentDescription = stringResource(R.string.scroll_article_list),
                    alpha = TOOLBAR_ICON_ALPHA,
                )
            }
        },
        content = content,
    )
}

/**
 * Screen frame of ArticleSearchResultActivity: top app bar with only the title and the back
 * arrow, and a snackbar host. The top app bar stays in place while the content is scrolled.
 */
@Composable
internal fun ArticleSearchResultScaffold(
    snackbarHostState: SnackbarHostState,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        scaffoldState = rememberScaffoldState(snackbarHostState = snackbarHostState),
        topBar = {
            BackTopAppBar(
                title = { TopAppBarTitle(stringResource(R.string.search_result)) },
                onNavigateUp = onNavigateUp,
            )
        },
        content = content,
    )
}

/**
 * Top app bar. The search action replaces the title with a text field, like the former
 * collapsible SearchView.
 */
@Composable
private fun ArticlesListTopBar(
    title: String,
    searchState: ArticlesListSearchState,
    onNavigateUp: () -> Unit,
    onReadAllClick: () -> Unit,
    onSearch: (query: String) -> Unit,
) {
    BackHandler(enabled = searchState.isSearching, onBack = searchState::cancelSearch)
    BackTopAppBar(
        title = {
            if (searchState.isSearching) {
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
                SearchField(
                    queryState = searchState.queryState,
                    hint = stringResource(R.string.search_article),
                    onSubmit = {
                        if (searchState.query.isNotBlank()) {
                            onSearch(searchState.query)
                            searchState.cancelSearch()
                        }
                    },
                    modifier = Modifier.focusRequester(focusRequester),
                )
            } else {
                TopAppBarTitle(title)
            }
        },
        onNavigateUp = if (searchState.isSearching) searchState::cancelSearch else onNavigateUp,
        actions = {
            if (!searchState.isSearching) {
                ToolbarAction(R.drawable.ic_check, stringResource(R.string.all_read), onReadAllClick)
                ToolbarAction(R.drawable.ic_search, stringResource(R.string.search_article), searchState::startSearch)
            }
        },
    )
}

/**
 * Whether the top app bar shows the search field, and the query being typed.
 */
@Stable
class ArticlesListSearchState(isSearching: Boolean, query: String) {
    var isSearching: Boolean by mutableStateOf(isSearching)
        private set
    val queryState: TextFieldState = TextFieldState(query)
    val query: String
        get() = queryState.text.toString()

    fun startSearch() {
        isSearching = true
    }

    fun cancelSearch() {
        isSearching = false
        queryState.clearText()
    }

    companion object {
        val Saver: Saver<ArticlesListSearchState, Any> = listSaver(
            save = { listOf(it.isSearching, it.query) },
            restore = { ArticlesListSearchState(isSearching = it[0] as Boolean, query = it[1] as String) },
        )
    }
}

@Composable
fun rememberArticlesListSearchState(
    isSearching: Boolean = false,
    query: String = "",
): ArticlesListSearchState = rememberSaveable(saver = ArticlesListSearchState.Saver) {
    ArticlesListSearchState(isSearching = isSearching, query = query)
}
