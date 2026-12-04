package com.phicdy.mycuration.domain.task

import com.phicdy.mycuration.entity.Article

/**
 * Convert fetched articles of a feed to articles that should be stored.
 *
 * Articles whose URL is already stored (in any feed) and articles whose URL appears
 * more than once in the fetched list are skipped, so the same URL is stored only once.
 */
internal fun List<Article>.toNewArticles(storedUrls: Collection<String>, feedId: Int): List<Article> {
    val storedUrlSet = storedUrls.toSet()
    return filter { it.url !in storedUrlSet }
        .distinctBy { it.url }
        .map { it.copy(feedId = feedId) }
}
