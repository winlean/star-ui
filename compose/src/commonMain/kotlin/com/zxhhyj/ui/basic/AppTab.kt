package com.zxhhyj.ui.basic

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun AppTabRow(
    modifier: Modifier = Modifier,
    tabs: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .padding(
                horizontal = StarTheme.spacing.lg,
                vertical = StarTheme.sizes.itemVerticalPadding
            )
    ) {
        tabs()
    }
}

@Composable
fun AppTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable (ColumnScope.() -> Unit)
) {
    AppCard(
        backgroundColor = if (selected) StarTheme.colors.primary else Color.Transparent,
        shape = StarTheme.shapes.pill
    ) {
        Column(
            modifier
                .heightIn(min = StarTheme.sizes.tabMinHeight)
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = StarTheme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) (if (selected) StarTheme.colors.onPrimary else StarTheme.colors.onSurface) else StarTheme.colors.onSurfaceDisabled,
                LocalTextStyle provides StarTheme.typography.caption
            ) {
                content()
            }
        }
    }

}