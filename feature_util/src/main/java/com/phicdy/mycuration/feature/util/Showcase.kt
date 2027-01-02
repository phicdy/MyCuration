package com.phicdy.mycuration.feature.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Tutorial over the whole screen: darkens everything except the circle around [target], and
 * explains it with [text]. The screen below gets no touches.
 *
 * @param target bounds of the highlighted component in the root, as from `boundsInRoot()`
 */
@Composable
fun Showcase(target: Rect, text: String, buttonText: String, onDismiss: () -> Unit) {
    var height by remember { mutableIntStateOf(0) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { height = it.height },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                // Keep touches from the screen below
                .pointerInput(Unit) {}
                // BlendMode.Clear has to clear only this layer
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            drawRect(SCRIM_COLOR)
            drawCircle(
                color = Color.Transparent,
                radius = target.maxDimension / 2 + 8.dp.toPx(),
                center = target.center,
                blendMode = BlendMode.Clear,
            )
        }
        // Put the text in the half of the screen without the target
        val isTargetInUpperHalf = target.center.y < height / 2
        Column(
            modifier = Modifier
                .align(if (isTargetInUpperHalf) Alignment.BottomCenter else Alignment.TopCenter)
                .fillMaxWidth()
                .fillMaxHeight(fraction = 0.5f)
                .safeDrawingPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(text = text, color = Color.White, fontSize = 18.sp)
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.padding(top = 16.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
            ) { Text(text = buttonText, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

private val SCRIM_COLOR = Color(0xdd000000)
