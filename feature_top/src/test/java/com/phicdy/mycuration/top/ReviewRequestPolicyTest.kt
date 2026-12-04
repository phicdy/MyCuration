package com.phicdy.mycuration.top

import com.phicdy.mycuration.data.preference.PreferenceHelper
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class ReviewRequestPolicyTest {

    private fun helper(reviewCount: Int): PreferenceHelper = mock {
        on { getReviewCount() } doReturn reviewCount
    }

    @Test
    fun `when the count remains then decrease it and do not request review`() {
        val helper = helper(reviewCount = 2)
        val shouldRequest = ReviewRequestPolicy(helper).countAndCheckShouldRequest()
        assertThat(shouldRequest).isFalse()
        verify(helper).decreaseReviewCount()
        verify(helper, never()).resetReviewCount()
    }

    @Test
    fun `when the count reaches zero then reset it and request review`() {
        val helper = helper(reviewCount = 1)
        val shouldRequest = ReviewRequestPolicy(helper).countAndCheckShouldRequest()
        assertThat(shouldRequest).isTrue()
        verify(helper).resetReviewCount()
        verify(helper, never()).decreaseReviewCount()
    }

    @Test
    fun `when the stored count is already below zero then reset it and request review`() {
        val helper = helper(reviewCount = -1)
        val shouldRequest = ReviewRequestPolicy(helper).countAndCheckShouldRequest()
        assertThat(shouldRequest).isTrue()
        verify(helper).resetReviewCount()
    }
}
