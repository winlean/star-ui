package com.zxhhyj.ui.basic

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.zxhhyj.ui.theme.LocalContentAlpha
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import com.zxhhyj.ui.theme.StarOpacity
import com.zxhhyj.ui.theme.StarTheme

/**
 * 图标按钮：胶囊裁剪 + 圆角水波纹，禁用时降低内容色透明度。
 * Icon button with a pill clip and bounded ripple; disabled state dims the content color.
 */
@Composable
fun AppIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .clip(StarTheme.shapes.pill)
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val contentAlpha = if (enabled) LocalContentAlpha.current else StarOpacity.disabled
        CompositionLocalProvider(
            LocalContentAlpha provides contentAlpha,
            LocalContentColor provides LocalContentColor.current.copy(alpha = contentAlpha),
            content = content,
        )
    }
}

/** 强调按钮使用成对的 primary/onPrimary，动态浅色主色不再强制白字。 / Accent buttons pair primary/onPrimary instead of forcing white text on light dynamic colors. */
@Composable
fun AppButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = StarTheme.shapes.button,
        contentPadding = PaddingValues(horizontal = StarTheme.spacing.sm),
    ) {
        CompositionLocalProvider(LocalTextStyle provides StarTheme.typography.caption) {
            icon?.invoke()
            text()
        }
    }
}
