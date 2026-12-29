package com.phicdy.mycuration.domain.task

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.data.repository.ArticleRepository
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.domain.rss.RssParser
import com.phicdy.mycuration.entity.Feed
import kotlinx.coroutines.test.runTest
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.RecordedRequest
import mockwebserver3.SocketEffect
import mockwebserver3.junit4.MockWebServerRule
import okhttp3.OkHttpClient
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class NetworkTaskManagerTest {

    @get:Rule
    val serverRule = MockWebServerRule()

    // Treat the article as stored, so that the update finishes without the Hatena bookmark API
    private val articleRepository = mock<ArticleRepository> {
        on { getStoredUrlListIn(any()) } doReturn listOf(ARTICLE_URL)
    }
    private val rssRepository = mock<RssRepository>()

    private val client = OkHttpClient.Builder()
        .callTimeout(1, TimeUnit.SECONDS)
        .build()

    private val networkTaskManager = NetworkTaskManager(
        articleRepository,
        rssRepository,
        mock(),
        mock(),
        client,
        RssParser()
    )

    @Before
    fun setup() {
        serverRule.server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.url.encodedPath) {
                "/no-response" -> MockResponse.Builder().onResponseStart(SocketEffect.Stall).build()
                // Each byte arrives within the read timeout, but the whole body takes more than 10 seconds
                "/slow" -> MockResponse.Builder()
                    .body(RSS)
                    .throttleBody(1, 100, TimeUnit.MILLISECONDS)
                    .build()
                // The parser stops at </rss> and leaves the rest of the body unread
                "/trailing-data" -> MockResponse.Builder().body(RSS + " ".repeat(1_000_000)).build()
                else -> MockResponse.Builder().body(RSS).build()
            }
        }
    }

    @Test
    fun `other feeds are updated when a server does not respond`() = runTest {
        val result = networkTaskManager.updateAll(listOf(feed(1, "/no-response"), feed(2, "/rss")))

        assertThat(result.map { it.lastUpdated > 0 }).containsExactly(false, true)
    }

    @Test
    fun `other feeds are updated when a server keeps sending data slowly`() = runTest {
        val result = networkTaskManager.updateAll(listOf(feed(1, "/slow"), feed(2, "/rss")))

        assertThat(result.map { it.lastUpdated > 0 }).containsExactly(false, true)
    }

    @Test
    fun `connection is released when the parser stops before the end of the body`() = runTest {
        networkTaskManager.updateFeed(feed(1, "/trailing-data"))

        val pool = client.connectionPool
        assertThat(pool.connectionCount() - pool.idleConnectionCount()).isZero()
    }

    private fun feed(id: Int, path: String) =
        Feed(id = id, title = path, url = serverRule.server.url(path).toString())

    private companion object {
        const val ARTICLE_URL = "https://example.com/article"
        const val RSS = """<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0">
  <channel>
    <title>Example</title>
    <link>https://example.com/</link>
    <item>
      <title>Article</title>
      <link>$ARTICLE_URL</link>
      <pubDate>Mon, 28 Dec 2026 10:00:00 +0900</pubDate>
    </item>
  </channel>
</rss>
"""
    }
}
