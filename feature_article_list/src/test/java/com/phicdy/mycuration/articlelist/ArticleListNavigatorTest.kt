package com.phicdy.mycuration.articlelist

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class ArticleListNavigatorTest {

    private val navigator = RecordingNavigator()
    private val scrolledPositions = mutableListOf<Int>()

    @Test
    fun `internal browser event opens the internal browser`() {
        handle(Interation.OpenInternalWebBrowser("https://example.com"))
        assertThat(navigator.calls).containsExactly("internal:https://example.com")
    }

    @Test
    fun `external browser event opens the external browser with the window size`() {
        handle(Interation.OpenExternalWebBrowser("https://example.com"), isLargeWindow = true)
        handle(Interation.OpenExternalWebBrowser("https://example.org"), isLargeWindow = false)
        assertThat(navigator.calls).containsExactly(
            "external:https://example.com:true",
            "external:https://example.org:false",
        )
    }

    @Test
    fun `detail pane event opens the article next to the list`() {
        val article = SelectedArticle(id = 1, title = "title", url = "https://example.com")
        handle(Interation.OpenDetailPane(article))
        assertThat(navigator.calls).containsExactly("detail:1")
    }

    @Test
    fun `share event shows the share sheet`() {
        handle(Interation.Share("https://example.com"))
        assertThat(navigator.calls).containsExactly("share:https://example.com")
    }

    @Test
    fun `finish event finishes the screen`() {
        handle(Interation.Finish)
        assertThat(navigator.calls).containsExactly("finish")
    }

    @Test
    fun `scroll event is passed to the list instead of the navigator`() {
        handle(Interation.Scroll(positionAfterScroll = 5))
        assertThat(scrolledPositions).containsExactly(5)
        assertThat(navigator.calls).isEmpty()
    }

    private fun handle(interation: Interation, isLargeWindow: Boolean = false) {
        handleInteraction(
            interation = interation,
            navigator = navigator,
            isLargeWindow = isLargeWindow,
            onScroll = { position -> scrolledPositions.add(position) },
        )
    }

    private class RecordingNavigator : ArticleListNavigator {
        val calls = mutableListOf<String>()

        override fun openInternalBrowser(url: String) {
            calls.add("internal:$url")
        }

        override fun openExternalBrowser(url: String, isLargeWindow: Boolean) {
            calls.add("external:$url:$isLargeWindow")
        }

        override fun openDetailPane(article: SelectedArticle) {
            calls.add("detail:${article.id}")
        }

        override fun share(url: String) {
            calls.add("share:$url")
        }

        override fun finish() {
            calls.add("finish")
        }
    }
}
