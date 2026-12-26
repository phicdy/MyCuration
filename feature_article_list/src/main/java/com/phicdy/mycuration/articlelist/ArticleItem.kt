package com.phicdy.mycuration.articlelist

import com.phicdy.mycuration.entity.FavoritableArticle

sealed class ArticleItem {
    data class Content(val value: FavoritableArticle) : ArticleItem()
    object Advertisement : ArticleItem()
}
