package com.phicdy.mycuration.articlelist

import android.app.Activity
import android.app.PendingIntent
import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.phicdy.mycuration.articlelist.util.bitmapFrom
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.tracker.TrackerHelper

/**
 * Opens the destinations outside of the article list screens (browsers, the share sheet and the
 * search result) from [activity] and tracks the taps that lead there. The composables only report
 * what was requested, and the activities decide to call this class.
 */
internal class ArticleListNavigator(private val activity: Activity) {

    /** Opens [url] in Chrome Custom Tabs. Calls [onError] if Chrome is not available. */
    fun openInternalBrowser(url: String, onError: () -> Unit) {
        TrackerHelper.sendButtonEvent(activity.getString(R.string.tap_article_internal))
        val pendingIntent = PendingIntent.getActivity(activity, 0, shareIntent(url), PendingIntent.FLAG_IMMUTABLE)
        val icon = bitmapFrom(activity, R.drawable.ic_share) ?: return
        try {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setToolbarColor(ContextCompat.getColor(activity, R.color.background_toolbar))
                .setActionButton(icon, activity.getString(R.string.share), pendingIntent)
                .build()
            customTabsIntent.intent.setPackage(CHROME_PACKAGE_NAME)
            customTabsIntent.launchUrl(activity, url.toUri())
        } catch (e: ActivityNotFoundException) {
            onError()
        }
    }

    /** Opens [url] in the external browser, next to the app if the setting and the window allow it. */
    fun openExternalBrowser(url: String, isLargeWindow: Boolean) {
        TrackerHelper.sendButtonEvent(activity.getString(R.string.tap_article_external))
        val uri = url.toUri()
        val launch = externalBrowserLaunch(
            // Read on every tap so that a change in the settings takes effect right away
            isOpenAdjacentEnabled = PreferenceHelper.isOpenExternalBrowserAdjacent,
            isLargeWindow = isLargeWindow,
        )
        try {
            activity.startActivity(launch.toIntent(uri))
        } catch (e: ActivityNotFoundException) {
            if (launch == defaultBrowserLaunch) throw e
            // Chrome is not installed or is disabled
            activity.startActivity(defaultBrowserLaunch.toIntent(uri))
        }
    }

    /** Opens [url] in the default browser, regardless of the adjacent window setting. */
    fun openDefaultBrowser(url: String) {
        TrackerHelper.sendButtonEvent(activity.getString(R.string.tap_article_external))
        activity.startActivity(defaultBrowserLaunch.toIntent(url.toUri()))
    }

    fun share(url: String) {
        TrackerHelper.sendButtonEvent(activity.getString(R.string.share_article))
        activity.startActivity(shareIntent(url))
    }

    fun openSearchResult(query: String) {
        val intent = Intent(activity, ArticleSearchResultActivity::class.java)
            .setAction(Intent.ACTION_SEARCH)
            .putExtra(SearchManager.QUERY, query)
        activity.startActivity(intent)
    }

    private fun shareIntent(url: String): Intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, url)
}
