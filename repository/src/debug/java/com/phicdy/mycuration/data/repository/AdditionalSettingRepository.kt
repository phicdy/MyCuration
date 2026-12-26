package com.phicdy.mycuration.data.repository

import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption


class AdditionalSettingRepository(
    private val rssRepository: RssRepository,
    private val articleRepository: ArticleRepository,
    private val sqlDriver: SqlDriver
) : AdditionalSettingApi {

    override suspend fun exportDb(currentDb: File, destination: OutputStream): Boolean =
        withContext(Dispatchers.IO) {
            try {
                // Move the WAL content into the main file so that the exported file has every change
                checkpointWal()
                destination.use { output -> currentDb.inputStream().use { it.copyTo(output) } }
                true
            } catch (e: Exception) {
                Timber.e(e)
                false
            }
        }

    override suspend fun importDb(currentDb: File, source: InputStream): Boolean =
        withContext(Dispatchers.IO) {
            val importedDb = File(currentDb.parentFile, "${currentDb.name}-import")
            try {
                source.use { input -> importedDb.outputStream().use { input.copyTo(it) } }
                if (!importedDb.isSqliteDatabase()) {
                    Timber.w("Selected file is not a SQLite database")
                    return@withContext false
                }
                // Overwriting the file of an open database corrupts it, so close it first
                sqlDriver.close()
                File(currentDb.path + "-wal").delete()
                File(currentDb.path + "-shm").delete()
                Files.move(
                    importedDb.toPath(),
                    currentDb.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
                )
                true
            } catch (e: Exception) {
                Timber.e(e)
                false
            } finally {
                importedDb.delete()
            }
        }

    private fun checkpointWal() {
        sqlDriver.executeQuery(
            identifier = null,
            sql = "PRAGMA wal_checkpoint(TRUNCATE)",
            mapper = { cursor -> cursor.next() },
            parameters = 0
        )
    }

    private fun File.isSqliteDatabase(): Boolean {
        val header = ByteArray(SQLITE_HEADER.size)
        val readSize = inputStream().use { it.read(header) }
        return readSize == header.size && header.contentEquals(SQLITE_HEADER)
    }

    override suspend fun addDebugRss() {
        rssRepository.store(
            "Yahoo!ニュース・トピックス - 主要",
            "https://news.yahoo.co.jp/rss/topics/top-picks.xml",
            "RSS2.0",
            "https://news.yahoo.co.jp"
        )
        rssRepository.store(
            "Yahoo!ニュース・トピックス - 国際",
            "https://news.yahoo.co.jp/rss/topics/world.xml",
            "RSS2.0",
            "https://news.yahoo.co.jp"
        )
        rssRepository.store(
            "Yahoo!ニュース・トピックス - エンタメ",
            "https://news.yahoo.co.jp/rss/topics/entertainment.xml",
            "RSS2.0",
            "https://news.yahoo.co.jp"
        )
        rssRepository.store(
            "Yahoo!ニュース・トピックス - IT",
            "https://news.yahoo.co.jp/rss/topics/it.xml",
            "RSS2.0",
            "https://news.yahoo.co.jp"
        )
        rssRepository.store(
            "Yahoo!ニュース・トピックス - 地域",
            "https://news.yahoo.co.jp/rss/topics/local.xml",
            "RSS2.0",
            "https://news.yahoo.co.jp"
        )
    }

    override suspend fun deleteAllArticles() {
        articleRepository.deleteAll()
        rssRepository.getAllFeeds().forEach {
            rssRepository.updateUnreadArticleCount(it.id, 0)
        }
    }

    companion object {
        private val SQLITE_HEADER: ByteArray = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
    }
}
