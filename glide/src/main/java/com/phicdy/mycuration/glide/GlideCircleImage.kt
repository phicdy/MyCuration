package com.phicdy.mycuration.glide

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition

/**
 * Image loaded by Glide and cropped to a circle.
 *
 * @param url null to show only [placeholder]
 * @param placeholder shown while the image is loading and when it cannot be loaded
 */
@Composable
fun GlideCircleImage(
    url: String?,
    @DrawableRes placeholder: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var bitmap: Bitmap? by remember(url) { mutableStateOf(null) }
    DisposableEffect(context, url) {
        if (url == null) return@DisposableEffect onDispose {}
        val target = object : CustomTarget<Bitmap>() {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                bitmap = resource
            }

            // Glide reuses the bitmap after this, so it must not be drawn anymore
            override fun onLoadCleared(placeholder: Drawable?) {
                bitmap = null
            }
        }
        // The activity may already be destroyed on dispose, so do not depend on its lifecycle
        val requestManager = Glide.with(context.applicationContext)
        requestManager.asBitmap().load(url).circleCrop().into(target)
        onDispose { requestManager.clear(target) }
    }
    val painter = bitmap?.let { BitmapPainter(it.asImageBitmap()) } ?: painterResource(placeholder)
    Image(painter = painter, contentDescription = contentDescription, modifier = modifier)
}
