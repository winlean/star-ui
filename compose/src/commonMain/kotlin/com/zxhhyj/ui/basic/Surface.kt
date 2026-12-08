package com.zxhhyj.ui.basic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarElevation
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.contentColorFor

/**
 * 基础容器，参数与 Material 2 的 Surface 保持一致。
 * Basic container with the same parameters as Material 2's Surface.
 */
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = StarTheme.colors.surface,
    contentColor: Color = contentColorFor(color),
    border: BorderStroke? = null,
    elevation: Dp = StarElevation.none,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.surface(shape, color, border, elevation),
        propagateMinConstraints = true,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor, content = content)
    }
}

/** 供 Surface/Card/Button 共用的背景层：阴影 → 背景 → 描边 → 裁剪。 / Shared background layer: shadow → background → border → clip. */
internal fun Modifier.surface(
    shape: Shape,
    backgroundColor: Color,
    border: BorderStroke?,
    elevation: Dp,
): Modifier {
    var modifier = this
    if (elevation > 0.dp) {
        modifier = modifier.shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
        )
    }
    if (border != null) {
        modifier = modifier.border(border = border, shape = shape)
    }
    return modifier
        .background(color = backgroundColor, shape = shape)
        .clip(shape)
}
