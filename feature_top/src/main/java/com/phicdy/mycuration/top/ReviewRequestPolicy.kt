package com.phicdy.mycuration.top

import com.phicdy.mycuration.data.preference.PreferenceHelper
import javax.inject.Inject

/**
 * Decides when to ask Google Play for the in-app review flow.
 *
 * The stored review count is decreased every time the user comes back to the top screen.
 * When it reaches zero, the count is reset and the review flow should be requested.
 * Google Play applies its own quota, so the flow may still not be shown.
 */
class ReviewRequestPolicy @Inject constructor(
    private val helper: PreferenceHelper
) {
    fun countAndCheckShouldRequest(): Boolean {
        if (helper.getReviewCount() > 1) {
            helper.decreaseReviewCount()
            return false
        }
        helper.resetReviewCount()
        return true
    }
}
