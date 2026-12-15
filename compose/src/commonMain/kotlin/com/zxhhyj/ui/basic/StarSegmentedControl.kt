package com.zxhhyj.ui.basic

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarSpacing
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun <T : Any> StarSegmentedControl(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: (T) -> Boolean = { true },
    label: @Composable (T) -> String,
) {
    val enabledItems = items.map(enabled)
    val index = items.indexOf(selected)
    val glass = StarTheme.material == StarMaterial.LiquidGlass && enabledItems.getOrNull(index) == true
    SegmentTrack(modifier, glass, enabledItems.any { it }) {
        val animate = glass && rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor != 0f
        val lens = if (animate) remember(items, enabledItems) { SegmentLens(index, items.size) } else null
        lens?.Animate(index)
        val moving = lens?.takeIf { it.movingTo(index) }
        val layer = if (moving != null) rememberGlassLayer() else null
        val gestures = if (lens != null) {
            val select by rememberUpdatedState(onSelect)
            Modifier.segmentGestures(lens, enabledItems, index) { select(items[it]) }
        } else Modifier
        val colors = StarTheme.colors
        val face = if (glass && colors.isDark) lerp(colors.surface, colors.onSurface, .26f) else colors.surface
        val pill = moving?.fadingPill(index, face.copy(alpha = face.alpha * .78f)) ?: Modifier
        Box(Modifier.padding(StarTheme.spacing.xs).then(gestures).then(pill), propagateMinConstraints = true) {
            val labels = if (layer != null && moving != null) moving.captureLabels(layer) else Modifier
            Row(labels.selectableGroup()) {
                items.forEachIndexed { itemIndex, item ->
                    val active = item == selected
                    val itemEnabled = enabledItems[itemIndex]
                    val resting = active && moving == null
                    val background = when {
                        !glass || !itemEnabled -> Modifier.surface(
                            StarTheme.shapes.segment, if (resting) colors.background else Color.Transparent, enabled = itemEnabled,
                        )
                        resting -> Modifier.shadow(3.dp, StarTheme.shapes.pill, clip = false)
                            .glassLens(StarTheme.shapes.pill, face, opacity = .78f)
                        else -> Modifier.clip(StarTheme.shapes.pill)
                    }
                    val ink = if (moving != null && itemEnabled) {
                        moving.highlight(itemIndex, StarTheme.colors.primary)
                    } else Modifier
                    Row(
                        modifier = Modifier.weight(1f).then(background)
                            .selectable(selected = active, enabled = itemEnabled, role = Role.Tab, onClick = { onSelect(item) })
                            .then(ink)
                            .padding(vertical = StarTheme.sizes.segmentVerticalPadding, horizontal = StarTheme.spacing.xs),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = label(item),
                            color = when {
                                !itemEnabled -> StarTheme.colors.onSurfaceDisabled
                                glass -> StarTheme.colors.onSurface
                                resting -> StarTheme.colors.primary
                                else -> StarTheme.colors.onSurfaceVariant
                            },
                            style = if (active) StarTheme.typography.labelStrong else StarTheme.typography.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (moving != null) {
                CompositionLocalProvider(LocalGlassLayer provides layer) {
                    Spacer(Modifier.matchParentSize().then(moving.placement()).glassLens(StarTheme.shapes.pill))
                }
            }
        }
    }
}

@Composable
private fun SegmentTrack(modifier: Modifier, glass: Boolean, enabled: Boolean, content: @Composable () -> Unit) {
    if (!glass) {
        ControlSurface(modifier, StarTheme.shapes.segmentTrack, StarTheme.colors.surface, enabled = enabled, content = content)
        return
    }
    // 轨道和静止镜片分别采样下方的背景，不把文字录进静止镜片。 / Keep resting labels out of both optical layers.
    val tint = lerp(StarTheme.colors.surface, StarTheme.colors.onSurface, .14f)
    Box(modifier.clip(StarTheme.shapes.pill), propagateMinConstraints = true) {
        Spacer(Modifier.matchParentSize().glassTrack(tint))
        content()
    }
}

/** 以逻辑分段为坐标，拖动预览不更改选中语义。 / Preview in logical segment units, without changing selection semantics. */
private class SegmentLens(initial: Int, val count: Int) {
    var preview by mutableStateOf<Float?>(null)
    private val position = Animatable(initial.toFloat())
    private val lift = Animatable(0f)
    private val lifted by derivedStateOf { lift.value > 0f }

    fun movingTo(selected: Int) = lifted || position.value != selected.toFloat()

    @Composable
    fun Animate(selected: Int) {
        val target = preview
        LaunchedEffect(this, selected, target) {
            if (target != null) position.snapTo(target)
            else if (position.value != selected.toFloat()) position.animateTo(selected.toFloat(), tween(270))
        }
        val raised by remember(this, selected) { derivedStateOf { preview != null || position.value != selected.toFloat() } }
        LaunchedEffect(this, raised) {
            if (raised || lift.value > 0f) lift.animateTo(if (raised) 1f else 0f, tween(125))
        }
    }

    private fun start(width: Float, cell: Float) =
        (width * (position.value + .5f) / count - cell / 2f).roundToInt()
    private fun zoom(width: Float, height: Float, inset: Float) =
        1f + lift.value * minOf(.13f, 2f * inset / maxOf(width, height, 1f))

    // 切换时底色跟随镜片淡出；按住其他项时底色留在原位淡出。 / A hold elsewhere fades the old pill in place.
    fun fadingPill(selected: Int, color: Color) = Modifier.drawBehind {
        val width = size.width / count
        val start = (if (preview == null) position.value else selected.toFloat()) * width
        val left = if (layoutDirection == LayoutDirection.Rtl) size.width - start - width else start
        drawRoundRect(
            color, Offset(left, 0f), Size(width, size.height), CornerRadius(minOf(width, size.height) / 2f),
            alpha = 1f - lift.value,
        )
    }

    // 先裁屏幕上的原字，再在独立画布上录制完整一行，避免镜片内有双影。
    // The outer clip masks only the screen; the inner capture records the entire row on its own canvas.
    fun captureLabels(layer: GlassLayer) = Modifier.drawWithCache {
        val path = Path()
        val width = (size.width / count).roundToInt().toFloat()
        val inset = StarSpacing.xs.toPx()
        onDrawWithContent {
            val scale = zoom(width, size.height, inset)
            val start = start(size.width, width).toFloat()
            val left = if (layoutDirection == LayoutDirection.Rtl) size.width - start - width else start
            val halfWidth = width * scale / 2f
            val halfHeight = size.height * scale / 2f
            val center = Offset(left + width / 2f, size.height / 2f)
            val rect = Rect(center.x - halfWidth, center.y - halfHeight, center.x + halfWidth, center.y + halfHeight)
            path.reset()
            path.addRoundRect(RoundRect(rect, CornerRadius(minOf(halfWidth, halfHeight))))
            clipPath(path, ClipOp.Difference) { this@onDrawWithContent.drawContent() }
        }
    }.then(layer.capture)

    fun placement() = Modifier.layout { measurable, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val child = measurable.measure(Constraints.fixed((width.toFloat() / count).roundToInt(), height))
        layout(width, height) { child.placeRelative(start(width.toFloat(), child.width.toFloat()), 0) }
    }.drawWithContent {
        // 在绘制时居中放大，保持采样坐标与标签对齐。 / Zoom after sampling so the lens stays centered on the labels.
        scale(zoom(size.width, size.height, StarSpacing.xs.toPx())) { this@drawWithContent.drawContent() }
    }

    fun highlight(index: Int, color: Color) = Modifier
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val offset = (position.value - index) * size.width
            val x = if (layoutDirection == LayoutDirection.Rtl) -offset else offset
            drawRect(color, topLeft = Offset(x, 0f), size = size, blendMode = BlendMode.SrcIn)
        }
}

@Composable
private fun Modifier.segmentGestures(
    lens: SegmentLens,
    enabled: List<Boolean>,
    selected: Int,
    onDragSelect: (Int) -> Unit,
): Modifier {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return pointerInput(lens, selected, rtl) {
        coroutineScope {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (size.width <= 0) return@awaitEachGesture
                fun position(x: Float): Float {
                    val start = if (rtl) size.width - x else x
                    return (start * lens.count / size.width - .5f).coerceIn(0f, enabled.lastIndex.toFloat())
                }
                val pressed = position(down.position.x).roundToInt()
                if (!enabled[pressed]) return@awaitEachGesture
                // 短按由 selectable 处理；按住时才在触点所在分段打开镜片。
                // Let selectable handle taps; only a hold opens the lens directly at the pressed segment.
                val hold = launch {
                    if (pressed != selected) delay(110)
                    lens.preview = pressed.toFloat()
                }
                var dragging = false
                try {
                    while (true) {
                        val change = awaitPointerEvent().changes.singleOrNull() ?: break
                        if (change.isConsumed || change.id != down.id) break
                        if (!dragging) {
                            if (!change.pressed) break
                            val delta = change.position - down.position
                            if (delta.getDistance() < viewConfiguration.touchSlop) continue
                            if (abs(delta.y) >= abs(delta.x)) break
                            hold.cancel()
                            dragging = true
                        }
                        change.consume()
                        val target = position(change.position.x)
                        lens.preview = target
                        if (!change.pressed) {
                            val index = target.roundToInt()
                            if (enabled[index] && index != selected) onDragSelect(index)
                            break
                        }
                    }
                } finally {
                    hold.cancel()
                    lens.preview = null
                }
            }
        }
    }
}
