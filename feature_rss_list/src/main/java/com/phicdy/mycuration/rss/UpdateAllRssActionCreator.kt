package com.phicdy.mycuration.rss

import com.phicdy.mycuration.core.ActionCreator
import com.phicdy.mycuration.core.Dispatcher
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.data.repository.RssRepository
import com.phicdy.mycuration.domain.task.NetworkTaskManager
import com.phicdy.mycuration.entity.Feed
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import timber.log.Timber
import javax.inject.Inject

class UpdateAllRssActionCreator @Inject constructor(
    private val dispatcher: Dispatcher,
    private val networkTaskManager: NetworkTaskManager,
    private val preferenceHelper: PreferenceHelper,
    private val rssRepository: RssRepository
) : ActionCreator {

    override suspend fun run() {
        try {
            dispatcher.dispatch(RssListUpdateAction(RssListUpdateState.Started))
            // Saved at the start too, so that the update on launch doesn't run twice at the same time
            preferenceHelper.lastUpdateDate = System.currentTimeMillis()
            Timber.d("start update rss")
            val now = System.currentTimeMillis()
            val rssList = rssRepository.getAllFeeds()
            coroutineScope {
                val deferred = rssList.map { rss ->
                    async { networkTaskManager.updateFeed(rss) }
                }
                val result: List<Feed> = deferred.awaitAll()
                // Shown as the last update time, so save the time when the update finished
                preferenceHelper.lastUpdateDate = System.currentTimeMillis()
                dispatcher.dispatch(RssListUpdateAction(RssListUpdateState.Finished(result)))
                val time = System.currentTimeMillis() - now
                Timber.d("fnish update rss, time: $time millisec")
            }
        } catch (e: Exception) {
            dispatcher.dispatch(RssListUpdateAction(RssListUpdateState.Failed))
            Timber.d("fnish update rss, error")
        }
    }
}