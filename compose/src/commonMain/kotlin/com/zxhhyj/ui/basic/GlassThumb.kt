package com.zxhhyj.ui.basic

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.zxhhyj.starui.tokens.StarGlass
import com.zxhhyj.ui.theme.StarSizes
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.abs
import kotlin.math.roundToInt

/** 凹槽的上沿背光、下沿反光。进度填色在反光之下，滑块和文字在整个轨道之上。 */
@Composable
internal fun Modifier.glassTrack(color: Color, opacity: Float = StarGlass.surfaceAlpha): Modifier {
    val shape = StarTheme.shapes.pill
    if (color.alpha == 0f) return clip(shape)
    val glint = if (StarTheme.colors.isDark) .5f else .78f
    val backdrop = LocalGlassLayer.current?.sample(shape, clear = true) ?: Modifier.clip(shape)
    return then(backdrop).drawBehind { drawRect(color, alpha = opacity) }.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val lip = Stroke(minOf(StarSizes.border.toPx() * 2f, size.minDimension * .32f))
        val bevel = Brush.verticalGradient(
            0f to Color.Black.copy(.16f), .2f to Color.White.copy(StarGlass.shineAlpha),
            .46f to Color.Transparent, .74f to Color.Black.copy(.06f), 1f to Color.White.copy(.26f),
        )
        val rim = Brush.verticalGradient(
            0f to Color.Black.copy(.2f), .5f to Color.White.copy(.14f), 1f to Color.White.copy(StarGlass.rimAlpha),
        )
        onDrawWithContent {
            drawContent()
            drawRect(bevel, alpha = glint * .58f)
            drawOutline(outline, rim, alpha = glint, style = lip)
        }
    }
}

/** 静止时仅芯部保留滑块原色，周边折射轨道；按压时芯部淡出，露出完整镜片。 */
@Composable
internal fun BoxScope.GlassThumb(
    center: Dp,
    diameter: Dp,
    progress: Float,
    active: Boolean,
    focused: Boolean,
    color: Color = Color.White,
    slider: Boolean = false,
) {
    val lag by animateFloatAsState(progress, spring(1f, 590f), label = "thumbLag")
    val speed = (abs(progress - lag) * if (slider) 8f else 3f).coerceAtMost(1f)
    val open by animateFloatAsState(
        if (active || (!slider && speed > .04f)) 1f else 0f,
        spring(.64f, if (active) 550f else 380f), label = "thumbLens",
    )
    val amount = open.coerceIn(0f, 1.1f)
    val width = diameter * (if (slider) 1.55f + amount * 1.27f else 1f + amount * .79f) * (1f + speed * .14f)
    val height = diameter * (1f + amount * .55f) * (1f - speed * .07f)
    Spacer(
        Modifier.align(Alignment.CenterStart)
            .offset { IntOffset((center - width / 2f).toPx().roundToInt(), 0) }
            .requiredSize(width, height)
            .shadow(3.dp + 1.dp * amount, CircleShape, clip = false)
            .then(if (focused && !active) Modifier.border(1.dp, StarTheme.colors.primary, CircleShape) else Modifier)
            .glassLens(CircleShape, color, opacity = .12f)
            .drawWithCache {
                val radius = (size.height / 2f).coerceAtLeast(.5f)
                val core = Brush.radialGradient(
                    0f to color, .42f to color, .72f to color.copy(alpha = color.alpha * .76f),
                    1f to color.copy(alpha = 0f), radius = radius,
                )
                onDrawBehind {
                    if (amount < 1f) scale(size.width / (radius * 2f), 1f) {
                        drawRect(core, alpha = 1f - amount)
                    }
                }
            },
    )
}
