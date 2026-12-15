package com.zxhhyj.ui.basic

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme

/** 搜索编辑框消费统一的颜色、排版和几何令牌。 / Search editor consuming shared color, typography, and geometry tokens. */
@Composable
fun AppSearchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colors = StarTheme.colors
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val shape = if (glass) StarTheme.shapes.pill else StarTheme.shapes.input
    val hint = secondaryContentColor(enabled)
    val iconColor = if (glass) hint else colors.onSurfaceVariant
    Row(
        modifier = modifier
            .height(StarTheme.sizes.inputHeight)
            .fieldSurface(shape, interactionSource, enabled)
            .padding(horizontal = StarTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Box(modifier = Modifier.size(StarTheme.sizes.iconDefault), contentAlignment = Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides iconColor) {
                    leadingIcon()
                }
            }
            Spacer(modifier = Modifier.width(StarTheme.spacing.md))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            enabled = enabled,
            singleLine = true,
            textStyle = StarTheme.typography.body.copy(color = if (enabled) colors.onSurface else colors.onSurfaceDisabled),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(text = placeholder, color = hint, style = StarTheme.typography.body)
                    }
                    innerTextField()
                }
            },
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(StarTheme.spacing.sm))
            Box(modifier = Modifier.size(StarTheme.sizes.actionCompact), contentAlignment = Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides iconColor) {
                    trailingIcon()
                }
            }
        }
    }
}
