package com.zxhhyj.ui.basic

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * 静默点击：保留点击与无障碍语义，但不绘制水波纹。
 *
 * 用于「封面已经负责显示水波纹、文字区域也要能点」的卡片：封面上的 ripple 贴合封面形状，
 * 文字区域只响应点击，避免整张卡片出现一个矩形水波纹。
 * Silent click: keeps the click and accessibility semantics but paints no ripple. Used by cards whose
 * cover already shows the ripple while the text area stays clickable, so the whole card never gets a
 * rectangular ripple.
 */
@Composable
fun Modifier.silentClickable(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    return clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        onClick = onClick,
    )
}
