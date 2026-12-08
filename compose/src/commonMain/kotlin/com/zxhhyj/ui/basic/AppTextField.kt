package com.zxhhyj.ui.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import com.zxhhyj.ui.theme.LocalTextStyle
import com.zxhhyj.ui.theme.StarTheme

@Composable
private fun TextFieldContainer(
    valueText: String,
    isError: Boolean,
    enabled: Boolean,
    interactionSource: MutableInteractionSource,
    placeholder: (@Composable () -> Unit)?,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    innerTextField: @Composable () -> Unit,
) {
    val colors = StarTheme.colors
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = StarTheme.shapes.input
    val backgroundColor = when {
        !enabled -> colors.disabledContainer
        isError -> colors.errorContainer
        else -> colors.surfaceContainer
    }
    val borderColor = when {
        !enabled || !focused -> Color.Transparent
        isError -> colors.error
        else -> colors.focusRing
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor)
            .border(width = StarTheme.sizes.border, color = borderColor, shape = shape)
            .padding(horizontal = StarTheme.spacing.md, vertical = StarTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Box(modifier = Modifier.width(StarTheme.spacing.sm))
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (valueText.isEmpty() && placeholder != null) {
                placeholder()
            }
            innerTextField()
        }
        if (trailingIcon != null) {
            Box(modifier = Modifier.width(StarTheme.spacing.sm))
            trailingIcon()
        }
    }
}

/** 单行/多行文本输入框（String 版本）/ Single- or multi-line text field (String overload). */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colors = StarTheme.colors
    val localStyle = LocalTextStyle.current
    val bodyStyle = StarTheme.typography.body
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = localStyle.merge(bodyStyle).copy(
            color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
            fontFamily = localStyle.fontFamily ?: bodyStyle.fontFamily,
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(if (isError) colors.error else colors.primary),
        decorationBox = { innerTextField ->
            TextFieldContainer(
                valueText = value,
                isError = isError,
                enabled = enabled,
                interactionSource = interactionSource,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                innerTextField = innerTextField,
            )
        },
    )
}

/** 单行/多行文本输入框（TextFieldValue 版本）/ Single- or multi-line text field (TextFieldValue overload). */
@Composable
fun AppTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions(),
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colors = StarTheme.colors
    val localStyle = LocalTextStyle.current
    val bodyStyle = StarTheme.typography.body
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = localStyle.merge(bodyStyle).copy(
            color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
            fontFamily = localStyle.fontFamily ?: bodyStyle.fontFamily,
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(if (isError) colors.error else colors.primary),
        decorationBox = { innerTextField ->
            TextFieldContainer(
                valueText = value.text,
                isError = isError,
                enabled = enabled,
                interactionSource = interactionSource,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                innerTextField = innerTextField,
            )
        },
    )
}
