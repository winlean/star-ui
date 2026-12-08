package com.zxhhyj.ui.basic

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.StarTheme

/**
 * 基础分隔线，参数与 Material 2 的 Divider 保持一致。
 * Basic divider with the same parameters as Material 2's Divider.
 */
@Composable
fun Divider(
    modifier: Modifier = Modifier,
    color: Color = StarTheme.colors.outline,
    thickness: Dp = 1.dp,
    startIndent: Dp = 0.dp,
) {
    Canvas(modifier = modifier.fillMaxWidth().height(thickness)) {
        val indent = startIndent.toPx()
        drawRect(
            color = color,
            topLeft = Offset(x = indent, y = 0f),
            size = Size(width = (size.width - indent).coerceAtLeast(0f), height = size.height),
        )
    }
}
