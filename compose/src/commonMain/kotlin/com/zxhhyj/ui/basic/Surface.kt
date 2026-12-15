package com.zxhhyj.ui.basic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Rectangle
import com.kyant.shapes.UnevenRoundedRectangle
import com.zxhhyj.starui.tokens.StarGlass
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarElevation
import com.zxhhyj.ui.theme.StarColorScheme
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarSizes
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.contentColorFor

/**
 * 基础容器，参数与 Material 2 的 Surface 保持一致。
 * Basic container with the same parameters as Material 2's Surface.
 */
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = StarTheme.colors.surface,
    contentColor: Color = contentColorFor(color),
    border: BorderStroke? = null,
    elevation: Dp = StarElevation.none,
    content: @Composable () -> Unit,
) = ControlSurface(modifier, shape, color, contentColor, border, elevation, enabled = true, content = content)

/** 禁用时保留控件自带的底色。 / Disabled controls keep their original fill. */
@Composable
internal fun ControlSurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    color: Color,
    contentColor: Color = contentColorFor(color),
    border: BorderStroke? = null,
    elevation: Dp = StarElevation.none,
    enabled: Boolean,
    overlay: Boolean = false,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.surface(shape, color, border, elevation, enabled, overlay = overlay),
        propagateMinConstraints = true,
    ) {
        // 嵌套控件应透出当前卡片，而不是再从外部背景取样。 / Do not punch through a painted parent to the original backdrop.
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalGlassLayer provides if (color.alpha == 0f) LocalGlassLayer.current else null,
            content = content,
        )
    }
}

/**
 * 卡片、设置组与导航栏上的镜片应该看到磨砂后的面板，而非原始壁纸或列表文字。
 * Record just the painted face, before drawing the controls. Never include a child in its own source.
 */
@Composable
internal fun LayeredSurface(
    modifier: Modifier,
    shape: Shape,
    color: Color = StarTheme.colors.surface,
    overlay: Boolean = false,
    contentColor: Color = contentColorFor(color),
    border: BorderStroke? = null,
    elevation: Dp = StarElevation.none,
    content: @Composable () -> Unit,
) {
    val parent = LocalGlassLayer.current
    val face = if (parent != null && color.alpha > 0f) rememberGlassLayer() else null
    // The shadow and any explicit border belong outside the sampled face.
    val panel = when {
        face == null -> modifier.surface(shape, color, border, elevation, overlay = overlay)
        else -> modifier
            .then(if (elevation > 0.dp) Modifier.shadow(elevation, shape, clip = false) else Modifier)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .clip(shape)
    }
    Box(panel, propagateMinConstraints = true) {
        if (face != null) {
            Box(Modifier.matchParentSize().then(face.capture).surface(shape, color, overlay = overlay))
        }
        CompositionLocalProvider(
            LocalGlassLayer provides if (color.alpha == 0f) parent else face,
            LocalContentColor provides contentColor,
            content = content,
        )
    }
}

/** 只处理背景与裁剪，不改变内容色或交互。 / Paints and clips the container without changing content colors or interactions. */
@Composable
internal fun Modifier.surface(
    shape: Shape,
    backgroundColor: Color,
    border: BorderStroke? = null,
    elevation: Dp = StarElevation.none,
    enabled: Boolean = true,
    tinted: Boolean = false,
    overlay: Boolean = false,
): Modifier {
    var modifier = this
    if (elevation > 0.dp) {
        modifier = modifier.shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
        )
    }
    if (border != null) {
        modifier = modifier.border(border = border, shape = shape)
    }
    if (!enabled || backgroundColor.alpha == 0f || StarTheme.material == StarMaterial.Classic) {
        return modifier.background(color = backgroundColor, shape = shape).clip(shape)
    }
    // 强调色保留更高的饱和度；各层都尊重调用方的透明度。 / Keep accents saturated and scale every layer by the caller's alpha.
    val colors = StarTheme.colors
    val layer = LocalGlassLayer.current
    val opacity = when {
        // Toast and dialog fills can already carry their own opacity.
        overlay && backgroundColor.alpha < 1f -> 1f
        overlay -> if (colors.isDark) .84f else .80f
        tinted || backgroundColor == colors.primary -> StarGlass.tintAlpha
        layer != null && backgroundColor == colors.surface -> colors.glassPanelAlpha
        else -> StarGlass.surfaceAlpha
    }
    val backdrop = modifier.then(layer?.sample(shape, overlay = overlay) ?: Modifier.clip(shape))
    val alpha = backgroundColor.alpha
    val fill = backgroundColor.copy(alpha = alpha * opacity)
    // Flat toolbar faces never draw the curved rim or its gradients.
    if (shape == RectangleShape || shape == Rectangle) return backdrop.drawBehind { drawRect(fill) }
    val reflection = if (colors.isDark) .56f else 1f
    return backdrop.drawWithCache {
        val shine = Color.White.copy(alpha = alpha * StarGlass.shineAlpha * reflection)
        val shade = Color.Black.copy(alpha = alpha * StarGlass.shadeAlpha)
        val highlight = Color.White.copy(alpha = alpha * StarGlass.rimAlpha * reflection)
        val sheen = Brush.linearGradient(0f to shine.copy(alpha = shine.alpha * .38f), .22f to Color.Transparent, .84f to shade.copy(alpha = shade.alpha * .35f), 1f to shine)
        val rim = Brush.linearGradient(0f to highlight, .32f to shine, .62f to shade, 1f to highlight)
        val bevel = Brush.verticalGradient(0f to shine, .3f to Color.Transparent, .86f to shade, 1f to shine)
        val outline = shape.createOutline(size, layoutDirection, this)
        // 裁剪去掉描边的外半边，内容仍在高光之上。 / Clip the outer half of the stroke and draw content above the highlights.
        val stroke = Stroke(StarSizes.border.toPx() * 2f)
        val lip = Stroke(6.dp.toPx())
        // A grouped row has square corners at its shared edge. Don't repeat the lip at each seam.
        val corners = (shape as? UnevenRoundedRectangle)?.cornerRadii
        val top = if (corners?.topStart == 0.dp && corners.topEnd == 0.dp) lip.width / 2f else 0f
        val bottom = if (corners?.bottomStart == 0.dp && corners.bottomEnd == 0.dp) lip.width / 2f else 0f
        onDrawBehind {
            drawRect(fill)
            if (top == 0f && bottom == 0f) drawRect(sheen)
            clipRect(top = top, bottom = size.height - bottom) {
                drawOutline(outline, bevel, alpha = .45f, style = lip)
                drawOutline(outline, rim, style = stroke)
            }
        }
    }
}

internal val StarColorScheme.glassPanelAlpha: Float get() = if (isDark) .60f else .52f

// A little of the foreground colour keeps secondary text readable over a coloured backdrop.
internal fun StarColorScheme.glassLabel(selected: Boolean = false): Color =
    lerp(if (selected) primary else onSurfaceVariant, onSurface, if (isDark) .36f else .24f)

@Composable
internal fun secondaryContentColor(enabled: Boolean = true, accent: Boolean = false): Color {
    val colors = StarTheme.colors
    return when {
        !enabled -> colors.onSurfaceDisabled
        StarTheme.material == StarMaterial.LiquidGlass -> colors.glassLabel(accent)
        accent -> colors.primary
        else -> colors.onSurfaceVariant
    }
}

/** 凸透镜不同于磨砂面板：中心透明、弧面内侧有一圈暗部与两道相对的反光。 */
@Composable
internal fun Modifier.glassLens(
    shape: Shape,
    color: Color = Color.White,
    opacity: Float = 0.06f,
    frosted: Boolean = false,
): Modifier {
    val layer = LocalGlassLayer.current
    val fill = color.copy(alpha = (opacity * color.alpha).coerceIn(0f, 1f))
    val reflection = if (StarTheme.colors.isDark) .48f else 1f
    val backdrop = layer?.sample(shape, clear = !frosted) ?: Modifier.clip(shape)
    // A changing tint should not invalidate the cached outline and bevel.
    return then(backdrop).drawBehind { drawRect(fill) }.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val rim = Brush.linearGradient(
            0f to Color.White, .18f to Color.White.copy(.8f), .46f to Color.White.copy(.13f),
            .63f to Color.Black.copy(.07f), .87f to Color.White.copy(.72f), 1f to Color.White,
        )
        val bevel = Brush.linearGradient(
            0f to Color.White.copy(.32f), .34f to Color.Black.copy(.045f),
            .67f to Color.Black.copy(.055f), 1f to Color.White.copy(.27f),
            start = Offset(0f, size.height), end = Offset(size.width, 0f),
        )
        val edge = Stroke(1.8.dp.toPx())
        val lip = Stroke(4.dp.toPx())
        val depth = Stroke(9.dp.toPx())
        onDrawBehind {
            drawOutline(outline, bevel, alpha = .34f, style = depth)
            drawOutline(outline, bevel, alpha = reflection, style = lip)
            drawOutline(outline, rim, alpha = reflection, style = edge)
        }
    }
}
