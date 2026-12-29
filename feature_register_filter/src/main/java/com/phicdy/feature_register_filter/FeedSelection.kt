package com.phicdy.feature_register_filter

import com.phicdy.mycuration.entity.Feed

/** Immutable set of the selected feeds, identified by their ID. */
class FeedSelection private constructor(private val selectedFeeds: Map<Int, Feed>) {

    constructor(selected: List<Feed>) : this(selected.associateBy { it.id })

    fun isSelected(feed: Feed): Boolean = feed.id in selectedFeeds

    fun toggle(feed: Feed): FeedSelection =
        FeedSelection(if (isSelected(feed)) selectedFeeds - feed.id else selectedFeeds + (feed.id to feed))

    fun isAllSelected(feeds: List<Feed>): Boolean = feeds.isNotEmpty() && feeds.all { isSelected(it) }

    fun toggleAll(feeds: List<Feed>): FeedSelection =
        FeedSelection(if (isAllSelected(feeds)) emptyMap() else selectedFeeds + feeds.associateBy { it.id })

    fun toList(): List<Feed> = selectedFeeds.values.toList()
}
