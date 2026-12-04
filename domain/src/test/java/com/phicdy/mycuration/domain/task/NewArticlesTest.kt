package com.phicdy.mycuration.domain.task

import com.phicdy.mycuration.entity.Article
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class NewArticlesTest {

    @Test
    fun `when URL is already stored then the article is skipped`() {
        val stored = article("stored", "http://example.com/stored")
        val new = article("new", "http://example.com/new")

        val result = listOf(stored, new).toNewArticles(listOf("http://example.com/stored"), FEED_ID)

        assertThat(result.map { it.title }).containsExactly("new")
    }

    @Test
    fun `when same URL appears twice in fetched articles then only the first one is kept`() {
        val first = article("first", "http://example.com/1")
        val duplicated = article("duplicated", "http://example.com/1")
        val other = article("other", "http://example.com/2")

        val result = listOf(first, duplicated, other).toNewArticles(emptyList(), FEED_ID)

        assertThat(result.map { it.title }).containsExactly("first", "other")
    }

    @Test
    fun `when all URLs are stored then no article is returned`() {
        val articles = listOf(article("a", "http://example.com/a"), article("b", "http://example.com/b"))

        val result = articles.toNewArticles(listOf("http://example.com/a", "http://example.com/b"), FEED_ID)

        assertThat(result).isEmpty()
    }

    @Test
    fun `new articles have the feed ID`() {
        val result = listOf(article("a", "http://example.com/a")).toNewArticles(emptyList(), FEED_ID)

        assertThat(result.single().feedId).isEqualTo(FEED_ID)
    }

    private fun article(title: String, url: String): Article =
        Article(0, title, url, Article.UNREAD, Article.DEDAULT_HATENA_POINT, 0, 0, "", "")

    private companion object {
        const val FEED_ID = 10
    }
}
