package com.phicdy.mycuration.rss

import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.entity.RssListMode
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

class RssListItemFactory @Inject constructor() {

    fun create(
        mode: RssListMode,
        allRss: List<Feed>,
        now: Instant = Instant.now()
    ): Pair<RssListMode, List<RssListItem>> {
        val newMode = when (mode) {
            RssListMode.UNREAD_ONLY -> if (allRss.none { it.unreadAriticlesCount > 0 }) {
                RssListMode.ALL
            } else {
                RssListMode.UNREAD_ONLY
            }
            RssListMode.ALL -> RssListMode.ALL
        }
        val list = mutableListOf<RssListItem>().apply {
            add(RssListItem.All(allRss.sumBy { it.unreadAriticlesCount }))
            add(RssListItem.Favroite)
            when (newMode) {
                RssListMode.UNREAD_ONLY -> allRss.filter { it.unreadAriticlesCount > 0 }
                RssListMode.ALL -> allRss
            }.map {
                this.add(RssListItem.Content(
                        rssId = it.id,
                        rssTitle = it.title,
                        isDefaultIcon = it.iconPath.isBlank() || it.iconPath == Feed.DEDAULT_ICON_PATH,
                        rssIconPath = it.iconPath,
                        unreadCount = it.unreadAriticlesCount,
                        staleDays = it.toStaleDays(now)
                ))
            }
            when (newMode) {
                RssListMode.UNREAD_ONLY -> RssListFooterState.UNREAD_ONLY
                RssListMode.ALL -> RssListFooterState.ALL
            }.let {
                add(RssListItem.Footer(it))
            }
        }
        return Pair(newMode, list)
    }

    private fun Feed.toStaleDays(now: Instant): Long? {
        // Unknown, e.g. the first fetch failed
        if (lastUpdated == 0L) return null
        val days = Duration.between(Instant.ofEpochMilli(lastUpdated), now).toDays()
        return if (days >= STALE_THRESHOLD_DAYS) days else null
    }

    companion object {
        const val STALE_THRESHOLD_DAYS: Long = 3
    }
}