package com.zxhhyj.ui.basic.item

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.zxhhyj.ui.basic.secondaryContentColor
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun ItemTint(title: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(
                horizontal = StarTheme.spacing.lg,
                vertical = StarTheme.sizes.itemVerticalPadding
            )
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides StarTheme.typography.paragraph,
            LocalContentColor provides secondaryContentColor()
        ) {
            title()
        }
    }
}
