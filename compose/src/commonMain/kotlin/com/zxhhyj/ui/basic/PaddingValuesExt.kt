package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection

/**
 * 合并外层页面 padding 与 AppScaffold 的标题栏 padding。
 * Combine outer page padding with the top-bar padding supplied by AppScaffold.
 */
@Composable
operator fun PaddingValues.plus(other: PaddingValues): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateLeftPadding(direction) + other.calculateLeftPadding(direction),
        top = calculateTopPadding() + other.calculateTopPadding(),
        end = calculateRightPadding(direction) + other.calculateRightPadding(direction),
        bottom = calculateBottomPadding() + other.calculateBottomPadding(),
    )
}
