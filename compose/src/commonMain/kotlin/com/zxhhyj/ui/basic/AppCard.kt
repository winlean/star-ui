package com.zxhhyj.ui.basic

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.contentColorFor

/**
 * Star Music 卡片：沿用 Material 2 Card 的参数，实现使用 Continuous 曲率形状和自绘容器。
 * Star Music card with Material 2's Card parameters, built on continuous-curvature shapes and the
 * app-owned container.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    shape: Shape = StarTheme.shapes.card,
    backgroundColor: Color,
    contentColor: Color = contentColorFor(backgroundColor),
    elevation: Dp = StarTheme.elevation.none,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = shape,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        border = null,
        elevation = elevation,
        content = content,
    )
}
