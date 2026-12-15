package com.zxhhyj.ui.basic

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarElevation
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarSizes
import com.zxhhyj.ui.theme.StarSpacing
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.starui.tokens.StarGlass
import kotlin.math.abs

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
    val clearTint: Float? = null,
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

    /** 玻璃模式下折射背景；经典模式保留实色。 / A lens over artwork, or a solid surface in Classic. */
    @Composable
    fun clearButtonColors(
        tint: Float = .6f,
        contentColor: Color = StarTheme.colors.onSurface,
    ): ButtonColors = DefaultButtonColors(
        StarTheme.colors.surface, contentColor, StarTheme.colors.disabledContainer,
        StarTheme.colors.onSurfaceDisabled, clearTint = tint.coerceIn(0f, 1f),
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
    val glass = enabled && backgroundColor.alpha > 0f && StarTheme.material == StarMaterial.LiquidGlass
    val surface = if (glass) {
        val outline = if (shape == StarTheme.shapes.button) StarTheme.shapes.pill else shape
        val tint = (colors as? DefaultButtonColors)?.clearTint
        modifier.glassButton(source, outline, backgroundColor, tint, border, elevationValue)
    } else if (!enabled && StarTheme.material == StarMaterial.LiquidGlass && LocalGlassLayer.current != null &&
        backgroundColor == StarTheme.colors.disabledContainer) {
        // Disabled buttons keep the same silhouette, but never join or react to a pointer.
        val outline = if (shape == StarTheme.shapes.button) StarTheme.shapes.pill else shape
        modifier.surface(outline, backgroundColor, border, elevationValue)
    } else {
        modifier.surface(shape, backgroundColor, border, elevationValue, enabled, tinted = true)
    }
    Box(
        modifier = surface
            .clickable(
                interactionSource = source,
                indication = if (glass) null else LocalIndication.current,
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

@Composable
private fun Modifier.glassButton(
    source: InteractionSource,
    shape: Shape,
    color: Color,
    tint: Float?,
    border: BorderStroke?,
    elevation: Dp,
): Modifier {
    val pressed by source.collectIsPressedAsState()
    val hover by source.collectIsHoveredAsState()
    val px = LocalDensity.current.density
    var extent by remember { mutableStateOf(0f) }
    val limit = if (extent in 1f..(72f * px)) 4f * px + extent * .15f else 10f * px
    var keyboardFocus by remember { mutableStateOf(false) }
    var pointerFocus by remember { mutableStateOf(false) }
    var light by remember { mutableStateOf<Offset?>(null) }
    var pull by remember { mutableStateOf(Offset.Zero) }
    val shift by animateOffsetAsState(pull, spring(.58f, 440f), label = "buttonPull")
    val pressure by animateFloatAsState(if (pressed) 1f else 0f, spring(.6f, 330f), label = "buttonPressure")
    val swell by animateFloatAsState(if (hover) 1f else 0f, spring(.74f, 380f), label = "buttonHover")
    // 只旁听，点击、键盘和滚动取消均由原 clickable 处理。 / Observe without consuming the button's input.
    val sensor = onSizeChanged { extent = maxOf(it.width, it.height).toFloat() }.onFocusChanged {
        if (!it.isFocused) pointerFocus = false
        keyboardFocus = it.isFocused && !pointerFocus
    }.pointerInput(limit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            pointerFocus = true
            keyboardFocus = false
            light = down.position
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!pointer.pressed || (pointer.isConsumed && pointer.position != pointer.previousPosition)) break
                    light = pointer.position
                    val delta = pointer.position - down.position
                    val resistance = if (extent <= 72f * px) 1.82f else 3f
                    pull = delta * (limit / (limit * resistance + delta.getDistance()))
                }
            } finally {
                pull = Offset.Zero
            }
        }
    }
    val expansion = minOf(.08f, 12f * px / extent.coerceAtLeast(1f))
    val stretch = (abs(shift.x) - abs(shift.y)) / limit * expansion
    val zoom = 1f + expansion * (pressure + .35f * swell * (1f - pressure))
    val scale = Offset(zoom + stretch, zoom - stretch)
    val transform = Modifier.graphicsLayer {
        translationX = shift.x
        translationY = shift.y
        scaleX = scale.x
        scaleY = scale.y
    }
    val outline = border ?: if (keyboardFocus) BorderStroke(2.dp, StarTheme.colors.onSurface) else null
    if (border == null && elevation == 0.dp && (shape == StarTheme.shapes.pill || shape == CircleShape)) {
        val fill = color.copy(alpha = color.alpha * (tint ?: StarGlass.tintAlpha))
        val field = buttonField(DropStyle(fill, shift, scale, light, pressure))
        if (field != null) {
            // Keep sampling in unscaled layout space. Only text, focus and the hit area move with the lens.
            return sensor.then(field).then(transform)
                .then(if (outline != null) Modifier.border(outline, shape) else Modifier).clip(shape)
        }
    }
    val raised = if (tint != null && elevation == 0.dp) 5.dp else elevation
    return sensor.then(transform).then(if (raised > 0.dp) Modifier.shadow(raised, shape, clip = false) else Modifier)
        .then(if (outline != null) Modifier.border(outline, shape) else Modifier)
        .glassLens(shape, color, tint ?: StarGlass.tintAlpha)
        .drawBehind {
            if (pressure > .001f && size.height > 0f) {
                val glow = Color.White.copy(alpha = (.44f * pressure).coerceAtMost(1f))
                drawRect(Brush.radialGradient(listOf(glow, Color.Transparent), light ?: center, size.height * 1.15f))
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
            .glassFeedback(source, enabled)
            .clickable(
                interactionSource = source,
                indication = if (StarTheme.material == StarMaterial.LiquidGlass) null else LocalIndication.current,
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
        modifier = modifier.size(StarSizes.iconButton).iconButtonSurface(source, CircleShape, enabled, onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** 仅为交互图标复用透明按钮的光学与按压反馈，不给普通图标或文字加底。 */
@Composable
internal fun Modifier.iconButtonSurface(
    source: MutableInteractionSource,
    shape: Shape,
    enabled: Boolean,
    onClick: () -> Unit,
): Modifier {
    val glass = enabled && StarTheme.material == StarMaterial.LiquidGlass
    val face = if (glass) {
        glassButton(source, shape, StarTheme.colors.surface, tint = .44f, border = null, elevation = 0.dp)
    } else if (!enabled && StarTheme.material == StarMaterial.LiquidGlass) {
        surface(shape, StarTheme.colors.disabledContainer.copy(.52f))
    } else clip(shape)
    return face.clickable(
        interactionSource = source,
        indication = if (glass) null else LocalIndication.current,
        enabled = enabled,
        role = Role.Button,
        onClick = onClick,
    )
}
