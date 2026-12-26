package com.phicdy.mycuration.articlelist.ui

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * How much of the top app bar is hidden, for the "enter always" behavior: the bar hides while
 * the list is scrolled down and comes back as soon as the list is scrolled up, wherever the list
 * is. Apply [nestedScrollConnection] to a parent of the list and [hideOnScroll] to the bar.
 */
@Stable
internal class TopBarScrollState(initialHiddenFraction: Float) {
    /** From 0 when the bar is fully shown to 1 when it is fully hidden. */
    var hiddenFraction: Float by mutableFloatStateOf(initialHiddenFraction)
        private set

    /** Whether scrolling hides the bar. The bar stays where it is while this is false. */
    var isEnabled: Boolean by mutableStateOf(true)

    /** Full height of the bar in pixels, updated when the bar is measured. */
    var barHeight: Float = 0f

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        // The bar takes the scroll before the list, so the content follows the finger
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (!isEnabled || barHeight == 0f) return Offset.Zero
            val previous = hiddenFraction
            hiddenFraction = (previous - available.y / barHeight).coerceIn(0f, 1f)
            return Offset(x = 0f, y = (previous - hiddenFraction) * barHeight)
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            if (isEnabled) settle()
            return Velocity.Zero
        }
    }

    fun show() {
        hiddenFraction = 0f
    }

    /** Fully shows or hides a partially hidden bar, whichever is closer. */
    suspend fun settle() {
        if (hiddenFraction == 0f || hiddenFraction == 1f) return
        val target = if (hiddenFraction < 0.5f) 0f else 1f
        animate(initialValue = hiddenFraction, targetValue = target) { value, _ -> hiddenFraction = value }
    }

    companion object {
        val Saver: Saver<TopBarScrollState, Float> = Saver(
            save = { it.hiddenFraction },
            restore = { TopBarScrollState(initialHiddenFraction = it) },
        )
    }
}

@Composable
internal fun rememberTopBarScrollState(hiddenFraction: Float = 0f): TopBarScrollState =
    rememberSaveable(saver = TopBarScrollState.Saver) { TopBarScrollState(hiddenFraction) }

/**
 * Lays out the bar with its hidden part cut off at the top, so that the content below moves up
 * with it and the hidden part is not drawn behind the status bar. The elevation shadow below the
 * bar is kept while the bar is visible.
 */
internal fun Modifier.hideOnScroll(state: TopBarScrollState): Modifier = this
    .drawWithContent {
        val shadowSpace = SHADOW_SPACE.toPx()
        clipRect(
            left = -shadowSpace,
            top = 0f,
            right = size.width + shadowSpace,
            bottom = size.height + shadowSpace * (1f - state.hiddenFraction),
        ) {
            this@drawWithContent.drawContent()
        }
    }
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        state.barHeight = placeable.height.toFloat()
        val visibleHeight = (placeable.height * (1f - state.hiddenFraction)).roundToInt()
        layout(placeable.width, visibleHeight) {
            placeable.place(x = 0, y = visibleHeight - placeable.height)
        }
    }

// Room for the elevation shadow of the top app bar
private val SHADOW_SPACE: Dp = 16.dp
