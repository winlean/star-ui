package com.zxhhyj.ui.basic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.lerp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.ProvideTextStyle
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarOpacity
import com.zxhhyj.ui.theme.StarTheme

/**
 * 透明描边输入框：聚焦或已有内容时，标签浮到描边缺口；由 Foundation 管理编辑与选择。
 * Transparent outlined field; its label floats into the notch when focused or filled. Foundation handles editing and selection.
 * 本地化校验信息可通过 [errorMessage] 提供。 / Supply localized validation copy through [errorMessage].
 */
@Composable
fun AppOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = StarTheme.typography.body.copy(letterSpacing = 0.5.sp),
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String = "Invalid input",
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    shape: Shape = StarTheme.shapes.input,
    interactionSource: MutableInteractionSource? = null,
) {
    val interactions = interactionSource ?: remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val hasText = remember(value, visualTransformation) {
        visualTransformation.filter(AnnotatedString(value)).text.isNotEmpty()
    }
    val colors = StarTheme.colors
    val inset = StarTheme.spacing.lg
    val notchPadding = StarTheme.spacing.xs
    val labelFloats = focused || hasText
    val labelProgress by animateFloatAsState(if (label != null && labelFloats) 1f else 0f, tween(150))
    val subduedColor = colors.onSurface.copy(alpha = 0.60f)
    val disabledColor = colors.onSurface.copy(alpha = StarOpacity.disabled)
    val activeColor = colors.primary.copy(alpha = 0.87f)
    val labelColor by animateColorAsState(
        targetValue = when {
            !enabled -> disabledColor
            isError && labelFloats -> colors.error
            focused -> activeColor
            else -> subduedColor
        },
        animationSpec = tween(150),
    )
    val placeholderVisible = !hasText && (label == null || (focused && labelProgress == 1f))
    val inputColor = LocalContentColor.current.let { if (enabled) it else it.copy(alpha = StarOpacity.disabled) }
    val expandedLabelStyle = StarTheme.typography.body
    val floatingLabelStyle = StarTheme.typography.micro

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .then(if (label != null) Modifier.semantics(mergeDescendants = true) {} else Modifier)
            .then(if (isError) Modifier.semantics { error(errorMessage) } else Modifier)
            .defaultMinSize(minWidth = 280.dp),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = TextStyle(color = inputColor, fontFamily = expandedLabelStyle.fontFamily).merge(textStyle),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        interactionSource = interactions,
        cursorBrush = SolidColor(if (isError) colors.error else colors.primary),
        decorationBox = { innerTextField ->
            var labelSize by remember { mutableStateOf(IntSize.Zero) }
            Layout(
                content = {
                    // Only cut the rim. The frosted face continues behind the floating label.
                    val notch = Modifier.drawWithContent {
                        val notchWidth = (labelSize.width + notchPadding.toPx() * 2) * labelProgress
                        if (notchWidth > 0f && labelSize.width > 0) {
                            val start = inset.toPx() - notchPadding.toPx()
                            val end = start + notchWidth
                            val left = if (layoutDirection == LayoutDirection.Ltr) start else size.width - end
                            val right = if (layoutDirection == LayoutDirection.Ltr) end else size.width - start
                            clipRect(left, 0f, right, labelSize.height / 2f, ClipOp.Difference) {
                                this@drawWithContent.drawContent()
                            }
                        } else {
                            drawContent()
                        }
                    }
                    val face = if (StarTheme.material == StarMaterial.LiquidGlass) {
                        Modifier.glassField(shape, interactions, focused, enabled, isError, notch)
                    } else {
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                enabled && isError -> colors.error
                                enabled && focused -> activeColor
                                else -> disabledColor
                            },
                            animationSpec = tween(150),
                        )
                        notch.border(StarTheme.sizes.border, borderColor, shape)
                    }
                    Box(Modifier.layoutId(OutlinePart.Border).then(face))
                    Box(
                        modifier = Modifier.layoutId(OutlinePart.Editor),
                        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                        propagateMinConstraints = true,
                    ) {
                        if (placeholderVisible && placeholder != null) {
                            CompositionLocalProvider(LocalContentColor provides if (enabled) subduedColor else disabledColor) {
                                placeholder()
                            }
                        }
                        innerTextField()
                    }
                    if (label != null) {
                        Box(Modifier.layoutId(OutlinePart.Label).onSizeChanged { labelSize = it }) {
                            CompositionLocalProvider(LocalContentColor provides labelColor) {
                                ProvideTextStyle(lerp(expandedLabelStyle, floatingLabelStyle, labelProgress), label)
                            }
                        }
                    }
                },
            ) { measurables, constraints ->
                val pad = inset.roundToPx().coerceAtMost(constraints.maxWidth / 2)
                val innerConstraints = constraints.copy(minHeight = 0).offset(horizontal = -2 * pad)
                val labelPlaceable = measurables.firstOrNull { it.layoutId == OutlinePart.Label }
                    ?.measure(innerConstraints.copy(minWidth = 0))
                val labelHeight = labelPlaceable?.height ?: 0
                val labelHalfHeight = labelHeight / 2
                // 给浮动标签留出描边上方的空间，大字体时允许其扩展。 / Reserve space above the outline for the label, including at large font scales.
                val overhang = if (labelPlaceable == null) 0 else {
                    maxOf(8.sp.roundToPx(), lerp(0, labelHalfHeight, labelProgress)).coerceAtMost(constraints.maxHeight)
                }
                val topPad = lerp(pad, maxOf(pad, labelHalfHeight), labelProgress)
                val editor = measurables.first { it.layoutId == OutlinePart.Editor }
                    .measure(innerConstraints.offset(vertical = -(overhang + topPad + pad)))
                val width = constraints.constrainWidth(maxOf(editor.width, labelPlaceable?.width ?: 0) + 2 * pad)
                val innerHeight = maxOf(editor.height, lerp(labelHeight, 0, labelProgress))
                val height = constraints.constrainHeight(overhang + maxOf(56.dp.roundToPx(), innerHeight + topPad + pad))
                val outlineHeight = height - overhang
                val border = measurables.first { it.layoutId == OutlinePart.Border }
                    .measure(Constraints.fixed(width, outlineHeight))
                layout(width, height) {
                    border.placeRelative(0, overhang)
                    val editorY = if (singleLine) maxOf(topPad, (outlineHeight - editor.height) / 2) else topPad
                    editor.placeRelative(pad, overhang + editorY.coerceAtMost((outlineHeight - editor.height).coerceAtLeast(0)))
                    labelPlaceable?.let {
                        val restingY = if (singleLine) (outlineHeight - it.height) / 2 else pad
                        val labelY = lerp(restingY, -labelHalfHeight, labelProgress)
                        it.placeRelative(pad, (overhang + labelY).coerceAtLeast(0))
                    }
                }
            }
        },
    )
}

private enum class OutlinePart { Border, Editor, Label }
