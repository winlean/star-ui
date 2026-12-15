package com.zxhhyj.ui.basic.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.basic.AppSlider
import com.zxhhyj.ui.basic.secondaryContentColor

@Composable
fun ItemSlider(
    text: @Composable () -> Unit,
    subText: @Composable () -> Unit,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f, // 新添加的值范围参数
    onDragStart: () -> Unit = {},
    onDragEnd: () -> Unit = {},
    enabled: Boolean = true,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = StarTheme.spacing.lg,
                vertical = StarTheme.sizes.itemVerticalPadding
            ),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            CompositionLocalProvider(
                LocalTextStyle provides StarTheme.typography.caption,
                LocalContentColor provides secondaryContentColor(enabled)
            ) {
                text()
                subText()
            }
        }
        Spacer(modifier = Modifier.height(StarTheme.sizes.itemVerticalPadding))
        AppSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            onDragStart = onDragStart,
            onDragEnd = onDragEnd,
            enabled = enabled
        )
    }
}
