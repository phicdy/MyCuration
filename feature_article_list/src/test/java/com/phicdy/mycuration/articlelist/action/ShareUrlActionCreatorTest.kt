package com.phicdy.mycuration.articlelist.action

import com.phicdy.mycuration.articlelist.ArticleItem
import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.entity.FavoritableArticle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions

@ExperimentalCoroutinesApi
class ShareUrlActionCreatorTest {

    @Test
    fun `share url of position of articles`() {
        runBlocking {
            val dispatcher = mock<Dispatcher>()
            val article = mock<FavoritableArticle> {
                on { url } doReturn "aaa"
            }
            ShareUrlActionCreator(
                    dispatcher = dispatcher
            ).run(
                    position = 0,
                    items = listOf(ArticleItem.Content(article))
            )
            argumentCaptor<ShareUrlAction> {
                verify(dispatcher).dispatch(capture())
                assertThat(firstValue.value).isEqualTo("aaa")
            }
        }
    }

    @Test
    fun `when minus positon then return soon`() {
        runBlocking {
            val dispatcher = mock<Dispatcher>()
            val article = mock<FavoritableArticle> {
                on { url } doReturn "aaa"
            }
            ShareUrlActionCreator(
                    dispatcher = dispatcher
            ).run(
                    position = -1,
                    items = listOf(ArticleItem.Content(article))
            )
            verifyNoInteractions(dispatcher)
        }
    }

    @Test
    fun `when positon exceeds the article list size then return soon`() {
        runBlocking {
            val dispatcher = mock<Dispatcher>()
            val article = mock<FavoritableArticle> {
                on { url } doReturn "aaa"
            }
            ShareUrlActionCreator(
                    dispatcher = dispatcher
            ).run(
                    position = 1,
                    items = listOf(ArticleItem.Content(article))
            )
            verifyNoInteractions(dispatcher)
        }
    }
}