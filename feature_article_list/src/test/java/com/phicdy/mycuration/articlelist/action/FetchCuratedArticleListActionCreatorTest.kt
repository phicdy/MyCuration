package com.phicdy.mycuration.articlelist.action

import com.phicdy.mycuration.articlelist.ArticleItem
import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.ArticleRepository
import com.phicdy.mycuration.entity.Article
import com.phicdy.mycuration.entity.FavoritableArticle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class FetchCuratedArticleListActionCreatorTest {

    private val dispatcher = mock<Dispatcher>()
    private val articleRepository = mock<ArticleRepository>()
    private val preferenceHelper = mock<PreferenceHelper>()
    private val actionCreator = FetchCuratedArticleListActionCreator(dispatcher, articleRepository, preferenceHelper)

    @Test
    fun `when curation has unread articles then only they are shown below the ad`() = runTest {
        whenever(preferenceHelper.sortNewArticleTop).thenReturn(true)
        whenever(articleRepository.getAllUnreadArticlesOfCuration(5, true))
            .thenReturn(listOf(article(Article.UNREAD)))

        actionCreator.run(5)

        verify(dispatcher).dispatch(FetchArticleAction(expectedItems(Article.UNREAD)))
        verify(articleRepository, never()).getAllArticlesOfCuration(any(), any())
    }

    @Test
    fun `when all articles of curation are read then all of them are shown below the ad`() = runTest {
        whenever(preferenceHelper.sortNewArticleTop).thenReturn(false)
        whenever(articleRepository.getAllUnreadArticlesOfCuration(5, false)).thenReturn(emptyList())
        whenever(articleRepository.getAllArticlesOfCuration(5, false)).thenReturn(listOf(article(Article.READ)))

        actionCreator.run(5)

        verify(dispatcher).dispatch(FetchArticleAction(expectedItems(Article.READ)))
    }

    private fun article(status: String) =
        Article(1, "title", "url", status, "2", 3, 4, "feed", "icon")

    private fun expectedItems(status: String) = listOf(
        ArticleItem.Advertisement,
        ArticleItem.Content(FavoritableArticle(1, "title", "url", status, "2", 3, 4, "feed", "icon", false)),
    )
}
