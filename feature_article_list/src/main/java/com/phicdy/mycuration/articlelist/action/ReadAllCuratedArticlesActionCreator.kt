package com.phicdy.mycuration.articlelist.action

import com.phicdy.action.articlelist.ReadArticleAction
import com.phicdy.mycuration.articlelist.ArticleItem
import com.phicdy.mycuration.core.ActionCreator1
import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.data.repository.ArticleRepository
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.entity.Article
import com.phicdy.mycuration.entity.ReadArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Marks the unread articles of a curation as read and reduces the unread count of each feed by
 * the number of its articles that were read.
 */
class ReadAllCuratedArticlesActionCreator @Inject constructor(
        private val dispatcher: Dispatcher,
        private val articleRepository: ArticleRepository,
        private val rssRepository: RssRepository
) : ActionCreator1<List<ArticleItem>> {

    @Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
    override suspend fun run(items: List<ArticleItem>) {
        withContext(Dispatchers.IO) {
            val unread = items.filterIsInstance<ArticleItem.Content>()
                    .map { it.value }
                    .filter { it.status == Article.UNREAD }
            for (article in unread) {
                article.status = Article.READ
                articleRepository.saveStatus(article.id, Article.READ)
            }
            for ((feedId, articles) in unread.groupBy { it.feedId }) {
                val rss = rssRepository.getFeedById(feedId) ?: continue
                rssRepository.updateUnreadArticleCount(feedId, rss.unreadAriticlesCount - articles.size)
                dispatcher.dispatch(ReadArticleAction(ReadArticle(feedId, articles.size)))
            }
        }
    }
}
