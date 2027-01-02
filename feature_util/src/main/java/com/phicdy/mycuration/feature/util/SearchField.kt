package com.phicdy.mycuration.feature.util

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.ContentAlpha
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.input.ImeAction

/** Text field to type a search query in the top app bar. */
@Composable
fun SearchField(
    queryState: TextFieldState,
    hint: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The former SearchView used colorPrimary for the text and the hint
    val textColor = colorResource(R.color.primary)
    BasicTextField(
        state = queryState,
        modifier = modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.body1.copy(color = textColor),
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(textColor),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { onSubmit() },
        decorator = TextFieldDecorator { innerTextField ->
            Box {
                if (queryState.text.isEmpty()) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.body1,
                        color = textColor.copy(alpha = ContentAlpha.medium),
                    )
                }
                innerTextField()
            }
        },
    )
}
