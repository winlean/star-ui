package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme

@Composable
internal fun DialogSurface(
    onDismissRequest: () -> Unit,
    properties: DialogProperties,
    modifier: Modifier = Modifier,
    shape: Shape = StarTheme.shapes.card,
    content: @Composable () -> Unit,
) {
    val window = LocalWindowInfo.current
    val page = if (StarTheme.material == StarMaterial.LiquidGlass) LocalGlassLayer.current else null
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        // Compose can host the modal in another scene layer of this window. Never replay
        // a live graphics layer into an unrelated native window.
        val source = if (window === LocalWindowInfo.current) page else null
        val colors = StarTheme.colors
        CompositionLocalProvider(LocalGlassLayer provides source) {
            LayeredSurface(
                modifier = modifier,
                shape = shape,
                color = if (source == null) colors.surface else colors.surface.copy(alpha = colors.glassPanelAlpha),
                contentColor = colors.onSurface,
                overlay = true,
                content = content,
            )
        }
    }
}

@Composable
fun YesNoDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    title: String,
    positive: @Composable () -> Unit,
    negative: @Composable () -> Unit,
    neutral: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    DialogSurface(onDismissRequest, properties) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = StarTheme.spacing.lg,
                vertical = StarTheme.sizes.itemVerticalPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(StarTheme.sizes.itemVerticalPadding),
        ) {
            Text(text = title, color = StarTheme.colors.primary, style = StarTheme.typography.body)
            content()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides StarTheme.colors.primary,
                    LocalTextStyle provides StarTheme.typography.body,
                ) {
                    neutral?.invoke()
                    Spacer(modifier = Modifier.weight(1.0f))
                    negative()
                    positive()
                }
            }
        }
    }
}
