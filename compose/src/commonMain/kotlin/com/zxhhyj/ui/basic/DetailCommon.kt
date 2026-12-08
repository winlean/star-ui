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
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.adaptiveContentHorizontalPadding

/** Detail stats row with a value above its label. */
@Composable
fun DetailStats(vararg stats: Pair<String, String>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        stats.forEach { (value, label) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(value, color = StarTheme.colors.onSurface, style = StarTheme.typography.detailTitle)
                Text(label, color = StarTheme.colors.onSurfaceVariant, style = StarTheme.typography.micro)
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
        color = StarTheme.colors.primary,
        style = StarTheme.typography.labelStrong,
    )
}
