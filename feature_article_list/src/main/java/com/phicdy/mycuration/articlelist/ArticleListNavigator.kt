package com.phicdy.mycuration.articlelist

/**
 * Screen transitions of the article list: opening an article, sharing it and leaving the screen.
 * The host implements it, so the list itself depends neither on a Context nor on where the host
 * shows the article (browser or detail pane).
 */
internal interface ArticleListNavigator {

    /** Opens [url] in Chrome Custom Tabs. */
    fun openInternalBrowser(url: String)

    /**
     * Opens [url] in the external browser.
     *
     * @param isLargeWindow whether the window is large enough to open the browser next to the app
     */
    fun openExternalBrowser(url: String, isLargeWindow: Boolean)

    /** Shows [article] next to the list. Only requested while two panes are shown. */
    fun openDetailPane(article: SelectedArticle)

    /** Shows the share sheet for [url]. */
    fun share(url: String)

    /** Leaves the article list. */
    fun finish()
}

/**
 * Handles an event of [ArticleListViewModel.interactionEvents]: transitions go to [navigator],
 * scroll requests go to [onScroll] because the list animates them.
 *
 * @param isLargeWindow whether the window is large enough to open the external browser next to
 * the app
 */
internal fun handleInteraction(
    interation: Interation,
    navigator: ArticleListNavigator,
    isLargeWindow: Boolean,
    onScroll: (positionAfterScroll: Int) -> Unit,
) {
    when (interation) {
        is Interation.Scroll -> onScroll(interation.positionAfterScroll)
        is Interation.OpenInternalWebBrowser -> navigator.openInternalBrowser(interation.url)
        is Interation.OpenExternalWebBrowser -> navigator.openExternalBrowser(interation.url, isLargeWindow)
        is Interation.OpenDetailPane -> navigator.openDetailPane(interation.article)
        is Interation.Share -> navigator.share(interation.url)
        Interation.Finish -> navigator.finish()
    }
}
