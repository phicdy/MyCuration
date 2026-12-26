package com.phicdy.feature_register_filter

import com.phicdy.mycuration.entity.Feed

class FeedSelection(selected: List<Feed>) {

    private val selectedFeeds: MutableMap<Int, Feed> = selected.associateByTo(linkedMapOf()) { it.id }

    fun isSelected(feed: Feed): Boolean = feed.id in selectedFeeds

    fun select(feed: Feed) {
        selectedFeeds[feed.id] = feed
    }

    fun deselect(feed: Feed) {
        selectedFeeds.remove(feed.id)
    }

    fun isAllSelected(feeds: List<Feed>): Boolean = feeds.isNotEmpty() && feeds.all { isSelected(it) }

    fun toggleAll(feeds: List<Feed>) {
        if (isAllSelected(feeds)) {
            selectedFeeds.clear()
            return
        }
        feeds.forEach { select(it) }
    }

    fun toList(): List<Feed> = selectedFeeds.values.toList()
}
