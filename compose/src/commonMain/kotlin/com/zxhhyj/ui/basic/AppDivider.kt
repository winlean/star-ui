package com.zxhhyj.ui.basic

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.StarTheme

/**
 * Star Music 分隔线：沿用 Material 2 Divider 的参数。
 * Star Music divider with Material 2's Divider parameters.
 */
@Composable
fun AppDivider(
    modifier: Modifier,
    color: Color = StarTheme.colors.outline,
    thickness: Dp = 1.dp,
    startIndent: Dp = 0.dp,
) {
    Divider(
        modifier = modifier,
        color = color,
        thickness = thickness,
        startIndent = startIndent,
    )
}
