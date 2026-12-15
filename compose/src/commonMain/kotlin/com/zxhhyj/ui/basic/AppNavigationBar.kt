package com.zxhhyj.ui.basic

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.LocalContentAlpha
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarSizes
import com.zxhhyj.ui.theme.StarTheme

/** 横向导航栏 / Horizontal navigation bar. */
@Composable
fun HorizontalNavigationBar(
    modifier: Modifier = Modifier,
    backgroundColor: Color = StarTheme.colors.surface,
    contentColor: Color = StarTheme.colors.primary,
    content: @Composable RowScope.() -> Unit,
) {
    LayeredSurface(
        color = backgroundColor,
        shape = if (StarTheme.material == StarMaterial.LiquidGlass) StarTheme.shapes.pill else RectangleShape,
        contentColor = contentColor,
        elevation = 0.dp,
        modifier = modifier,
    ) {
        GlassSelectionTrack {
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween, content = content)
        }
    }
}

/** 纵向导航栏 / Vertical navigation bar. */
@Composable
fun VerticalNavigationBar(
    modifier: Modifier = Modifier,
    backgroundColor: Color = StarTheme.colors.surface,
    contentColor: Color = StarTheme.colors.primary,
    content: @Composable ColumnScope.() -> Unit,
) {
    LayeredSurface(
        color = backgroundColor,
        shape = if (StarTheme.material == StarMaterial.LiquidGlass) StarTheme.shapes.navigationRailItem else RectangleShape,
        contentColor = contentColor,
        elevation = 0.dp,
        modifier = modifier,
    ) {
        GlassSelectionTrack {
            Column(Modifier.fillMaxHeight().selectableGroup(), content = content)
        }
    }
}

/** 横向导航项 / Horizontal navigation item. */
@Composable
fun RowScope.NavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    selectedContentColor: Color = LocalContentColor.current,
    unselectedContentColor: Color = defaultInactiveColor(enabled),
) {
    BaseNavigationItem(
        selected,
        onClick,
        icon,
        modifier
            .heightIn(min = NavigationLength)
            .weight(1.0f),
        enabled,
        label,
        interactionSource,
        selectedContentColor,
        unselectedContentColor,
    )
}

/** 纵向导航项 / Vertical navigation item. */
@Composable
fun ColumnScope.NavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    selectedContentColor: Color = LocalContentColor.current,
    unselectedContentColor: Color = defaultInactiveColor(enabled),
) {
    BaseNavigationItem(
        selected,
        onClick,
        icon,
        modifier
            .sizeIn(minWidth = NavigationLength, minHeight = NavigationLength),
        enabled,
        label,
        interactionSource,
        selectedContentColor,
        unselectedContentColor,
    )
}

@Composable
private fun defaultInactiveColor(enabled: Boolean) = if (enabled && StarTheme.material == StarMaterial.LiquidGlass) {
    StarTheme.colors.glassLabel()
} else StarTheme.colors.onSurfaceDisabled

@Composable
private fun BaseNavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    label: @Composable (() -> Unit)?,
    interactionSource: MutableInteractionSource,
    selectedContentColor: Color,
    unselectedContentColor: Color,
) {
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    NavigationTransition(
        selectedContentColor,
        unselectedContentColor,
        selected && (!glass || enabled),
    ) {
        Column(
            modifier = modifier
                .then(if (glass) {
                    Modifier.glassSelectionTarget(selected && enabled, StarTheme.shapes.pill)
                        .clip(StarTheme.shapes.pill).glassFeedback(interactionSource, enabled)
                } else Modifier)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    enabled = enabled,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = if (glass) null else LocalIndication.current,
                )
                .heightIn(min = NavigationLength),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            icon()
            CompositionLocalProvider(LocalTextStyle provides StarTheme.typography.caption) {
                if (label != null) {
                    label()
                }
            }
        }
    }
}

@Composable
private fun NavigationTransition(
    activeColor: Color,
    inactiveColor: Color,
    selected: Boolean,
    content: @Composable (animationProgress: Float) -> Unit,
) {
    val animationProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = NavigationAnimationSpec,
        label = "NavigationAnimationSpec",
    )

    val color = lerp(inactiveColor, activeColor, animationProgress)

    CompositionLocalProvider(
        LocalContentColor provides color.copy(alpha = 1f),
        LocalContentAlpha provides color.alpha,
    ) {
        content(animationProgress)
    }
}

private val NavigationAnimationSpec = TweenSpec<Float>(
    durationMillis = 300,
    easing = FastOutSlowInEasing,
)

private val NavigationLength = StarSizes.bottomNavigationHeight
