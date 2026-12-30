package com.phicdy.mycuration.feature.util

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow

/** Alpha of the toolbar and FAB icons. Compose ignores android:alpha on the root of a <vector>. */
const val TOOLBAR_ICON_ALPHA: Float = 0.6f

/**
 * Edge-to-edge screen frame with a title and the back arrow. The padding given to [content] keeps
 * it clear of the app bar, the system bars and the keyboard.
 */
@Composable
fun BackScaffold(
    title: String,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            BackTopAppBar(
                title = { TopAppBarTitle(title) },
                onNavigateUp = onNavigateUp,
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                actions = actions,
            )
        },
        content = content,
    )
}

/** Top app bar with the back arrow in the toolbar colors. */
@Composable
fun BackTopAppBar(
    title: @Composable () -> Unit,
    onNavigateUp: () -> Unit,
    windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = title,
        windowInsets = windowInsets,
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.navigate_up),
                )
            }
        },
        actions = actions,
        backgroundColor = colorResource(R.color.background_toolbar),
        contentColor = colorResource(R.color.text_primary),
    )
}

@Composable
fun TopAppBarTitle(text: String) {
    Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
fun ToolbarAction(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick) {
        Image(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            alpha = TOOLBAR_ICON_ALPHA,
        )
    }
}
