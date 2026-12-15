package com.zxhhyj.ui.examples

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.basic.AppSearchTextField
import com.zxhhyj.ui.basic.Button
import com.zxhhyj.ui.basic.ButtonDefaults
import com.zxhhyj.ui.basic.Card
import com.zxhhyj.ui.basic.SettingsChoiceRow
import com.zxhhyj.ui.basic.StarGlassBackdrop
import com.zxhhyj.ui.basic.Text
import com.zxhhyj.ui.basic.item.ItemCheckbox
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme

internal val wallpaperNames = listOf("Iris", "Lagoon", "Sunset")
private val tints = listOf(
    listOf(Color(0xFF499AFF), Color(0xFF9E75FF), Color(0xFFF979AD)),
    listOf(Color(0xFF10BAAC), Color(0xFF52B2FF), Color(0xFF9C82FF)),
    listOf(Color(0xFFFFB039), Color(0xFFFF8088), Color(0xFF9474FF)),
)

/** This is just the gallery's wallpaper, not part of the default theme. */
@Composable
internal fun GalleryWallpaper(
    index: Int, waves: Boolean, intensity: Float = .75f, preview: Boolean = false,
    content: (@Composable () -> Unit)? = null,
) {
    val visible = preview || StarTheme.material != StarMaterial.Classic
    val colors = StarTheme.colors
    val palette = tints[index].map { animateColorAsState(it, tween(380), label = "wallpaperTint") }
    val base by animateColorAsState(colors.background, tween(230), label = "wallpaperBase")
    val waveAlpha by animateFloatAsState(if (waves) 1f else 0f, tween(290), label = "wallpaperWaves")
    val wallpaper: DrawScope.() -> Unit = {
        drawRect(base)
        val w = size.width
        val h = size.height
        val wash = Brush.linearGradient(palette.map { it.value }, Offset(0f, .55f * h), Offset(w, .3f * h))
        val contrast = if (preview) 2.2f else intensity / .75f
        drawRect(wash, alpha = contrast * if (colors.isDark) .12f else .14f)
        if (waveAlpha > 0f) {
            // Fine edges across the cards make the refraction visible while scrolling.
            for (i in 0..4) {
                val dy = h * i * .085f
                val path = Path().apply {
                    moveTo(0f, .36f * h + dy)
                    cubicTo(.34f * w, .03f * h + dy, .4f * w, 1.25f * h - dy * .35f, w, .18f * h + dy)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path, wash, alpha = waveAlpha * contrast * if (colors.isDark) .08f else .12f)
                drawPath(path, Color.White.copy(alpha = waveAlpha * if (colors.isDark) .12f else .35f), style = Stroke(1.dp.toPx()))
            }
        }
    }
    if (content == null) return Canvas(Modifier.fillMaxSize(), onDraw = wallpaper)
    // The target preference alone does not identify intermediate animation frames.
    val stable = visible && !colors.isDark && base == colors.background && waveAlpha == (if (waves) 1f else 0f) &&
        palette.indices.all { palette[it].value == tints[index][it] }
    StarGlassBackdrop(
        backgroundKey = if (stable) listOf(index, waves, intensity, base) else null,
        background = { if (visible) Canvas(Modifier.fillMaxSize(), onDraw = wallpaper) },
        modifier = Modifier.fillMaxSize(),
    ) { content() }
}

@Composable
internal fun GalleryIcon(index: Int) {
    val ink = LocalContentColor.current
    Canvas(Modifier.size(20.dp)) {
        val u = size.width / 20
        val stroke = Stroke(1.65f * u, cap = StrokeCap.Round)
        when (index) {
            0 -> repeat(4) { i ->
                drawRoundRect(ink, Offset(2f + i % 2 * 9.5f, 2f + i / 2 * 9.5f) * u,
                    Size(6.5f, 6.5f) * u, CornerRadius(2f * u), style = stroke)
            }
            1 -> repeat(2) { i ->
                val y = (6 + 8 * i) * u
                val x = (7 + 6 * i) * u
                drawCircle(ink, 2.5f * u, Offset(x, y), style = stroke)
                drawLine(ink, Offset(2f * u, y), Offset(x - 2.5f * u, y), stroke.width, stroke.cap)
                drawLine(ink, Offset(x + 2.5f * u, y), Offset(18f * u, y), stroke.width, stroke.cap)
            }
            else -> repeat(3) { i ->
                val y = (4 + 6 * i) * u
                drawCircle(ink, u, Offset(3f * u, y))
                drawLine(ink, Offset(7f * u, y), Offset(18f * u, y), stroke.width, stroke.cap)
            }
        }
    }
}

@Composable
internal fun SearchIcon() {
    val icon = LocalContentColor.current
    Canvas(Modifier.size(20.dp)) {
        drawCircle(icon, size.width * .32f, center * .84f, style = Stroke(1.8.dp.toPx()))
        drawLine(icon, center * 1.3f, center * 1.84f, 1.8.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
internal fun GalleryControls(
    wallpaper: Int, onWallpaper: (Int) -> Unit, waves: Boolean, onWaves: (Boolean) -> Unit,
    onDialog: () -> Unit, onSheet: () -> Unit,
) {
    var search by rememberSaveable { mutableStateOf("") }
    val query = search.trim()
    val actions = buildList {
        if ("Alert Dialog".contains(query, ignoreCase = true)) add("Dialog" to onDialog)
        if ("Sheet".contains(query, ignoreCase = true)) add("Sheet" to onSheet)
    }
    val spacing = StarTheme.spacing
    val inputs: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            AppSearchTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = "Search overlays", leadingIcon = { SearchIcon() })
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                if (actions.isEmpty()) Text("No matches", Modifier.padding(spacing.md))
                actions.forEach { (name, show) ->
                    Button(show, Modifier.weight(1f), colors = ButtonDefaults.clearButtonColors(.48f)) { Text(name) }
                }
            }
        }
    }
    val panel: @Composable (Modifier) -> Unit = { modifier ->
        Card(modifier, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(vertical = spacing.sm)) {
                ItemCheckbox(text = { Text("Background waves") }, subText = {}, checked = waves, onCheckedChange = onWaves)
                SettingsChoiceRow(wallpaperNames.mapIndexed { i, name -> i to name }, wallpaper, onWallpaper,
                    Modifier.padding(horizontal = spacing.md))
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (StarTheme.material == StarMaterial.Classic) {
            inputs(Modifier.fillMaxWidth())
        } else if (maxWidth >= 684.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
                inputs(Modifier.weight(1.15f))
                panel(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                inputs(Modifier.fillMaxWidth())
                panel(Modifier.fillMaxWidth())
            }
        }
    }
}
