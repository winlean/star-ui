package com.zxhhyj.ui.basic

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.roundToInt

/** Use the existing clickable's interaction stream. The highlight never owns input or shrinks its hit area. */
@Composable
internal fun Modifier.glassFeedback(source: InteractionSource, enabled: Boolean = true): Modifier {
    if (!enabled || StarTheme.material != StarMaterial.LiquidGlass) return this
    val pressed by source.collectIsPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val pressure by animateFloatAsState(if (pressed) 1f else 0f,
        if (pressed) tween(88) else spring(.58f, 460f), label = "glassPress")
    val light by animateFloatAsState(when {
        pressed -> 1f
        focused -> .55f
        hovered -> .32f
        else -> 0f
    }, tween(if (pressed) 75 else 180), label = "glassLight")
    val ink = StarTheme.colors.onSurface
    return drawWithCache {
        val glow = Brush.linearGradient(listOf(Color.White.copy(.35f), ink.copy(.085f), Color.White.copy(.2f)))
        val compression = minOf(.05f, 4.dp.toPx() / size.width.coerceAtLeast(1f))
        onDrawWithContent {
            if (light > 0f) drawRect(glow, alpha = light)
            if (pressure == 0f) drawContent()
            else scale(1f - compression * pressure, 1f - .035f * pressure) { this@onDrawWithContent.drawContent() }
        }
    }
}

private class Anchor { var bounds by mutableStateOf<Rect?>(null) }
private class Selection { var active by mutableStateOf<Anchor?>(null) }
private val LocalSelection = compositionLocalOf<Selection?> { null }

/** A single refracting pill behind the labels. Its bounds follow the real row/column, including unequal tabs and RTL. */
@Composable
internal fun GlassSelectionTrack(
    modifier: Modifier = Modifier,
    shape: Shape = StarTheme.shapes.pill,
    content: @Composable () -> Unit,
) {
    val selection = if (StarTheme.material == StarMaterial.LiquidGlass) remember { Selection() } else null
    Box(modifier, propagateMinConstraints = true) {
        selection?.active?.bounds?.let { target ->
            val bounds by animateRectAsState(target, spring(.78f, 390f), label = "selectionLens")
            Spacer(Modifier.matchParentSize().layout { measurable, constraints ->
                val rect = bounds
                val width = rect.width.roundToInt().coerceIn(0, constraints.maxWidth)
                val height = rect.height.roundToInt().coerceIn(0, constraints.maxHeight)
                val lens = measurable.measure(Constraints.fixed(width, height))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    // positionInParent is already physical, including the layout direction.
                    lens.place(rect.left.roundToInt(), rect.top.roundToInt())
                }
            }.shadow(2.dp, shape, clip = false).glassLens(shape, StarTheme.colors.selectedContainer, opacity = 1f))
        }
        CompositionLocalProvider(LocalSelection provides selection, content = content)
    }
}

@Composable
internal fun Modifier.glassSelectionTarget(selected: Boolean, shape: Shape): Modifier {
    val track = LocalSelection.current
    if (track == null) return if (selected) glassLens(shape, StarTheme.colors.selectedContainer, 1f) else this
    val anchor = remember { Anchor() }
    if (selected) DisposableEffect(track) {
        track.active = anchor
        onDispose { if (track.active === anchor) track.active = null }
    }
    // Read final coordinates after layout, never request remeasurement from the item's measure pass.
    return onGloballyPositioned { anchor.bounds = Rect(it.positionInParent(), it.size.toSize()) }
}
