package com.zxhhyj.ui.basic

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.zxhhyj.ui.theme.StarElevation
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.contentColorFor

/**
 * 基础卡片，参数与 Material 2 的 Card 保持一致，内容色和形状来自 StarTheme。
 * Basic card with Material 2's Card parameters; content color and shape come from StarTheme.
 */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = StarTheme.shapes.card,
    backgroundColor: Color = StarTheme.colors.surface,
    contentColor: Color = contentColorFor(backgroundColor),
    border: BorderStroke? = null,
    elevation: Dp = StarElevation.none,
    content: @Composable () -> Unit,
) {
    LayeredSurface(
        modifier = modifier,
        shape = shape,
        color = backgroundColor,
        contentColor = contentColor,
        border = border,
        elevation = elevation,
        content = content,
    )
}
