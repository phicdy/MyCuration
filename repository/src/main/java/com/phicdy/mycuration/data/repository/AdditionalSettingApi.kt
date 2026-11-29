package com.phicdy.mycuration.data.repository

import java.io.File
import java.io.InputStream
import java.io.OutputStream

interface AdditionalSettingApi {

    /**
     * @return true if succeeded
     */
    suspend fun exportDb(currentDb: File, destination: OutputStream): Boolean

    /**
     * Replaces the current database with [source]. The database connection is closed when this
     * succeeds, so the app has to be restarted after that.
     *
     * @return true if succeeded
     */
    suspend fun importDb(currentDb: File, source: InputStream): Boolean
    suspend fun addDebugRss()

    suspend fun deleteAllArticles()
}