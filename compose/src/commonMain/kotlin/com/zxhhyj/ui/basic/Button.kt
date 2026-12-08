package com.zxhhyj.ui.basic

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarElevation
import com.zxhhyj.ui.theme.StarSizes
import com.zxhhyj.ui.theme.StarSpacing
import com.zxhhyj.ui.theme.StarTheme

/**
 * 按钮颜色容器，语义与 Material 2 的 ButtonColors 一致。
 * Button color container with the same semantics as Material 2's ButtonColors.
 */
@Stable
interface ButtonColors {
    @Composable
    fun backgroundColor(enabled: Boolean): Color

    @Composable
    fun contentColor(enabled: Boolean): Color
}

/** 按钮高度容器，语义与 Material 2 的 ButtonElevation 一致。 / Button elevation container mirroring Material 2's ButtonElevation. */
@Stable
interface ButtonElevation {
    @Composable
    fun elevation(enabled: Boolean, interactionSource: InteractionSource): Dp
}

@Immutable
private class DefaultButtonColors(
    private val enabledBackgroundColor: Color,
    private val enabledContentColor: Color,
    private val disabledBackgroundColor: Color,
    private val disabledContentColor: Color,
) : ButtonColors {
    @Composable
    override fun backgroundColor(enabled: Boolean): Color =
        if (enabled) enabledBackgroundColor else disabledBackgroundColor

    @Composable
    override fun contentColor(enabled: Boolean): Color =
        if (enabled) enabledContentColor else disabledContentColor
}

private class DefaultButtonElevation(
    private val defaultElevation: Dp,
    private val pressedElevation: Dp,
    private val disabledElevation: Dp,
    private val hoveredElevation: Dp,
    private val focusedElevation: Dp,
) : ButtonElevation {
    @Composable
    override fun elevation(enabled: Boolean, interactionSource: InteractionSource): Dp {
        if (!enabled) return disabledElevation
        val pressed = interactionSource.collectIsPressedAsState()
        val hovered = interactionSource.collectIsHoveredAsState()
        val focused = interactionSource.collectIsFocusedAsState()
        val target = when {
            pressed.value -> pressedElevation
            hovered.value -> hoveredElevation
            focused.value -> focusedElevation
            else -> defaultElevation
        }
        return animateDpAsState(targetValue = target, label = "buttonElevation").value
    }
}

/** 按钮默认值，读取 StarTheme，避免组件写死颜色和尺寸。 / Button defaults read from StarTheme instead of hard-coded values. */
object ButtonDefaults {
    val ContentPadding: PaddingValues = PaddingValues(
        horizontal = StarSpacing.lg,
        vertical = StarSpacing.sm,
    )
    val TextButtonContentPadding: PaddingValues = PaddingValues(horizontal = StarSpacing.sm)
    val MinWidth: Dp = StarSizes.buttonMinWidth
    val MinHeight: Dp = StarSizes.buttonMinHeight

    @Composable
    fun buttonColors(
        backgroundColor: Color = StarTheme.colors.primary,
        contentColor: Color = StarTheme.colors.onPrimary,
        disabledBackgroundColor: Color = StarTheme.colors.disabledContainer,
        disabledContentColor: Color = StarTheme.colors.onSurfaceDisabled,
    ): ButtonColors = DefaultButtonColors(
        enabledBackgroundColor = backgroundColor,
        enabledContentColor = contentColor,
        disabledBackgroundColor = disabledBackgroundColor,
        disabledContentColor = disabledContentColor,
    )

    @Composable
    fun textButtonColors(
        contentColor: Color = StarTheme.colors.primary,
        disabledContentColor: Color = StarTheme.colors.onSurfaceDisabled,
    ): ButtonColors = DefaultButtonColors(
        enabledBackgroundColor = Color.Transparent,
        enabledContentColor = contentColor,
        disabledBackgroundColor = Color.Transparent,
        disabledContentColor = disabledContentColor,
    )

    @Composable
    fun elevation(
        defaultElevation: Dp = StarElevation.none,
        pressedElevation: Dp = StarElevation.none,
        disabledElevation: Dp = StarElevation.none,
        hoveredElevation: Dp = StarElevation.none,
        focusedElevation: Dp = StarElevation.none,
    ): ButtonElevation = DefaultButtonElevation(
        defaultElevation = defaultElevation,
        pressedElevation = pressedElevation,
        disabledElevation = disabledElevation,
        hoveredElevation = hoveredElevation,
        focusedElevation = focusedElevation,
    )
}

/**
 * 基础按钮，参数顺序与 Material 2 的 Button 一致，内容容器为 RowScope。
 * Basic button with Material 2's Button parameter order; the content slot receives RowScope.
 */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    elevation: ButtonElevation? = ButtonDefaults.elevation(),
    shape: Shape = StarTheme.shapes.button,
    border: BorderStroke? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val backgroundColor = colors.backgroundColor(enabled)
    val contentColor = colors.contentColor(enabled)
    val elevationValue = elevation?.elevation(enabled, source) ?: 0.dp
    Box(
        modifier = modifier
            .then(
                if (elevationValue > 0.dp) {
                    Modifier.shadow(elevation = elevationValue, shape = shape, clip = false)
                } else {
                    Modifier
                }
            )
            .background(color = backgroundColor, shape = shape)
            .then(if (border != null) Modifier.border(border = border, shape = shape) else Modifier)
            .clip(shape)
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .defaultMinSize(minWidth = ButtonDefaults.MinWidth, minHeight = ButtonDefaults.MinHeight)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

/**
 * 文字按钮，参数顺序与 Material 2 的 TextButton 一致。
 * Text button with Material 2's TextButton parameter order.
 */
@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    elevation: ButtonElevation? = null,
    shape: Shape = StarTheme.shapes.button,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val elevationValue = elevation?.elevation(enabled, source) ?: 0.dp
    Box(
        modifier = modifier
            .then(
                if (elevationValue > 0.dp) {
                    Modifier.shadow(elevation = elevationValue, shape = shape, clip = false)
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .defaultMinSize(minWidth = ButtonDefaults.MinWidth, minHeight = ButtonDefaults.MinHeight)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.contentColor(enabled)) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

/**
 * 图标按钮，参数顺序与 Material 2 的 IconButton 一致，触摸目标为 48dp 圆形。
 * Icon button with Material 2's IconButton parameter order and a 48dp circular touch target.
 */
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(StarSizes.iconButton)
            .clip(CircleShape)
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
