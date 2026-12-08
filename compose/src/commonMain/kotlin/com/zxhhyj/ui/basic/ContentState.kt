// Modified from Star Music for Star UI: supply localized copy and icon/action slots at the call site.
package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun LoadingContent(modifier: Modifier = Modifier.fillMaxSize()) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorContent(
    title: String,
    modifier: Modifier = Modifier.fillMaxSize(),
    message: String? = null,
    icon: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    StatusContent(title, modifier, message, icon, action, StarTheme.sizes.emptyIcon, StarTheme.colors.onSurface)
}

@Composable
fun EmptyContent(
    title: String,
    modifier: Modifier = Modifier.fillMaxSize(),
    message: String? = null,
    icon: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    StatusContent(title, modifier, message, icon, action, StarTheme.sizes.emptyBadge, StarTheme.colors.onSurfaceDisabled)
}

@Composable
private fun StatusContent(
    title: String,
    modifier: Modifier,
    message: String?,
    icon: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    iconSize: Dp,
    titleColor: Color,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(horizontal = StarTheme.spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md),
        ) {
            if (icon != null) {
                Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides StarTheme.colors.onSurfaceDisabled) { icon() }
                }
            }
            Text(
                text = title,
                color = titleColor,
                style = StarTheme.typography.emptyTitleStrong,
                textAlign = TextAlign.Center,
            )
            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    color = StarTheme.colors.onSurfaceVariant,
                    style = StarTheme.typography.caption,
                    textAlign = TextAlign.Center,
                )
            }
            action?.invoke()
        }
    }
}
