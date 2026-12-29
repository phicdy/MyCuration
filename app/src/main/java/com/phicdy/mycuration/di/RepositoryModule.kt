package com.phicdy.mycuration.di

import android.content.Context
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.AdditionalSettingApi
import com.phicdy.mycuration.data.repository.AdditionalSettingRepository
import com.phicdy.mycuration.data.repository.ArticleRepository
import com.phicdy.mycuration.data.repository.CurationRepository
import com.phicdy.mycuration.data.repository.FilterRepository
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.domain.rss.RssParser
import com.phicdy.mycuration.domain.task.NetworkTaskManager
import com.phicdy.mycuration.repository.Database
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Singleton
    @Provides
    fun provideSqlDriver(
        @ApplicationContext context: Context,
    ): SqlDriver = AndroidSqliteDriver(
        schema = Database.Schema,
        context = context,
        name = "rss_manage"
    )

    @Singleton
    @Provides
    fun provideDatabase(sqlDriver: SqlDriver): Database = Database(sqlDriver)

    @Singleton
    @Provides
    fun providePreferenceHelper(): PreferenceHelper = PreferenceHelper

    @Singleton
    @Provides
    fun provideNetworkTaskManager(
            articleRepository: ArticleRepository,
            rssRepository: RssRepository,
            curationRepository: CurationRepository,
            filterRepository: FilterRepository,
            okHttpClient: OkHttpClient
    ): NetworkTaskManager = NetworkTaskManager(
        articleRepository,
        rssRepository,
        curationRepository,
        filterRepository,
        okHttpClient,
        RssParser()
    )

    @Singleton
    @Provides
    fun provideAdditionalSettingApi(
        rssRepository: RssRepository,
        articleRepository: ArticleRepository,
        sqlDriver: SqlDriver
    ): AdditionalSettingApi =
        AdditionalSettingRepository(rssRepository, articleRepository, sqlDriver)

    @Singleton
    @Provides
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        // The default read timeout restarts whenever some data arrives and a whole call has no
        // limit by default, so a server that keeps sending data slowly could block the update
        .callTimeout(30, TimeUnit.SECONDS)
        .build()
}