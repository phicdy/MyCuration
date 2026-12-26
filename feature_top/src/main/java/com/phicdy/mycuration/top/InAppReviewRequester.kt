package com.phicdy.mycuration.top

import android.app.Activity
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.CancellationException
import timber.log.Timber
import javax.inject.Inject

/**
 * Requests the Google Play In-App Review flow.
 * Failures are only logged because the review flow must not change the app flow.
 */
class InAppReviewRequester @Inject constructor() {
    suspend fun requestReview(activity: Activity) {
        val manager = ReviewManagerFactory.create(activity)
        try {
            val reviewInfo = manager.requestReview()
            manager.launchReview(activity, reviewInfo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w(e, "Failed to launch the in-app review flow")
        }
    }
}
