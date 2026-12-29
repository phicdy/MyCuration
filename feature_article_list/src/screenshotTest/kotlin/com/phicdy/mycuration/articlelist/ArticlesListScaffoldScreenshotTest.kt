package com.phicdy.mycuration.articlelist

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.phicdy.mycuration.articlelist.ui.ArticleSearchResultScaffold
import com.phicdy.mycuration.articlelist.ui.ArticlesListScaffold
import com.phicdy.mycuration.articlelist.ui.ArticlesListSearchState
import com.phicdy.mycuration.articlelist.ui.TopBarScrollState
import com.phicdy.mycuration.articlelist.ui.rememberArticlesListSearchState
import com.phicdy.mycuration.articlelist.ui.rememberTopBarScrollState
import com.phicdy.mycuration.articlelist.ui.EmptyArticleList
import com.phicdy.mycuration.resource.MyCurationTheme

/**
 * Screenshots of the Compose frame of ArticlesListActivity: top app bar, FAB and content area.
 */
@PreviewTest
@Preview(name = "Light", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ArticlesListScaffoldPreview() {
    ArticlesListScaffoldSample(searchState = rememberArticlesListSearchState())
}

/** Search field just opened: the hint is shown. */
@PreviewTest
@Preview(name = "Light", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ArticlesListScaffoldSearchingPreview() {
    ArticlesListScaffoldSample(searchState = rememberArticlesListSearchState(isSearching = true))
}

/** Search field with a query being typed. */
@PreviewTest
@Preview(name = "Light", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ArticlesListScaffoldSearchQueryPreview() {
    ArticlesListScaffoldSample(searchState = rememberArticlesListSearchState(isSearching = true, query = "Kotlin"))
}

/** Top app bar half hidden by scrolling: its upper part is cut off and the content moves up. */
@PreviewTest
@Preview(name = "Light", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ArticlesListScaffoldTopBarHalfHiddenPreview() {
    ArticlesListScaffoldSample(
        searchState = rememberArticlesListSearchState(),
        topBarScrollState = rememberTopBarScrollState(hiddenFraction = 0.5f),
    )
}

/** Frame of ArticleSearchResultActivity: no actions and no FAB. */
@PreviewTest
@Preview(name = "Light", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 360, heightDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ArticleSearchResultScaffoldPreview() {
    MyCurationTheme {
        ArticleSearchResultScaffold(
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateUp = {},
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                EmptyArticleList(text = stringResource(R.string.no_search_result))
            }
        }
    }
}

@Composable
private fun ArticlesListScaffoldSample(
    searchState: ArticlesListSearchState,
    topBarScrollState: TopBarScrollState = rememberTopBarScrollState(),
) {
    MyCurationTheme {
        ArticlesListScaffold(
            title = stringResource(R.string.all),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateUp = {},
            onReadAllClick = {},
            onSearch = {},
            onFabClick = {},
            searchState = searchState,
            topBarScrollState = topBarScrollState,
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                EmptyArticleList(text = stringResource(R.string.no_article))
            }
        }
    }
}
