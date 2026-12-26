package com.phicdy.mycuration.rss

import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.entity.RssListMode
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.time.Duration
import java.time.Instant

class RssListItemFactoryTest {

    private val now: Instant = Instant.parse("2026-12-13T12:00:00Z")

    @Test
    fun feedUpdatedJustBeforeThresholdIsNotStale() {
        val lastUpdated = now - Duration.ofDays(RssListItemFactory.STALE_THRESHOLD_DAYS) + Duration.ofMinutes(1)
        assertThat(staleDaysOf(lastUpdated.toEpochMilli())).isNull()
    }

    @Test
    fun feedUpdatedAtThresholdIsStale() {
        val lastUpdated = now - Duration.ofDays(RssListItemFactory.STALE_THRESHOLD_DAYS)
        assertThat(staleDaysOf(lastUpdated.toEpochMilli())).isEqualTo(3L)
    }

    @Test
    fun staleDaysAreFullDaysSinceLastUpdate() {
        val lastUpdated = now - Duration.ofDays(10) - Duration.ofHours(23)
        assertThat(staleDaysOf(lastUpdated.toEpochMilli())).isEqualTo(10L)
    }

    @Test
    fun feedNeverUpdatedIsNotStale() {
        assertThat(staleDaysOf(0)).isNull()
    }

    private fun staleDaysOf(lastUpdated: Long): Long? {
        val feed = Feed(id = 1, title = "title", unreadAriticlesCount = 1, lastUpdated = lastUpdated)
        val (_, items) = RssListItemFactory().create(RssListMode.ALL, listOf(feed), now)
        return items.filterIsInstance<RssListItem.Content>().single().staleDays
    }
}
