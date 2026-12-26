package com.phicdy.mycuration.articlelist

import android.app.Activity
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import com.phicdy.mycuration.articlelist.util.bitmapFrom
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.tracker.TrackerHelper

/**
 * [ArticleListNavigator] that starts the browser and the share sheet from [activity] and finishes
 * it. Also sends the related tracker events.
 *
 * @param onInternalBrowserError shows that the internal browser (Chrome Custom Tabs) could not be
 * opened
 * @param onOpenDetailPane shows the article next to the list; hosts without a detail pane can
 * leave it as is because it is only requested while two panes are shown
 */
internal class ActivityArticleListNavigator(
    private val activity: Activity,
    private val onInternalBrowserError: () -> Unit,
    private val onOpenDetailPane: (SelectedArticle) -> Unit = {},
) : ArticleListNavigator {

    override fun openInternalBrowser(url: String) {
        TrackerHelper.sendButtonEvent(activity.getString(R.string.tap_article_internal))
        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, url)
        val pendingIntent = PendingIntent.getActivity(activity, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val icon = bitmapFrom(activity, R.drawable.ic_share) ?: return
        try {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setToolbarColor(ContextCompat.getColor(activity, R.color.background_toolbar))
                .setActionButton(icon, activity.getString(R.string.share), pendingIntent)
                .build()
            customTabsIntent.intent.setPackage(CHROME_PACKAGE_NAME)
            customTabsIntent.launchUrl(activity, Uri.parse(url))
        } catch (e: ActivityNotFoundException) {
            onInternalBrowserError()
        }
    }

    override fun openExternalBrowser(url: String, isLargeWindow: Boolean) {
        TrackerHelper.sendButtonEvent(activity.getString(R.string.tap_article_external))
        val uri = Uri.parse(url)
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

    override fun openDetailPane(article: SelectedArticle): Unit = onOpenDetailPane(article)

    override fun share(url: String) {
        TrackerHelper.sendButtonEvent(activity.getString(R.string.share_article))
        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, url)
        activity.startActivity(intent)
    }

    override fun finish(): Unit = activity.finish()
}
