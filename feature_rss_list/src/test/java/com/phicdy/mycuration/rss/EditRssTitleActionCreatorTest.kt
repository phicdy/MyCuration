package com.phicdy.mycuration.rss

import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.data.repository.RssRepository
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class EditRssTitleActionCreatorTest {
    @Test
    fun editEmptyTitle() = runTest {
        val dispatcher = mock<Dispatcher>()
        EditRssTitleActionCreator(dispatcher, mock()).run("", 0)
        argumentCaptor<EditRssTitleErrorAction> {
            verify(dispatcher).dispatch(capture())
            assertThat(firstValue.value).isEqualTo(RssListMessage.Type.ERROR_EMPTY_RSS_TITLE_EDIT)
        }
    }

    @Test
    fun succeedToEdit() = runTest {
        val dispatcher = mock<Dispatcher>()
        val repository = mock<RssRepository> {
            onBlocking { saveNewTitle(0, "title") } doReturn 1
        }
        EditRssTitleActionCreator(dispatcher, repository).run("title", 0)
        argumentCaptor<EditRssTitleSuccessAction> {
            verify(dispatcher).dispatch(capture())
            assertThat(firstValue.value).isEqualTo(EditRssTitleValue("title", 0))
        }
    }
}