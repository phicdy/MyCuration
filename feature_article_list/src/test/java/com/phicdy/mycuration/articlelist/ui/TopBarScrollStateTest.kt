package com.phicdy.mycuration.articlelist.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Test

class TopBarScrollStateTest {

    private fun state(hiddenFraction: Float = 0f): TopBarScrollState =
        TopBarScrollState(hiddenFraction).apply { barHeight = 100f }

    /** Returns the consumed vertical scroll. */
    private fun TopBarScrollState.scroll(deltaY: Float): Float =
        nestedScrollConnection.onPreScroll(Offset(x = 0f, y = deltaY), NestedScrollSource.UserInput).y

    @Test
    fun `scrolling down hides the bar and consumes the scroll`() {
        val state = state()
        assertThat(state.scroll(-30f)).isCloseTo(-30f, within(0.001f))
        assertThat(state.hiddenFraction).isCloseTo(0.3f, within(0.001f))
    }

    @Test
    fun `scrolling down consumes only the rest of the bar height`() {
        val state = state(hiddenFraction = 0.8f)
        assertThat(state.scroll(-50f)).isCloseTo(-20f, within(0.001f))
        assertThat(state.hiddenFraction).isEqualTo(1f)
    }

    @Test
    fun `scrolling down a hidden bar leaves the scroll to the list`() {
        val state = state(hiddenFraction = 1f)
        assertThat(state.scroll(-50f)).isZero()
    }

    @Test
    fun `scrolling up shows the bar wherever the list is`() {
        val state = state(hiddenFraction = 1f)
        assertThat(state.scroll(40f)).isCloseTo(40f, within(0.001f))
        assertThat(state.hiddenFraction).isCloseTo(0.6f, within(0.001f))
    }

    @Test
    fun `nothing is consumed before the bar is measured`() {
        val state = TopBarScrollState(initialHiddenFraction = 0f)
        assertThat(state.scroll(-30f)).isZero()
    }

    @Test
    fun `scrolling does nothing while disabled`() {
        val state = state().apply { isEnabled = false }
        assertThat(state.scroll(-30f)).isZero()
        assertThat(state.hiddenFraction).isZero()
    }

    @Test
    fun `show makes the bar fully visible`() {
        val state = state(hiddenFraction = 0.7f)
        state.show()
        assertThat(state.hiddenFraction).isEqualTo(0f)
    }
}
