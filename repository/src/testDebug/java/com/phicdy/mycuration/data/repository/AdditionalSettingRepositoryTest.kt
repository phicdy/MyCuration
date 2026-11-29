package com.phicdy.mycuration.data.repository

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.mock
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

class AdditionalSettingRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private lateinit var currentDb: File
    private lateinit var driver: SqlDriver
    private lateinit var repository: AdditionalSettingRepository

    @Before
    fun setUp() {
        currentDb = File(temporaryFolder.root, "rss_manage")
        driver = createFeedDatabase(currentDb, "Current feed")
        repository = AdditionalSettingRepository(mock(), mock(), driver)
    }

    @After
    fun tearDown() {
        driver.close()
    }

    @Test
    fun exportDbWritesCurrentDatabase(): Unit = runBlocking {
        val output = ByteArrayOutputStream()

        val isSucceeded = repository.exportDb(currentDb, output)

        assertThat(isSucceeded).isTrue()
        val exportedDb = File(temporaryFolder.root, "exported")
        exportedDb.writeBytes(output.toByteArray())
        assertThat(exportedDb.feedTitles()).containsExactly("Current feed")
    }

    @Test
    fun importDbReplacesCurrentDatabase(): Unit = runBlocking {
        val importedDb = File(temporaryFolder.root, "imported")
        createFeedDatabase(importedDb, "Imported feed").close()

        val isSucceeded = repository.importDb(currentDb, importedDb.inputStream())

        assertThat(isSucceeded).isTrue()
        assertThat(currentDb.feedTitles()).containsExactly("Imported feed")
    }

    @Test
    fun importDbKeepsCurrentDatabaseWhenFileIsNotDatabase(): Unit = runBlocking {
        val source = ByteArrayInputStream("not a database".toByteArray())

        val isSucceeded = repository.importDb(currentDb, source)

        assertThat(isSucceeded).isFalse()
        assertThat(driver.feedTitles()).containsExactly("Current feed")
    }

    private fun createFeedDatabase(file: File, title: String): SqlDriver {
        val sqlDriver = JdbcSqliteDriver("jdbc:sqlite:${file.path}")
        sqlDriver.execute(null, "CREATE TABLE feeds (title TEXT NOT NULL)", 0)
        sqlDriver.execute(null, "INSERT INTO feeds VALUES ('$title')", 0)
        return sqlDriver
    }

    private fun File.feedTitles(): List<String> {
        val sqlDriver = JdbcSqliteDriver("jdbc:sqlite:$path")
        return try {
            sqlDriver.feedTitles()
        } finally {
            sqlDriver.close()
        }
    }

    private fun SqlDriver.feedTitles(): List<String> = executeQuery(
        identifier = null,
        sql = "SELECT title FROM feeds",
        mapper = { cursor ->
            val titles = mutableListOf<String>()
            while (cursor.next().value) {
                titles.add(cursor.getString(0).orEmpty())
            }
            QueryResult.Value(titles)
        },
        parameters = 0
    ).value
}
