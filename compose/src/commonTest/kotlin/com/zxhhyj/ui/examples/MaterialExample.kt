package com.zxhhyj.ui.examples

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zxhhyj.ui.basic.AppSlider
import com.zxhhyj.ui.basic.AppSwitch
import com.zxhhyj.ui.basic.Button
import com.zxhhyj.ui.basic.ButtonDefaults
import com.zxhhyj.ui.basic.Card
import com.zxhhyj.ui.basic.StarGlassBackdrop
import com.zxhhyj.ui.basic.StarSegmentedControl
import com.zxhhyj.ui.basic.Text
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.roundToInt
import kotlin.math.sin

/** 同一个背景上的实体控件。拖动位置或播放时，只有背景动，镜片和文字不跟随。 */
@Composable
internal fun MaterialExample(onSelect: (StarMaterial) -> Unit) {
    var position by rememberSaveable { mutableFloatStateOf(.4f) }
    var playing by rememberSaveable { mutableStateOf(false) }
    var scene by rememberSaveable { mutableIntStateOf(0) }
    var gap by rememberSaveable { mutableFloatStateOf(10f) }
    var match by rememberSaveable { mutableStateOf(false) }
    val palette = remember { listOf(Color(0xFF2763FF), Color(0xFF00A67C), Color(0xFF8C42F9), Color(0xFFFF5127), Color(0xFFDC2174)) }
    var left by rememberSaveable { mutableIntStateOf(0) }
    var right by rememberSaveable { mutableIntStateOf(3) }
    var phase by remember { mutableFloatStateOf(0f) }
    val spacing = StarTheme.spacing
    val colors = StarTheme.colors
    val names = listOf("Grid", "Vinyl", "Spectrum")
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            phase += (now - last).coerceAtMost(100_000_000L) / 1_000_000_000f
            last = now
        }
    }
    val artwork: @Composable (Modifier) -> Unit = { modifier ->
        StarGlassBackdrop(
            modifier = modifier.height(256.dp).clip(RoundedCornerShape(22.dp)),
            background = {
                MaterialArtwork(scene, position = { position }, phase = { phase })
            },
        ) {
            BoxWithConstraints(Modifier.align(Alignment.Center).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val diameter = if (maxWidth < 340.dp) 48.dp else 60.dp
                val width = minOf(144.dp, (maxWidth - (diameter + gap.dp) * 2 - 16.dp).coerceAtLeast(76.dp))
                val primary by animateColorAsState(palette[left], tween(550), label = "leftColour")
                val secondary by animateColorAsState(palette[if (match) left else right], tween(550), label = "rightColour")
                val ink = if (match) Color.White else colors.onSurface
                Row(horizontalArrangement = Arrangement.spacedBy(gap.dp), verticalAlignment = Alignment.CenterVertically) {
                    ColourButton(true, primary, Modifier.size(diameter)) { left = (left + 1) % palette.size }
                    Button(
                        onClick = { playing = !playing }, modifier = Modifier.size(width, diameter),
                        colors = if (match) ButtonDefaults.buttonColors(primary, ink)
                            else ButtonDefaults.clearButtonColors(tint = if (scene == 0) .08f else .48f),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Canvas(Modifier.size(17.dp)) {
                            if (playing) {
                                drawRect(ink, size = Size(size.width * .32f, size.height))
                                drawRect(ink, Offset(size.width * .68f, 0f), Size(size.width * .32f, size.height))
                            } else {
                                drawPath(Path().apply { moveTo(0f, 0f); lineTo(size.width, center.y); lineTo(0f, size.height); close() }, ink)
                            }
                        }
                        Spacer(Modifier.width(spacing.sm))
                        Text(if (playing) "Pause" else "Play", style = StarTheme.typography.bodyMedium, fontSize = 20.sp)
                    }
                    ColourButton(false, secondary, Modifier.size(diameter)) {
                        if (match) left = (left + 1) % palette.size else right = (right + 1) % palette.size
                    }
                }
            }
            Text("Pull the middle button · Tap a side to recolour", style = StarTheme.typography.caption,
                color = colors.onSurface, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                    .background(colors.surface.copy(.9f), RoundedCornerShape(12.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
        }
    }
    val controls: @Composable () -> Unit = {
        Column(Modifier.fillMaxSize().padding(spacing.xxl),
            verticalArrangement = Arrangement.SpaceBetween) {
            StarSegmentedControl(names.indices.toList(), scene, { scene = it }) { names[it] }
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Button gap", style = StarTheme.typography.bodyMedium)
                    Text("${gap.roundToInt()} dp", color = colors.onSurfaceVariant)
                }
                AppSlider(gap / 24f, { gap = it * 24f }, modifier = Modifier.fillMaxWidth().height(36.dp), thumbSize = 21.dp,
                    inactiveTrackColor = colors.onSurface.copy(.12f))
            }
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Position", style = StarTheme.typography.bodyMedium)
                    Text("${(position * 100).roundToInt()}%", color = colors.onSurfaceVariant)
                }
                AppSlider(position, { position = it }, modifier = Modifier.fillMaxWidth().height(36.dp), thumbSize = 21.dp,
                    inactiveTrackColor = colors.onSurface.copy(.12f))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("Match", style = StarTheme.typography.bodyMedium)
                    AppSwitch(checked = match, onCheckedChange = { match = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("Motion", style = StarTheme.typography.bodyMedium)
                    AppSwitch(checked = playing, onCheckedChange = { playing = it })
                }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Material", style = StarTheme.typography.bodyMedium)
            StarSegmentedControl(StarMaterial.entries, StarTheme.material, onSelect, Modifier.width(224.dp)) {
                if (it == StarMaterial.LiquidGlass) "Liquid Glass" else "Classic"
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 684.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
                    artwork(Modifier.weight(1.15f))
                    Card(Modifier.weight(1f).height(256.dp), shape = RoundedCornerShape(22.dp), content = controls)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    artwork(Modifier.fillMaxWidth())
                    Card(Modifier.fillMaxWidth().height(256.dp), shape = RoundedCornerShape(22.dp), content = controls)
                }
            }
        }
    }
}

// Position and phase invalidate the drawing, not the cached gradients, paths or brushes.
@Composable
private fun MaterialArtwork(scene: Int, position: () -> Float, phase: () -> Float) {
    val colors = StarTheme.colors
    Spacer(Modifier.fillMaxSize().background(colors.surface).drawWithCache {
        val travel = 64.dp.toPx()
        fun offset() = (position() - .5f) * size.width * .8f + sin(phase()) * travel
        if (scene == 0) {
            val pitch = 36.dp.toPx()
            val line = 1.dp.toPx()
            val grid = colors.onSurface.copy(alpha = .17f)
            val fade = Brush.radialGradient(listOf(grid, grid, Color.Transparent), radius = size.maxDimension * .54f)
            onDrawBehind {
                val shift = offset() % pitch
                for (i in -12..12) {
                    val x = center.x + i * pitch + shift
                    val y = center.y + (i + .32f) * pitch
                    if (x >= -line && x <= size.width + line) drawLine(fade, Offset(x, 0f), Offset(x, size.height), line)
                    if (y >= -line && y <= size.height + line) drawLine(fade, Offset(0f, y), Offset(size.width, y), line)
                }
            }
        } else {
            val ink = Brush.linearGradient(listOf(Color(0xFF21C9D2), Color(0xFF4379FF), Color(0xFF9355FF), Color(0xFFFF597A), Color(0xFFFFC658)))
            if (scene == 1) {
                val thin = Stroke(2.5.dp.toPx())
                val thick = Stroke(5.dp.toPx())
                val radii = FloatArray(26) { (46 + it * 7).dp.toPx() }
                onDrawBehind {
                    val origin = Offset(center.x + offset() - 61.dp.toPx(), center.y + 102.dp.toPx())
                    for (i in radii.indices) {
                        drawCircle(ink, radii[i], origin, alpha = if (colors.isDark) .76f else .86f,
                            style = if (i in 9..14) thick else thin)
                    }
                }
            } else {
                val wave = Path()
                val stroke = Stroke(2.dp.toPx())
                val amplitude = size.height * .85f
                onDrawBehind {
                    val x = center.x + offset()
                    for (i in -9..9) {
                        val y = center.y + i * 6.dp.toPx()
                        wave.rewind()
                        wave.moveTo(0f, y)
                        wave.cubicTo(x, y - amplitude, x, y + amplitude, size.width, y)
                        drawPath(wave, ink, style = stroke)
                    }
                }
            }
        }
    })
}

@Composable
private fun ColourButton(left: Boolean, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(onClick = onClick,
        modifier = modifier.semantics { contentDescription = if (left) "Change left colour" else "Change right colour" },
        contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.buttonColors(color, Color.White)) {
        Canvas(Modifier.size(22.dp)) {
            val radius = size.width * .17f
            for (i in 0..2) {
                val x = if (i == 0) .5f else if (i == 1) .25f else .75f
                drawCircle(Color.White, radius, Offset(size.width * x, size.height * if (i == 0) .24f else .69f))
            }
        }
    }
}
