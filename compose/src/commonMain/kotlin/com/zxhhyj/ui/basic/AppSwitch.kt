// Modified for Star UI: standard switch sizes come from shared tokens.
package com.zxhhyj.ui.basic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.zxhhyj.starui.tokens.StarGlass
import com.zxhhyj.ui.theme.StarOpacity
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.ln
import kotlin.math.roundToInt

/** 开关的外观选项；紧凑样式使用较窄的轨道和外露圆形滑块。 / Switch appearance; the compact style uses a thinner track and an exposed round thumb. */
enum class AppSwitchStyle { Standard, Compact }

/** 可点击或拖动的开关。 / A switch that can be tapped or dragged. */
@Composable
fun AppSwitch(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    style: AppSwitchStyle = AppSwitchStyle.Standard,
) {
    if (style == AppSwitchStyle.Compact) {
        CompactAppSwitch(modifier, checked, onCheckedChange, enabled)
        return
    }

    val trackSize = StarTheme.sizes.switchWidth
    val trackHeight = StarTheme.sizes.switchHeight
    val aspectRatio = trackSize / trackHeight
    BoxWithConstraints(modifier = modifier.heightIn(max = trackHeight)) {
        val blockSize = min(maxHeight, maxWidth / aspectRatio)
        val trackWidth = blockSize * aspectRatio
        val travelPx = with(LocalDensity.current) { (trackWidth - blockSize).toPx() }
        val glass = StarTheme.material == StarMaterial.LiquidGlass
        var dragProgress by remember(enabled) { mutableStateOf<Float?>(null) }
        // Follow the finger without lag, then settle from the release point, not the old endpoint.
        val preview = if (glass) dragProgress else null
        val animatedProgress by animateFloatAsState(
            targetValue = preview ?: if (checked) 1f else 0f,
            animationSpec = if (preview != null) snap() else spring(),
            label = "switchProgress",
        )
        val progress = dragProgress ?: animatedProgress
        val dragState = rememberDraggableState { delta ->
            val base = dragProgress ?: animatedProgress
            if (travelPx > 0f) dragProgress = (base + delta / travelPx).coerceIn(0f, 1f)
        }
        if (glass) {
            val source = remember { MutableInteractionSource() }
            val pressed by source.collectIsPressedAsState()
            val focused by source.collectIsFocusedAsState()
            val latestEnabled by rememberUpdatedState(enabled)
            GlassSwitch(
                width = trackWidth, height = blockSize, progress = progress, enabled = enabled,
                active = pressed || dragProgress != null, focused = focused,
                modifier = Modifier
                    .draggable(
                        state = dragState, orientation = Orientation.Horizontal,
                        enabled = enabled,
                        reverseDirection = LocalLayoutDirection.current == LayoutDirection.Rtl,
                        onDragStopped = {
                            val next = (dragProgress ?: progress) >= .5f
                            dragProgress = null
                            if (latestEnabled && next != checked) onCheckedChange(next)
                        },
                    )
                    .toggleable(checked, source, indication = null, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
            )
            return@BoxWithConstraints
        }
        ControlSurface(
            modifier = Modifier.size(width = trackWidth, height = blockSize),
            shape = StarTheme.shapes.pill,
            color = StarTheme.colors.onSurfaceDisabled,
            enabled = enabled,
            border = BorderStroke(StarTheme.sizes.border, StarTheme.colors.primary.copy(alpha = progress)),
            elevation = StarTheme.elevation.none,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StarTheme.colors.primary.copy(alpha = progress))
                    .draggable(
                        state = dragState,
                        orientation = Orientation.Horizontal,
                        enabled = enabled,
                        onDragStopped = {
                            if (enabled) onCheckedChange((dragProgress ?: progress) >= 0.5f)
                            dragProgress = null
                        },
                    )
                    .clickable(enabled = enabled) { onCheckedChange(!checked) },
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset((travelPx * progress).roundToInt(), 0) }
                        .size(blockSize)
                        .padding(StarTheme.spacing.xxs)
                        .surface(CircleShape, Color.White, enabled = enabled),
                )
            }
        }
    }
}

/** The track samples its parent; only the track is recorded for the existing moving thumb lens. */
@Composable
private fun GlassSwitch(
    width: Dp,
    height: Dp,
    progress: Float,
    enabled: Boolean,
    active: Boolean,
    focused: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colors = StarTheme.colors
    val strength by animateFloatAsState(if (enabled) 1f else 0f, tween(180), label = "switchEnabled")
    val off = colors.onSurface.copy(alpha = if (compact) .34f else .18f)
    val on = colors.primary.copy(alpha = if (compact) .68f else .89f)
    val track = lerp(off, on, progress.coerceIn(0f, 1f))
    val tint = lerp(colors.onSurfaceDisabled.copy(alpha = .25f), track, StarOpacity.disabled + (1f - StarOpacity.disabled) * strength)
    StarGlassBackdrop(
        background = {
            Box(Modifier.align(Alignment.Center).size(width, if (compact) 14.dp else height).glassTrack(tint, StarGlass.tintAlpha))
        },
        modifier = modifier.size(width, height),
    ) {
        GlassThumb(
            center = height / 2f + (width - height) * progress,
            diameter = if (compact) height else height * .84f,
            progress = progress,
            active = enabled && active,
            focused = enabled && focused,
            color = Color.White.copy(alpha = .62f + .38f * strength),
        )
    }
}

@Composable
private fun CompactAppSwitch(
    modifier: Modifier,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean,
) {
    val trackWidth = 34.dp
    val thumbDiameter = 20.dp
    val travelPx = with(LocalDensity.current) { (trackWidth - thumbDiameter).toPx() }
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val confirmedProgress = if (checked) 1f else 0f
    val position = remember { Animatable(confirmedProgress) }
    var dragProgress by remember { mutableStateOf<Float?>(null) }
    var releasedProgress by remember { mutableStateOf<Float?>(null) }
    var settlement by remember { mutableIntStateOf(0) }
    LaunchedEffect(checked, settlement) {
        // 始终回到外部确认的位置；外部可以拒绝切换。 / Settle at the position confirmed by the owner, who may decline the change.
        releasedProgress?.let { position.snapTo(it) }
        releasedProgress = null
        position.animateTo(confirmedProgress, tween(durationMillis = 100))
    }
    val progress = dragProgress ?: releasedProgress ?: position.value
    val latestProgress by rememberUpdatedState(progress)
    val latestChecked by rememberUpdatedState(checked)
    val latestEnabled by rememberUpdatedState(enabled)
    val onChange by rememberUpdatedState(onCheckedChange)
    val dragModifier = if (enabled) {
        Modifier.pointerInput(checked, direction, travelPx) {
            val velocity = VelocityTracker()
            val velocityThreshold = 125.dp.toPx()
            fun settle() {
                releasedProgress = dragProgress
                dragProgress = null
                settlement++
            }
            try {
                detectDragGestures(
                    orientationLock = Orientation.Horizontal,
                    shouldAwaitTouchSlop = { true },
                    onDragStart = { down, _, _ ->
                        velocity.resetTracking()
                        velocity.addPosition(down.uptimeMillis, down.position)
                        dragProgress = latestProgress
                    },
                    onDrag = { change, delta ->
                        velocity.addPosition(change.uptimeMillis, change.position)
                        dragProgress = ((dragProgress ?: confirmedProgress) + direction * delta.x / travelPx)
                            .coerceIn(0f, 1f)
                    },
                    onDragEnd = { up ->
                        velocity.addPosition(up.uptimeMillis, up.position)
                        val speed = direction * velocity.calculateVelocity().x
                        val endProgress = dragProgress ?: confirmedProgress
                        val target = when {
                            speed > velocityThreshold -> true
                            speed < -velocityThreshold -> false
                            checked -> endProgress > 0.3f
                            else -> endProgress >= 0.7f
                        }
                        settle()
                        if (latestEnabled && latestChecked == checked && target != checked) onChange(target)
                    },
                    onDragCancel = { settle() },
                )
            } finally {
                if (dragProgress != null) settle()
            }
        }
    } else {
        Modifier
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val interacting = pressed || dragProgress != null

    Box(
        modifier = modifier
            .size(48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onCheckedChange,
            )
            .then(dragModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (StarTheme.material == StarMaterial.LiquidGlass) {
            GlassSwitch(
                width = trackWidth, height = thumbDiameter, progress = progress, enabled = enabled,
                active = interacting, focused = focused, compact = true,
            )
        } else Box(Modifier.size(width = trackWidth, height = thumbDiameter)) {
            val elevation = if (interacting) 6.dp else 1.dp
            val colors = StarTheme.colors
            val targetChecked = if (dragProgress != null) progress >= 0.5f else checked
            val baseThumb = if (targetChecked) colors.primary else colors.surface
            val baseTrack = if (targetChecked) colors.primary else colors.onSurface
            val thumb = if (enabled) baseThumb else baseThumb.copy(alpha = StarOpacity.disabled).compositeOver(colors.surface)
            val shadedThumb = if (thumb == colors.surface && colors.isDark) {
                val overlayAlpha = (4.5f * ln(elevation.value + 1f) + 2f) / 100f
                colors.onSurface.copy(alpha = overlayAlpha).compositeOver(thumb)
            } else {
                thumb
            }
            val resolvedThumb by animateColorAsState(shadedThumb, label = "compactSwitchThumb")
            val resolvedTrack = (if (enabled) baseTrack else baseTrack.copy(alpha = StarOpacity.disabled).compositeOver(colors.surface))
                .copy(alpha = if (targetChecked) 0.54f else 0.38f)
            Box(
                Modifier.align(Alignment.Center)
                    .size(width = trackWidth, height = 14.dp)
                    .surface(CircleShape, resolvedTrack, enabled = enabled, tinted = true),
            )
            Box(
                Modifier.align(Alignment.CenterStart)
                    .offset { IntOffset((progress * travelPx).roundToInt(), 0) }
                    .size(thumbDiameter)
                    .drawBehind {
                        if (enabled && (interacting || focused)) {
                            drawCircle(baseThumb.copy(alpha = 0.12f), radius = 24.dp.toPx())
                        }
                    }
                    .surface(CircleShape, resolvedThumb, elevation = elevation, enabled = enabled),
            )
        }
    }
}
