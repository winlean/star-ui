package com.zxhhyj.ui.basic

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.zxhhyj.starui.tokens.StarGlass
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarSizes
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.abs

/** 进度指示器默认值 / Progress indicator defaults. */
object ProgressIndicatorDefaults {
    val StrokeWidth: Dp = StarSizes.progressStroke
    val CircularDiameter: Dp = StarSizes.progressIndicator
}

/**
 * 不确定进度圆环，参数与 Material 2 的 CircularProgressIndicator 一致。
 * Indeterminate circular progress with Material 2's CircularProgressIndicator parameters.
 */
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = StarTheme.colors.primary,
    strokeWidth: Dp = ProgressIndicatorDefaults.StrokeWidth,
) {
    val transition = rememberInfiniteTransition(label = "circularProgress")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "circularProgressAngle",
    )
    ProgressArc(modifier, color, strokeWidth, progress = null) { angle }
}

/**
 * 确定进度圆环，参数与 Material 2 的 CircularProgressIndicator(progress) 一致。
 * Determinate circular progress with Material 2's CircularProgressIndicator(progress) parameters.
 */
@Composable
fun CircularProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = StarTheme.colors.primary,
    strokeWidth: Dp = ProgressIndicatorDefaults.StrokeWidth,
) {
    ProgressArc(modifier, color, strokeWidth, progress) { 0f }
}

@Composable
private fun ProgressArc(modifier: Modifier, color: Color, strokeWidth: Dp, progress: Float?, rotation: () -> Float) {
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val track = if (glass) StarTheme.colors.onSurface.copy(alpha = .12f * color.alpha) else Color.Transparent
    val rim = if (glass) remember {
        Brush.linearGradient(
            0f to Color.White, .36f to Color.White.copy(.24f),
            .65f to Color.Black.copy(.16f), 1f to Color.White.copy(StarGlass.rimAlpha),
        )
    } else null
    val indicator = if (glass) modifier.progressState(progress) else modifier
    val amount = animatedProgress(progress, glass)
    val layer = if (glass) LocalGlassLayer.current else null
    val optics = if (layer == null) Modifier else Modifier.drawWithCache {
        val radius = size.minDimension * .5f
        val center = Offset(size.width / 2f, size.height / 2f)
        val ring = Path().apply {
            fillType = PathFillType.EvenOdd
            addOval(Rect(center, radius))
            addOval(Rect(center, (radius - strokeWidth.toPx()).coerceAtLeast(0f)))
        }
        onDrawWithContent { clipPath(ring) { this@onDrawWithContent.drawContent() } }
    }.then(layer.sample(CircleShape, clear = true))
    Canvas(indicator.size(ProgressIndicatorDefaults.CircularDiameter).then(optics)) {
        val stroke = strokeWidth.toPx()
        val diameter = (size.minDimension - stroke).coerceAtLeast(0f)
        val start = rotation() - 90f
        val sweep = if (progress == null) 270f else 360f * (amount?.value ?: progress.coerceIn(0f, 1f))
        val origin = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        if (rim != null) {
            drawCircle(track, radius = diameter / 2f, style = Stroke(width = stroke))
            drawCircle(rim, radius = diameter / 2f, alpha = .44f * color.alpha, style = Stroke(width = stroke * .5f))
            if (sweep == 0f) return@Canvas
        }
        drawArc(
            color = color,
            startAngle = start,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = origin,
            size = Size(diameter, diameter),
            style = Stroke(width = stroke, cap = if (glass) StrokeCap.Round else StrokeCap.Butt),
            alpha = if (glass) StarGlass.tintAlpha else 1f,
        )
        if (rim != null) {
            // 沿弧线外沿反光，圆心保持透明。 / Catch light along the outer lip, not across the empty center.
            val inset = stroke * .22f
            val width = diameter + 2f * inset
            drawArc(rim, start, sweep, false, origin - Offset(inset, inset), Size(width, width),
                alpha = color.alpha, style = Stroke(width = stroke * .4f, cap = StrokeCap.Round))
        }
    }
}

/**
 * 确定进度条，参数与 Material 2 的 LinearProgressIndicator 一致。
 * Determinate linear progress with Material 2's LinearProgressIndicator parameters.
 */
@Composable
fun LinearProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = StarTheme.colors.primary,
    backgroundColor: Color = StarTheme.colors.disabledContainer,
    strokeWidth: Dp = ProgressIndicatorDefaults.StrokeWidth,
) {
    ProgressBar(modifier, color, backgroundColor, strokeWidth, progress) { 0f }
}

/**
 * 不确定进度条重载 / Indeterminate linear progress overload.
 */
@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = StarTheme.colors.primary,
    backgroundColor: Color = StarTheme.colors.disabledContainer,
    strokeWidth: Dp = ProgressIndicatorDefaults.StrokeWidth,
) {
    val transition = rememberInfiniteTransition(label = "linearProgress")
    val fraction by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "linearProgressFraction",
    )
    ProgressBar(modifier, color, backgroundColor, strokeWidth, progress = null) { fraction }
}

@Composable
private fun ProgressBar(
    modifier: Modifier,
    color: Color,
    backgroundColor: Color,
    strokeWidth: Dp,
    progress: Float?,
    phase: () -> Float,
) {
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val bar = modifier.fillMaxWidth().height(strokeWidth)
    val amount = animatedProgress(progress, glass)
    Canvas(if (glass) bar.progressState(progress).glassTrack(backgroundColor) else bar) {
        val radius = CornerRadius(size.height / 2f)
        if (!glass) drawRoundRect(color = backgroundColor, cornerRadius = radius)
        val barWidth = size.width * (amount?.value ?: progress?.coerceIn(0f, 1f) ?: .4f)
        val start = if (progress == null) (size.width + barWidth) * phase() - barWidth else 0f
        val left = if (glass && layoutDirection == LayoutDirection.Rtl) size.width - start - barWidth else start
        drawRoundRect(
            color = color,
            topLeft = Offset(left, 0f),
            size = Size(barWidth, size.height),
            cornerRadius = radius,
            alpha = if (glass) StarGlass.tintAlpha else 1f,
        )
    }
}

private fun Modifier.progressState(progress: Float?): Modifier =
    if (progress == null) progressSemantics() else progressSemantics(progress)

/** Interpolate discrete jumps, not the small updates from dragging or playback. Semantics keep the actual value. */
@Composable
private fun animatedProgress(progress: Float?, glass: Boolean) = if (!glass || progress == null) null else {
    val target = progress.coerceIn(0f, 1f)
    val amount = remember { Animatable(target) }
    LaunchedEffect(target) {
        if (abs(target - amount.value) < .075f) amount.snapTo(target)
        else amount.animateTo(target, tween(230))
    }
    amount
}
