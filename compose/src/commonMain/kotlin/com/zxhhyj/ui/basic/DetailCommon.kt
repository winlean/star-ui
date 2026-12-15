// Modified from Star Music for Star UI: removed media-specific statistics and resources.
package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.adaptiveContentHorizontalPadding

/** Detail stats row with a value above its label. */
@Composable
fun DetailStats(vararg stats: Pair<String, String>) {
    val glass = StarTheme.material == StarMaterial.LiquidGlass && stats.isNotEmpty()
    val colors = StarTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().then(
            if (glass) Modifier.surface(StarTheme.shapes.input, colors.surface).padding(vertical = StarTheme.spacing.md)
            else Modifier
        ),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        stats.forEach { (value, label) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(value, color = colors.onSurface, style = StarTheme.typography.detailTitle)
                Text(label, color = if (glass) colors.glassLabel() else colors.onSurfaceVariant, style = StarTheme.typography.micro)
            }
        }
    }
}

@Composable
fun DetailSectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(
            horizontal = adaptiveContentHorizontalPadding,
            vertical = StarTheme.spacing.sm,
        ),
        color = secondaryContentColor(accent = true),
        style = StarTheme.typography.labelStrong,
    )
}
