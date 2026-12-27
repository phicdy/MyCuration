package com.phicdy.mycuration.articlelist.action

import com.phicdy.action.articlelist.ReadArticleAction
import com.phicdy.mycuration.articlelist.ArticleItem
import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.data.repository.ArticleRepository
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.entity.Article
import com.phicdy.mycuration.entity.FavoritableArticle
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.entity.ReadArticle
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class ReadAllCuratedArticlesActionCreatorTest {

    private val dispatcher = mock<Dispatcher>()
    private val articleRepository = mock<ArticleRepository>()
    private val rssRepository = mock<RssRepository>()
    private val actionCreator = ReadAllCuratedArticlesActionCreator(dispatcher, articleRepository, rssRepository)

    @Test
    fun `when all are read then unread count of each feed is reduced by its unread articles`() = runTest {
        val feed1 = feed(unreadCount = 10)
        val feed2 = feed(unreadCount = 4)
        whenever(rssRepository.getFeedById(1)).thenReturn(feed1)
        whenever(rssRepository.getFeedById(2)).thenReturn(feed2)
        val articles = listOf(
            article(id = 1, feedId = 1),
            article(id = 2, feedId = 1),
            article(id = 3, feedId = 1, status = Article.READ),
            article(id = 4, feedId = 2),
        )

        actionCreator.run(listOf(ArticleItem.Advertisement) + articles.map { ArticleItem.Content(it) })

        assertThat(articles.map { it.status }).containsOnly(Article.READ)
        verify(articleRepository).saveStatus(1, Article.READ)
        verify(articleRepository).saveStatus(2, Article.READ)
        verify(articleRepository, never()).saveStatus(eq(3), any())
        verify(articleRepository).saveStatus(4, Article.READ)
        verify(rssRepository).updateUnreadArticleCount(1, 8)
        verify(rssRepository).updateUnreadArticleCount(2, 3)
        verify(dispatcher).dispatch(ReadArticleAction(ReadArticle(1, 2)))
        verify(dispatcher).dispatch(ReadArticleAction(ReadArticle(2, 1)))
    }

    private fun feed(unreadCount: Int) = mock<Feed>().also {
        whenever(it.unreadAriticlesCount).thenReturn(unreadCount)
    }

    private fun article(id: Int, feedId: Int, status: String = Article.UNREAD) =
        FavoritableArticle(id, "title", "url", status, "1", 0, feedId, "feed", "icon", false)
}
