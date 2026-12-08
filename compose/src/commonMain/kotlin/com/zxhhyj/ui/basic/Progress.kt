package com.zxhhyj.ui.basic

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.zxhhyj.ui.theme.StarSizes
import com.zxhhyj.ui.theme.StarTheme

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
    Canvas(modifier = modifier.size(ProgressIndicatorDefaults.CircularDiameter)) {
        val stroke = strokeWidth.toPx()
        val diameter = (size.minDimension - stroke).coerceAtLeast(0f)
        drawArc(
            color = color,
            startAngle = angle - 90f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f),
            size = Size(diameter, diameter),
            style = Stroke(width = stroke),
        )
    }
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
    Canvas(modifier = modifier.size(ProgressIndicatorDefaults.CircularDiameter)) {
        val stroke = strokeWidth.toPx()
        val diameter = (size.minDimension - stroke).coerceAtLeast(0f)
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f),
            size = Size(diameter, diameter),
            style = Stroke(width = stroke),
        )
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
    Canvas(modifier = modifier.fillMaxWidth().height(strokeWidth)) {
        val radius = CornerRadius(size.height / 2f)
        drawRoundRect(color = backgroundColor, cornerRadius = radius)
        val fraction = progress.coerceIn(0f, 1f)
        drawRoundRect(
            color = color,
            size = Size(size.width * fraction, size.height),
            cornerRadius = radius,
        )
    }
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
    Canvas(modifier = modifier.fillMaxWidth().height(strokeWidth)) {
        val radius = CornerRadius(size.height / 2f)
        drawRoundRect(color = backgroundColor, cornerRadius = radius)
        val barWidth = size.width * 0.4f
        val start = (size.width + barWidth) * fraction - barWidth
        drawRoundRect(
            color = color,
            topLeft = Offset(start, 0f),
            size = Size(barWidth, size.height),
            cornerRadius = radius,
        )
    }
}
