package com.phicdy.mycuration.data.repository

import app.cash.sqldelight.db.SqlDriver
import java.io.File
import java.io.InputStream
import java.io.OutputStream

class AdditionalSettingRepository(
    private val rssRepository: RssRepository,
    private val articleRepository: ArticleRepository,
    private val sqlDriver: SqlDriver
) : AdditionalSettingApi {
    override suspend fun exportDb(currentDb: File, destination: OutputStream): Boolean = false

    override suspend fun importDb(currentDb: File, source: InputStream): Boolean = false

    override suspend fun addDebugRss() {
    }

    override suspend fun deleteAllArticles() {
    }
}