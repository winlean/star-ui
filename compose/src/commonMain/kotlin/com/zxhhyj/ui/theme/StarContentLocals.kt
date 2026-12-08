package com.zxhhyj.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/** 当前内容色；Surface/Card/Button 等容器会向下覆盖。 / Current content color; containers such as Surface/Card/Button override it. */
val LocalContentColor = compositionLocalOf { Color.Black }

/** 当前内容透明度，与局部内容色叠加使用。 / Current content alpha, applied on top of the local content color. */
val LocalContentAlpha = compositionLocalOf { 1f }

/** 当前默认文本样式；Text 会把它与显式 style 合并。 / Current default text style; Text merges it with an explicit style. */
val LocalTextStyle = compositionLocalOf { TextStyle.Default }

/**
 * 背景色对应的内容色；背景不属于当前主题色板时返回 [Color.Unspecified]。
 * Content color for a background color; returns [Color.Unspecified] when the background is not part
 * of the current theme palette.
 */
@Composable
fun contentColorFor(backgroundColor: Color): Color {
    val colors = StarTheme.colors
    return when (backgroundColor) {
        colors.primary -> colors.onPrimary
        colors.surface -> colors.onSurface
        colors.background -> colors.onBackground
        colors.error -> colors.onError
        else -> Color.Unspecified
    }
}

/**
 * 向下提供文本样式，并与当前 [LocalTextStyle] 合并；对应 Material 2 的 ProvideTextStyle。
 * Provides a text style merged with the current [LocalTextStyle], mirroring Material 2's ProvideTextStyle.
 */
@Composable
fun ProvideTextStyle(value: TextStyle, content: @Composable () -> Unit) {
    val merged = LocalTextStyle.current.merge(value)
    CompositionLocalProvider(LocalTextStyle provides merged, content = content)
}
