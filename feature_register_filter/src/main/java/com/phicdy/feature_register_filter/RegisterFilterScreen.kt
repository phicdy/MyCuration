package com.phicdy.feature_register_filter

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ContentAlpha
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phicdy.mycuration.entity.Feed
import com.phicdy.mycuration.feature.util.BackScaffold
import com.phicdy.mycuration.feature.util.TOOLBAR_ICON_ALPHA
import com.phicdy.mycuration.feature.util.ToolbarAction
import com.phicdy.mycuration.resource.MyCurationTheme

@Composable
internal fun RegisterFilterScreen(
    title: TextFieldState,
    keyword: TextFieldState,
    url: TextFieldState,
    targetFeeds: List<Feed>,
    onNavigateUp: () -> Unit,
    onSaveClick: () -> Unit,
    onTargetRssClick: () -> Unit,
) {
    BackScaffold(
        title = stringResource(R.string.add_filter),
        onNavigateUp = onNavigateUp,
        actions = { ToolbarAction(R.drawable.ic_add, stringResource(R.string.add_filter), onSaveClick) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
            FilterTextField(title, stringResource(R.string.filter_name), R.drawable.ic_filter)
            FilterTextField(
                state = keyword,
                label = stringResource(R.string.keyword),
                icon = R.drawable.ic_description,
                helperText = stringResource(R.string.keyword_description),
            )
            FilterTextField(
                state = url,
                label = stringResource(R.string.article_url),
                icon = R.drawable.ic_web,
                helperText = stringResource(R.string.article_url_description),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            )
            TargetRss(
                text = when (targetFeeds.size) {
                    0 -> stringResource(R.string.target_rss)
                    1 -> targetFeeds.first().title
                    else -> stringResource(R.string.multiple_target_rss)
                },
                isHint = targetFeeds.isEmpty(),
                onClick = onTargetRssClick,
            )
        }
    }
}

@Composable
private fun FilterTextField(
    state: TextFieldState,
    label: String,
    @DrawableRes icon: Int,
    helperText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
) {
    OutlinedTextField(
        state = state,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        label = { Text(label) },
        leadingIcon = { FieldIcon(icon) },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = keyboardOptions,
        colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = MaterialTheme.colors.primary,
            focusedLabelColor = MaterialTheme.colors.primary,
            cursorColor = MaterialTheme.colors.primary,
        ),
    )
    if (helperText != null) {
        Text(
            text = helperText,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 16.dp),
            color = MaterialTheme.colors.onBackground.copy(alpha = ContentAlpha.medium),
            style = MaterialTheme.typography.caption,
        )
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun TargetRss(text: String, isHint: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colors.background,
        border = BorderStroke(1.dp, colorResource(R.color.stroke_text_input_edit_text)),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FieldIcon(R.drawable.ic_rss_black)
            Text(
                text = text,
                modifier = Modifier.padding(start = 12.dp),
                color = colorResource(if (isHint) R.color.text_hint_text_input_edit_text else R.color.text_primary),
                fontSize = 16.sp,
            )
        }
    }
}

@Composable
private fun FieldIcon(@DrawableRes icon: Int) {
    Image(painter = painterResource(icon), contentDescription = null, alpha = TOOLBAR_ICON_ALPHA)
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RegisterFilterScreenPreview() {
    MyCurationTheme {
        RegisterFilterScreen(
            title = TextFieldState("PR"),
            keyword = TextFieldState(),
            url = TextFieldState(),
            targetFeeds = emptyList(),
            onNavigateUp = {},
            onSaveClick = {},
            onTargetRssClick = {},
        )
    }
}
