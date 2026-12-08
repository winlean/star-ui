package com.zxhhyj.ui.basic

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun StarImageSurface(
    modifier: Modifier = Modifier,
    shape: Shape = StarTheme.shapes.card,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.clip(shape),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
        content = content,
    )
}

@Composable
fun StarImage(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = StarTheme.shapes.card,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
) {
    StarImageSurface(modifier = modifier, shape = shape) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alignment = alignment,
        )
    }
}
