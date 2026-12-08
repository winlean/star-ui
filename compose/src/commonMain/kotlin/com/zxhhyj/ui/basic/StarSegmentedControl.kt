package com.zxhhyj.ui.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun <T : Any> StarSegmentedControl(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: (T) -> Boolean = { true },
    label: @Composable (T) -> String,
) {
    Row(
        modifier = modifier
            .clip(StarTheme.shapes.segmentTrack)
            .background(StarTheme.colors.surface)
            .padding(StarTheme.spacing.xs)
            .selectableGroup(),
    ) {
        items.forEach { item ->
            val active = item == selected
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(StarTheme.shapes.segment)
                    .background(if (active) StarTheme.colors.background else Color.Transparent)
                    .selectable(selected = active, enabled = enabled(item), role = Role.Tab, onClick = { onSelect(item) })
                    .padding(vertical = StarTheme.sizes.segmentVerticalPadding, horizontal = StarTheme.spacing.xs),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = label(item),
                    color = if (!enabled(item)) StarTheme.colors.onSurfaceDisabled else if (active) StarTheme.colors.primary else StarTheme.colors.onSurfaceVariant,
                    style = if (active) StarTheme.typography.labelStrong else StarTheme.typography.label,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
        }
    }
}
