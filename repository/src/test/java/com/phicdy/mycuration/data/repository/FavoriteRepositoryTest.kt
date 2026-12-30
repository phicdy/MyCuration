package com.phicdy.mycuration.data.repository

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.phicdy.mycuration.repository.Database
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test

class FavoriteRepositoryTest {

    private lateinit var driver: SqlDriver
    private lateinit var repository: FavoriteRepository

    @Before
    fun setUp() {
        driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        Database.Schema.create(driver)
        val database = Database(driver)
        database.feedQueries.insert("Feed", "https://example.com/feed", "RSS2.0", "icon", "https://example.com", 0)
        val feedId = database.feedQueries.selectLastInsertRowId().executeAsOne()
        listOf("old favorite", "not favorite", "new favorite").forEachIndexed { index, title ->
            database.articleQueries.insert(title, "https://example.com/$index", "unread", "0", index.toLong(), feedId)
            if (title != "not favorite") {
                database.favoriteArticleQueries.insert(database.articleQueries.selectLastInsertRowId().executeAsOne())
            }
        }
        repository = FavoriteRepository(database)
    }

    @After
    fun tearDown() {
        driver.close()
    }

    @Test
    fun `only favorite articles are fetched from the newest`() = runTest {
        val articles = repository.fetchAll(isNewestArticleTop = true)

        assertThat(articles.map { it.title }).containsExactly("new favorite", "old favorite")
        assertThat(articles).allMatch { it.isFavorite }
    }

    @Test
    fun `only favorite articles are fetched from the oldest`() = runTest {
        val articles = repository.fetchAll(isNewestArticleTop = false)

        assertThat(articles.map { it.title }).containsExactly("old favorite", "new favorite")
        assertThat(articles).allMatch { it.isFavorite }
    }
}
