@file:Suppress("UNUSED")

package com.zxhhyj.ui.basic.item

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.basic.glassFeedback
import com.zxhhyj.ui.basic.secondaryContentColor
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme

internal val DefaultMinHeight = 24.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Item(
    icon: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit,
    subText: @Composable () -> Unit,
    actions: @Composable () -> Unit = {},
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val source = remember { MutableInteractionSource() }
    val indication = if (glass) null else LocalIndication.current
    val clickModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = source,
            indication = indication,
            enabled = enabled,
            onClick = onClick,
            onLongClick = onLongClick,
        )
    } else {
        Modifier.clickable(interactionSource = source, indication = indication, enabled = enabled, onClick = onClick)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(clickModifier)
            .glassFeedback(source, enabled)
            .padding(
                horizontal = StarTheme.spacing.lg,
                vertical = StarTheme.sizes.itemVerticalPadding
            )
            .heightIn(min = DefaultMinHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides secondaryContentColor(enabled, accent = true)) {
            icon?.let {
                it()
                Spacer(modifier = Modifier.width(StarTheme.sizes.itemVerticalPadding))
            }
        }
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1.0f)
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides StarTheme.typography.body,
                LocalContentColor provides if (enabled) StarTheme.colors.onSurface else StarTheme.colors.onSurfaceDisabled
            ) {
                text()
            }
            CompositionLocalProvider(
                LocalTextStyle provides StarTheme.typography.caption,
                LocalContentColor provides secondaryContentColor(enabled)
            ) {
                subText()
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg / 2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            actions()
        }
    }
}
