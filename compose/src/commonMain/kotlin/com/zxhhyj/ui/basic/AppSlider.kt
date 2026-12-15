package com.zxhhyj.ui.basic

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.zxhhyj.starui.tokens.StarGlass
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.roundToInt

/**
 * @param value 当前值
 * @param onValueChange  值变化回调函数
 * @param valueRange 值范围，默认为0到1
 * @param onDragStart 拖动开始回调函数
 * @param onDragEnd 拖动结束回调函数
 * @param thumbSize 滑块大小
 * @param thumbColor 滑块背景颜色
 * @param activeTrackColor 活动轨道颜色
 * @param inactiveTrackColor 非活动轨道颜色
 */
@Composable
fun AppSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onDragStart: () -> Unit = {},
    onDragEnd: () -> Unit = {},
    modifier: Modifier = Modifier,
    thumbSize: Dp = 18.dp,
    thumbColor: Color = Color.White,
    activeTrackColor: Color = StarTheme.colors.primary,
    inactiveTrackColor: Color = StarTheme.colors.onSurfaceDisabled,
    enabled: Boolean = true,
) {
    if (StarTheme.material == StarMaterial.LiquidGlass) {
        val span = valueRange.endInclusive - valueRange.start
        val fraction = if (span > 0f) ((value - valueRange.start) / span).coerceIn(0f, 1f) else 0f
        val start by rememberUpdatedState(onDragStart)
        val end by rememberUpdatedState(onDragEnd)
        ContinuousSlider(
            value = fraction, onValueChange = { onValueChange(valueRange.start + it * span) },
            onValueChangeFinished = {}, onValueChangeCancelled = {},
            colors = AppSliderColors(thumbColor, activeTrackColor, inactiveTrackColor, thumbColor, inactiveTrackColor, inactiveTrackColor),
            modifier = modifier, enabled = enabled, diameter = thumbSize,
            onDragStart = { start() }, onDragEnd = { end() },
        )
        return
    }
    BoxWithConstraints {
        val normalizedValue =
            (value - valueRange.start) / (valueRange.endInclusive - valueRange.start)
        val thumbOffset = normalizedValue * (constraints.maxWidth - with(LocalDensity.current) {
            thumbSize.toPx()
        })

        Box(
            modifier = modifier
                .height(thumbSize)
                .pointerInput(valueRange, constraints) {
                    detectDragGestures(
                        onDragStart = {
                            if (enabled) {
                                onDragStart.invoke()
                            }
                        },
                        onDrag = { change, _ ->
                            if (enabled) {
                                val newValue =
                                    (change.position.x / constraints.maxWidth) * (valueRange.endInclusive - valueRange.start) + valueRange.start
                                onValueChange(newValue.coerceIn(valueRange)) // 将新值应用于回调函数，并确保在值范围内
                            }
                        },
                        onDragEnd = {
                            if (enabled) {
                                onDragEnd.invoke()
                            }
                        },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        shape = StarTheme.shapes.pill,
                        color = inactiveTrackColor,
                    )
                    .clip(StarTheme.shapes.pill)
                    .clipToBounds(),
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(
                            with(LocalDensity.current) {
                                thumbOffset
                                    .toInt()
                                    .toDp() + thumbSize / 2
                            }
                        )
                        .background(color = if (enabled) activeTrackColor else inactiveTrackColor),
                )
            }
            ControlSurface(
                modifier = Modifier
                    .offset {
                        IntOffset(thumbOffset.toInt(), 0)
                    }
                    .size(thumbSize),
                shape = StarTheme.shapes.pill,
                color = thumbColor,
                enabled = enabled,
                elevation = 2.dp,
            ) {
                // 可以在此处添加滑块上的内容
            }
        }
    }
}

/** 连续进度滑杆的启用和禁用配色。 / Enabled and disabled colours for a continuous slider. */
@Immutable
data class AppSliderColors(
    val thumb: Color,
    val activeTrack: Color,
    val inactiveTrack: Color,
    val disabledThumb: Color,
    val disabledActiveTrack: Color,
    val disabledInactiveTrack: Color,
)

/**
 * 进度使用 0 到 1；点击、拖动结束或键盘松开时确认，取消时丢弃预览。
 * Uses progress from 0 to 1; commits taps, drag releases or key releases, and discards cancelled previews.
 */
@Composable
fun AppContinuousSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    onValueChangeCancelled: () -> Unit,
    colors: AppSliderColors,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ContinuousSlider(value, onValueChange, onValueChangeFinished, onValueChangeCancelled, colors, modifier, enabled)

@Composable
private fun ContinuousSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    onValueChangeCancelled: () -> Unit,
    colors: AppSliderColors,
    modifier: Modifier,
    enabled: Boolean,
    diameter: Dp = ProgressThumbRadius * 2,
    onDragStart: () -> Unit = {},
    onDragEnd: () -> Unit = {},
) {
    val fraction = value.coerceIn(0f, 1f)
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val inset = if (glass) diameter * .775f else ProgressThumbRadius
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val interactionSource = remember { MutableInteractionSource() }
    val focusRequester = remember { FocusRequester() }
    val focused by interactionSource.collectIsFocusedAsState()
    val update by rememberUpdatedState(onValueChange)
    val finish by rememberUpdatedState(onValueChangeFinished)
    val cancel by rememberUpdatedState(onValueChangeCancelled)
    var pressed by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var keyboardValue by remember { mutableStateOf<Float?>(null) }

    val gestures = if (enabled) {
        Modifier
            .pointerInput(isRtl, inset) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try {
                            tryAwaitRelease()
                        } finally {
                            pressed = false
                        }
                    },
                    onTap = { position ->
                        keyboardValue = null
                        update(sliderFraction(position.x, size.width.toFloat(), inset.toPx(), isRtl))
                        focusRequester.requestFocus()
                        finish()
                    },
                )
            }
            .pointerInput(isRtl, inset) {
                try {
                    // 横向拖动消费位移，点击检测器会取消，因此一次手势只提交一次。
                    // A horizontal drag consumes motion, cancelling the tap so a gesture commits only once.
                    detectHorizontalDragGestures(
                        onDragStart = {
                            keyboardValue = null
                            dragging = true
                            onDragStart()
                        },
                        onHorizontalDrag = { change, _ ->
                            update(sliderFraction(change.position.x, size.width.toFloat(), inset.toPx(), isRtl))
                        },
                        onDragEnd = {
                            dragging = false
                            focusRequester.requestFocus()
                            finish()
                            onDragEnd()
                        },
                        onDragCancel = {
                            dragging = false
                            cancel()
                            onDragEnd()
                        },
                    )
                } finally {
                    if (dragging) {
                        dragging = false
                        cancel()
                        onDragEnd()
                    }
                }
            }
    } else {
        Modifier
    }
    val thumbColor = if (enabled) colors.thumb else colors.disabledThumb
    val activeColor = if (enabled) colors.activeTrack else colors.disabledActiveTrack
    val inactiveColor = if (enabled) colors.inactiveTrack else colors.disabledInactiveTrack
    val adjustmentRange = 0f..1f

    BoxWithConstraints(
        modifier = modifier
            .widthIn(min = 144.dp)
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, adjustmentRange)
                if (!enabled) {
                    disabled()
                } else {
                    setProgress { target ->
                        val next = target.coerceIn(adjustmentRange)
                        if (!next.isFinite() || next == fraction || dragging) {
                            false
                        } else {
                            keyboardValue = null
                            update(next)
                            finish()
                            true
                        }
                    }
                }
            }
            .focusRequester(focusRequester)
            .onFocusChanged { focus ->
                if (!focus.isFocused && keyboardValue != null) {
                    keyboardValue = null
                    cancel()
                }
            }
            .onKeyEvent { event ->
                if (!enabled || dragging || pressed) return@onKeyEvent false
                val next = adjustedSliderFraction(event.key, keyboardValue ?: fraction, isRtl)
                    ?: return@onKeyEvent false
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        keyboardValue = next
                        update(next)
                        true
                    }
                    KeyEventType.KeyUp -> {
                        if (keyboardValue != null) {
                            keyboardValue = null
                            finish()
                        }
                        true
                    }
                    else -> false
                }
            }
            .focusable(enabled, interactionSource)
            .then(gestures),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (glass) {
            val width = if (constraints.hasBoundedWidth) maxWidth else minWidth
            // A tap glides to its destination. Drags bypass the spring; value callbacks never wait for the animation.
            val position = if (dragging || !enabled) fraction else animateFloatAsState(
                fraction, spring(.86f, 590f, visibilityThreshold = .0005f), label = "sliderPosition",
            ).value.coerceIn(0f, 1f)
            val x = inset + (width - inset * 2).coerceAtLeast(0.dp) * position
            StarGlassBackdrop(
                modifier = Modifier.matchParentSize(),
                background = {
                    Canvas(Modifier.align(Alignment.Center).fillMaxWidth().height(diameter * .57f).glassTrack(inactiveColor)) {
                        val thumb = if (isRtl) size.width - x.toPx() else x.toPx()
                        val stroke = size.height
                        val start = if (isRtl) size.width - stroke / 2 else stroke / 2
                        drawLine(activeColor, Offset(start, center.y), Offset(thumb, center.y), stroke, StrokeCap.Round,
                            alpha = StarGlass.tintAlpha)
                    }
                },
            ) {
                GlassThumb(x, diameter, position, enabled && (pressed || dragging), enabled && focused, thumbColor, slider = true)
            }
            return@BoxWithConstraints
        }
        Canvas(Modifier.matchParentSize()) {
            val inset = ProgressThumbRadius.toPx().coerceAtMost(size.width / 2)
            val start = if (isRtl) size.width - inset else inset
            val end = size.width - start
            val trackStart = Offset(start, center.y)
            val trackEnd = Offset(end, center.y)
            val activeEnd = Offset(start + (end - start) * fraction, center.y)
            val stroke = 4.dp.toPx()
            drawLine(inactiveColor, trackStart, trackEnd, stroke, StrokeCap.Round)
            drawLine(activeColor, trackStart, activeEnd, stroke, StrokeCap.Round)
        }
        val width = if (constraints.hasBoundedWidth) maxWidth else minWidth
        val travel = (width - ProgressThumbRadius * 2).coerceAtLeast(0.dp)
        val interacting = pressed || dragging
        val elevation = when {
            !enabled -> 0.dp
            interacting -> 6.dp
            else -> 1.dp
        }
        Spacer(
            Modifier
                .offset { IntOffset((travel.toPx() * fraction).roundToInt(), 0) }
                .size(ProgressThumbRadius * 2)
                .drawBehind {
                    if (enabled && (interacting || focused)) {
                        drawCircle(thumbColor.copy(alpha = 0.12f), radius = 24.dp.toPx())
                    }
                }
                .surface(CircleShape, thumbColor, elevation = elevation, enabled = enabled),
        )
    }
}

private val ProgressThumbRadius = 10.dp

private fun sliderFraction(x: Float, width: Float, radius: Float, isRtl: Boolean): Float {
    val travel = width - radius * 2
    if (travel <= 0f) return 0f
    val fromStart = if (isRtl) width - x else x
    return ((fromStart - radius) / travel).coerceIn(0f, 1f)
}

private fun adjustedSliderFraction(key: Key, fraction: Float, isRtl: Boolean): Float? {
    val horizontalStep = if (isRtl) -0.01f else 0.01f
    return when (key) {
        Key.DirectionUp -> fraction + 0.01f
        Key.DirectionDown -> fraction - 0.01f
        Key.DirectionRight -> fraction + horizontalStep
        Key.DirectionLeft -> fraction - horizontalStep
        Key.MoveHome -> 0f
        Key.MoveEnd -> 1f
        Key.PageUp -> fraction - 0.1f
        Key.PageDown -> fraction + 0.1f
        else -> return null
    }.coerceIn(0f, 1f)
}
