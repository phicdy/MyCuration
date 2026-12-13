package com.phicdy.mycuration.rss

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class LastUpdateTimeFormatterTest {

    private val zone: ZoneId = ZoneId.of("Asia/Tokyo")
    private val now: ZonedDateTime = ZonedDateTime.of(2026, 12, 13, 21, 30, 0, 0, zone)

    @Test
    fun showOnlyTimeForUpdateOfToday() {
        val lastUpdate = ZonedDateTime.of(2026, 12, 13, 8, 5, 0, 0, zone).toInstant()
        assertThat(LastUpdateTimeFormatter.format(lastUpdate, now)).isEqualTo("08:05")
    }

    @Test
    fun showOnlyTimeForUpdateJustAfterMidnight() {
        val lastUpdate = ZonedDateTime.of(2026, 12, 13, 0, 0, 0, 0, zone).toInstant()
        assertThat(LastUpdateTimeFormatter.format(lastUpdate, now)).isEqualTo("00:00")
    }

    @Test
    fun showDateForUpdateOfYesterday() {
        val lastUpdate = ZonedDateTime.of(2026, 12, 12, 23, 59, 0, 0, zone).toInstant()
        assertThat(LastUpdateTimeFormatter.format(lastUpdate, now)).isEqualTo("12/12 23:59")
    }

    @Test
    fun showDateForUpdateEarlierThisYear() {
        val lastUpdate = ZonedDateTime.of(2026, 1, 5, 8, 15, 0, 0, zone).toInstant()
        assertThat(LastUpdateTimeFormatter.format(lastUpdate, now)).isEqualTo("1/5 08:15")
    }

    @Test
    fun showYearForUpdateOfPreviousYear() {
        val lastUpdate = ZonedDateTime.of(2025, 12, 10, 8, 15, 0, 0, zone).toInstant()
        assertThat(LastUpdateTimeFormatter.format(lastUpdate, now)).isEqualTo("2025/12/10 08:15")
    }

    @Test
    fun useTimeZoneOfNow() {
        // 2026-12-12T23:30Z is 2026-12-13 08:30 in Tokyo
        val lastUpdate = ZonedDateTime.of(2026, 12, 12, 23, 30, 0, 0, ZoneId.of("UTC")).toInstant()
        assertThat(LastUpdateTimeFormatter.format(lastUpdate, now)).isEqualTo("08:30")
    }
}
