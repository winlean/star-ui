package com.zxhhyj.ui.basic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme

@Composable
internal fun Modifier.fieldSurface(
    shape: Shape,
    interactions: InteractionSource,
    enabled: Boolean,
    isError: Boolean = false,
): Modifier {
    val focused by interactions.collectIsFocusedAsState()
    if (StarTheme.material == StarMaterial.LiquidGlass) {
        return glassField(shape, interactions, focused, enabled, isError)
    }
    val colors = StarTheme.colors
    val fill = when {
        !enabled -> colors.disabledContainer
        isError -> colors.errorContainer
        else -> colors.surfaceContainer
    }
    val border = when {
        !enabled || !focused -> Color.Transparent
        isError -> colors.error
        else -> colors.focusRing
    }
    return surface(shape, fill, enabled = enabled).border(StarTheme.sizes.border, border, shape)
}

/** 仅采样背后的面板。按压和聚焦只改变内沿与透光度，编辑器和光标不缩放、不参与录制。 */
@Composable
internal fun Modifier.glassField(
    shape: Shape,
    interactions: InteractionSource,
    focused: Boolean,
    enabled: Boolean,
    isError: Boolean,
    outlineNotch: Modifier? = null,
): Modifier {
    val colors = StarTheme.colors
    val pressed by interactions.collectIsPressedAsState()
    val focus by animateFloatAsState(if (enabled && focused) 1f else 0f, tween(260), label = "fieldFocus")
    val pressure by animateFloatAsState(
        if (enabled && pressed) 1f else 0f, tween(if (pressed) 90 else 210), label = "fieldPressure",
    )
    val tint by animateColorAsState(
        when {
            !enabled -> colors.disabledContainer
            isError -> colors.error.copy(alpha = .18f).compositeOver(colors.surface)
            else -> colors.surface
        },
        tween(210), label = "fieldTint",
    )
    val accent by animateColorAsState(
        when {
            enabled && isError -> colors.error
            enabled && focused -> colors.primary.copy(alpha = .88f)
            outlineNotch != null -> colors.onSurface.copy(alpha = if (enabled) .26f else .12f)
            else -> colors.primary.copy(alpha = 0f)
        },
        tween(190), label = "fieldRim",
    )
    val frost = if (colors.isDark) .64f else .48f
    val reflection = if (colors.isDark) .52f else 1f
    val hairline = StarTheme.sizes.border
    val backdrop = LocalGlassLayer.current?.sample(shape) ?: Modifier.clip(shape)
    // Read animated values at draw time; the source and the cached outline stay put while typing.
    return then(backdrop)
        .drawBehind { drawRect(tint, alpha = frost + .21f * focus - .09f * pressure) }
        .then(outlineNotch ?: Modifier)
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val inset = Brush.verticalGradient(
                0f to Color.Black.copy(.20f), .32f to Color.Transparent,
                .66f to Color.Transparent, 1f to Color.White.copy(.48f * reflection),
            )
            val rim = Brush.linearGradient(
                0f to Color.White, .24f to Color.White.copy(.64f), .52f to Color.Black.copy(.14f),
                .76f to Color.White.copy(.48f), 1f to Color.White,
            )
            val edge = hairline.toPx() * 2f
            val bevel = Stroke(5.dp.toPx())
            val depth = Stroke(9.dp.toPx())
            onDrawBehind {
                drawOutline(outline, inset, alpha = .24f, style = depth)
                drawOutline(outline, inset, alpha = .52f + .38f * pressure, style = bevel)
                drawOutline(outline, rim, alpha = reflection, style = Stroke(edge))
                if (accent.alpha > 0f) {
                    drawOutline(outline, accent, alpha = .08f + .10f * focus, style = depth)
                    drawOutline(outline, accent, style = Stroke(edge * (1f + .65f * focus + .4f * pressure)))
                }
                // A single reflection crosses the curved edge as the field takes or loses focus.
                if (focus > 0f && focus < 1f && size.minDimension > 0f) {
                    val x = size.width * if (layoutDirection == LayoutDirection.Ltr) focus else 1f - focus
                    val shine = Brush.radialGradient(
                        listOf(Color.White, Color.Transparent), Offset(x, 0f), size.minDimension * 1.8f,
                    )
                    drawOutline(outline, shine, alpha = 3f * focus * (1f - focus), style = depth)
                }
            }
        }
}
