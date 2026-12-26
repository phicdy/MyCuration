package com.phicdy.mycuration.rss

import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object LastUpdateTimeFormatter {

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("M/d HH:mm")
    private val yearDateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/M/d HH:mm")

    /**
     * Formats only the time for an update of today, and adds the date (and the year if it's not
     * this year) for an older one, e.g. "08:15", "12/10 08:15" or "2025/12/10 08:15".
     */
    fun format(lastUpdate: Instant, now: ZonedDateTime): String {
        val lastUpdateDateTime = lastUpdate.atZone(now.zone)
        val formatter = when {
            lastUpdateDateTime.toLocalDate() == now.toLocalDate() -> timeFormatter
            lastUpdateDateTime.year == now.year -> dateTimeFormatter
            else -> yearDateTimeFormatter
        }
        return lastUpdateDateTime.format(formatter)
    }
}
