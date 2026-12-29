package com.phicdy.mycuration.feature.util

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

/** Message in the center of the screen, shown instead of an empty list. */
@Composable
fun EmptyMessage(text: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = MaterialTheme.colors.onBackground,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/** Item of the menu of [LongPressMenuBox]. */
class LongPressMenuItem(val text: String, val onClick: () -> Unit)

/** Row that opens a menu when it is long pressed. */
@Composable
fun LongPressMenuBox(
    menuItems: List<LongPressMenuItem>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    var isMenuShown by remember { mutableStateOf(false) }
    Box(modifier = modifier.combinedClickable(onClick = onClick, onLongClick = { isMenuShown = true })) {
        content()
        DropdownMenu(expanded = isMenuShown, onDismissRequest = { isMenuShown = false }) {
            menuItems.forEach { item ->
                DropdownMenuItem(
                    onClick = {
                        isMenuShown = false
                        item.onClick()
                    },
                ) { Text(item.text) }
            }
        }
    }
}
