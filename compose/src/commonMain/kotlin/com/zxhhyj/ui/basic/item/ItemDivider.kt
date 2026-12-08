package com.zxhhyj.ui.basic.item

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.basic.AppDivider

@Composable
fun ItemDivider() {
    AppDivider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StarTheme.spacing.lg)
    )
}