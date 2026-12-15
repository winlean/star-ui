package com.zxhhyj.ui.basic.item

import com.zxhhyj.ui.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.zxhhyj.ui.basic.secondaryContentColor

@Composable
fun ItemArrowRight(
    icon: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit,
    subText: @Composable () -> Unit,
    actions: @Composable () -> Unit = {},
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Item(
        icon = icon,
        text = text,
        subText = subText,
        actions = {
            actions()
            Text(
                text = if (LocalLayoutDirection.current == LayoutDirection.Ltr) "›" else "‹",
                color = secondaryContentColor(enabled),
                fontSize = 22.sp,
                fontWeight = FontWeight.Light,
            )
        },
        enabled = enabled,
        onClick = onClick,
    )
}
