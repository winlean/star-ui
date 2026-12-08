package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zxhhyj.ui.theme.StarTheme

@Composable
fun YesNoDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    title: String,
    positive: @Composable () -> Unit,
    negative: @Composable () -> Unit,
    neutral: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        AppCard(backgroundColor = StarTheme.colors.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = StarTheme.spacing.lg,
                        vertical = StarTheme.sizes.itemVerticalPadding
                    ), verticalArrangement = Arrangement.spacedBy(StarTheme.sizes.itemVerticalPadding)
            ) {
                Text(
                    text = title,
                    color = StarTheme.colors.primary,
                    style = StarTheme.typography.body
                )
                content.invoke(this)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides StarTheme.colors.primary,
                        LocalTextStyle provides StarTheme.typography.body
                    ) {
                        neutral?.invoke()
                        Spacer(modifier = Modifier.weight(1.0f))
                        negative.invoke()
                        positive.invoke()
                    }
                }
            }
        }
    }
}