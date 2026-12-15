// Modified from Star Music for Star UI: supply localized copy and icon/action slots at the call site.
package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun LoadingContent(modifier: Modifier = Modifier.fillMaxSize()) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (StarTheme.material == StarMaterial.LiquidGlass) {
            Card(shape = CircleShape) {
                Box(Modifier.padding(StarTheme.spacing.md)) { CircularProgressIndicator() }
            }
        } else CircularProgressIndicator()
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
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val colors = StarTheme.colors
    val body: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(horizontal = StarTheme.spacing.xxl, vertical = if (glass) StarTheme.spacing.lg else 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md),
        ) {
            if (icon != null) {
                Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides if (glass) colors.glassLabel() else colors.onSurfaceDisabled) { icon() }
                }
            }
            Text(
                text = title,
                color = if (glass) colors.onSurface else titleColor,
                style = StarTheme.typography.emptyTitleStrong,
                textAlign = TextAlign.Center,
            )
            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    color = if (glass) colors.glassLabel() else colors.onSurfaceVariant,
                    style = StarTheme.typography.caption,
                    textAlign = TextAlign.Center,
                )
            }
            action?.invoke()
        }
    }
    // Frost the compact message, not its caller's (often full-screen) alignment box.
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (glass) Card(shape = StarTheme.shapes.input, content = body) else body()
    }
}
