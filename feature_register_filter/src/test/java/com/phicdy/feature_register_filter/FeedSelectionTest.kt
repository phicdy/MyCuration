package com.phicdy.feature_register_filter

import com.phicdy.mycuration.entity.Feed
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class FeedSelectionTest {

    private val feed1 = Feed(1, "feed1", "", Feed.DEDAULT_ICON_PATH, "", 0, "")
    private val feed2 = Feed(2, "feed2", "", Feed.DEDAULT_ICON_PATH, "", 0, "")
    private val allFeeds = listOf(feed1, feed2)

    @Test
    fun `when some feeds are not selected then not all selected`() {
        val selection = FeedSelection(listOf(feed1))
        assertThat(selection.isAllSelected(allFeeds)).isFalse()
    }

    @Test
    fun `when every feed is selected then all selected`() {
        val selection = FeedSelection(allFeeds)
        assertThat(selection.isAllSelected(allFeeds)).isTrue()
    }

    @Test
    fun `when there is no feed then not all selected`() {
        val selection = FeedSelection(emptyList())
        assertThat(selection.isAllSelected(emptyList())).isFalse()
    }

    @Test
    fun `when toggle all with partial selection then every feed is selected`() {
        val selection = FeedSelection(listOf(feed1))
        selection.toggleAll(allFeeds)
        assertThat(selection.toList()).containsExactly(feed1, feed2)
    }

    @Test
    fun `when toggle all with full selection then every feed is deselected`() {
        val selection = FeedSelection(allFeeds)
        selection.toggleAll(allFeeds)
        assertThat(selection.toList()).isEmpty()
    }

    @Test
    fun `when select same feed twice then it is stored once`() {
        val selection = FeedSelection(emptyList())
        selection.select(feed1)
        selection.select(feed1)
        assertThat(selection.toList()).containsExactly(feed1)
    }

    @Test
    fun `when deselect feed then it is not selected`() {
        val selection = FeedSelection(allFeeds)
        selection.deselect(feed1)
        assertThat(selection.isSelected(feed1)).isFalse()
        assertThat(selection.toList()).containsExactly(feed2)
    }
}
