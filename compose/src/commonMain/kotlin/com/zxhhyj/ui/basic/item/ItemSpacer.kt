package com.zxhhyj.ui.basic.item

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun ItemSpacer() {
    Spacer(modifier = Modifier.height(StarTheme.sizes.itemVerticalPadding))
}