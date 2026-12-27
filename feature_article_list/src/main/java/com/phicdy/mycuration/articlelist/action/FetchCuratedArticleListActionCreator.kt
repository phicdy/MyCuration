package com.phicdy.mycuration.articlelist.action

import com.phicdy.mycuration.articlelist.ArticleItem
import com.phicdy.mycuration.core.ActionCreator1
import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.ArticleRepository
import com.phicdy.mycuration.entity.Article
import com.phicdy.mycuration.entity.FavoritableArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Fetches the unread articles of a curation, or all of its articles when everything is read. */
class FetchCuratedArticleListActionCreator @Inject constructor(
        private val dispatcher: Dispatcher,
        private val articleRepository: ArticleRepository,
        private val preferenceHelper: PreferenceHelper
) : ActionCreator1<Int> {

    @Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
    override suspend fun run(curationId: Int) {
        withContext(Dispatchers.IO) {
            val isNewestArticleTop = preferenceHelper.sortNewArticleTop
            val articles = articleRepository.getAllUnreadArticlesOfCuration(curationId, isNewestArticleTop)
                    .ifEmpty { articleRepository.getAllArticlesOfCuration(curationId, isNewestArticleTop) }
            val items = listOf(ArticleItem.Advertisement) +
                    articles.map { ArticleItem.Content(it.toFavoritableArticle()) }
            dispatcher.dispatch(FetchArticleAction(items))
        }
    }
}

/**
 * The queries of a curation do not read the favorite status, so [FavoritableArticle.isFavorite]
 * is always false. The curated list hides the favorite button.
 */
private fun Article.toFavoritableArticle() = FavoritableArticle(
        id = id,
        title = title,
        url = url,
        status = status,
        point = point,
        postedDate = postedDate,
        feedId = feedId,
        feedTitle = feedTitle,
        feedIconPath = feedIconPath,
        isFavorite = false
)
