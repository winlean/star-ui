package com.zxhhyj.ui.basic.item

import com.zxhhyj.ui.basic.Icon
import androidx.compose.runtime.Composable
import com.zxhhyj.ui.resources.Res
import com.zxhhyj.ui.theme.StarTheme
import org.jetbrains.compose.resources.vectorResource
import com.zxhhyj.ui.resources.ic_material_check

@Composable
fun ItemCheckbox(
    icon: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit,
    subText: @Composable () -> Unit,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit),
) {
    Item(icon = icon, text = text, subText = subText, actions = {
        if (checked) {
            Icon(
                // 原为 Icons.Rounded.Check，改用模块内 composeResources 矢量图
                imageVector = vectorResource(Res.drawable.ic_material_check),
                contentDescription = null,
                tint = StarTheme.colors.primary
            )
        }
    }) {
        onCheckedChange.invoke(!checked)
    }
}
