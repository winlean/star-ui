package com.zxhhyj.ui.basic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun AppTabRow(
    modifier: Modifier = Modifier,
    tabs: @Composable () -> Unit
) {
    val outer = modifier.padding(horizontal = StarTheme.spacing.lg, vertical = StarTheme.sizes.itemVerticalPadding)
    if (StarTheme.material == StarMaterial.LiquidGlass) {
        LayeredSurface(outer, StarTheme.shapes.pill) {
            GlassSelectionTrack(Modifier.padding(StarTheme.spacing.xs)) {
                Row(Modifier.selectableGroup()) { tabs() }
            }
        }
    } else Row(outer.selectableGroup()) { tabs() }
}

@Composable
fun AppTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable (ColumnScope.() -> Unit)
) {
    val colors = StarTheme.colors
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val source = remember { MutableInteractionSource() }
    val shape = StarTheme.shapes.pill
    val ink = when {
        !enabled -> colors.onSurfaceDisabled
        glass -> animateColorAsState(colors.glassLabel(selected), tween(180), label = "tabInk").value
        selected -> colors.onPrimary
        else -> colors.onSurface
    }
    val face = if (glass) {
        Modifier.glassSelectionTarget(selected && enabled, shape).clip(shape).glassFeedback(source, enabled)
    } else Modifier.surface(shape, if (selected) colors.primary else Color.Transparent, enabled = enabled)
    Column(
        face.then(modifier).heightIn(min = StarTheme.sizes.tabMinHeight)
            .selectable(selected, source, if (glass) null else LocalIndication.current, enabled, Role.Tab, onClick)
            .padding(horizontal = StarTheme.spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides ink, LocalTextStyle provides StarTheme.typography.caption) { content() }
    }
}
