package com.zxhhyj.ui.theme

import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.zxhhyj.starui.tokens.StarAdaptiveLayout
import com.zxhhyj.starui.tokens.StarAdaptiveLayouts
import com.zxhhyj.starui.tokens.StarWidthClass

/** 窗口宽度档位；与 Material 常见断点兼容，并为完整侧栏保留更高一级断点。 / Window width tiers used by the adaptive app shell. */
enum class AppWindowWidthSizeClass {
    Compact,
    Medium,
    Expanded,
}

/** 当前窗口尺寸及其自适应布局参数。 / Current window dimensions and derived layout values. */
@Immutable
data class AppWindowSize(
    val width: Dp = 390.dp,
    val height: Dp = 840.dp,
) {
    val adaptiveLayout: StarAdaptiveLayout
        get() = StarAdaptiveLayouts.resolve(width.value)

    val widthSizeClass: AppWindowWidthSizeClass
        get() = when (adaptiveLayout.widthClass) {
            StarWidthClass.Compact -> AppWindowWidthSizeClass.Compact
            StarWidthClass.Medium -> AppWindowWidthSizeClass.Medium
            StarWidthClass.Expanded -> AppWindowWidthSizeClass.Expanded
        }

    val isCompact: Boolean
        get() = widthSizeClass == AppWindowWidthSizeClass.Compact

    val isExpanded: Boolean
        get() = widthSizeClass == AppWindowWidthSizeClass.Expanded
}

private val DefaultAppWindowSize = AppWindowSize()

val LocalAppWindowSize = compositionLocalOf { DefaultAppWindowSize }

internal val providedAppWindowSize: AppWindowSize?
    @Composable get() = LocalAppWindowSize.current.takeUnless { it === DefaultAppWindowSize }

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun platformAppWindowSize(): AppWindowSize {
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val size = with(density) { windowInfo.containerSize.toSize().toDpSize() }
    return AppWindowSize(size.width, size.height)
}

/** Uses the enclosing adaptive scope, or the platform window when no scope is present. */
@Composable
fun currentAppWindowSize(): AppWindowSize = providedAppWindowSize ?: platformAppWindowSize()

@Composable
internal fun BoxWithConstraintsScope.availableAppWindowSize(): AppWindowSize {
    if (constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
        return AppWindowSize(maxWidth, maxHeight)
    }
    val window = platformAppWindowSize()
    return AppWindowSize(
        width = if (constraints.hasBoundedWidth) maxWidth else window.width,
        height = if (constraints.hasBoundedHeight) maxHeight else window.height,
    )
}

val currentAdaptiveLayout: StarAdaptiveLayout
    @Composable get() = currentAppWindowSize().adaptiveLayout

/** 页面级水平留白，不随窗口宽度放大组件内部间距。 / Page gutters without inflating component-internal spacing. */
val adaptiveContentHorizontalPadding: Dp
    @Composable get() = currentAdaptiveLayout.gutter.dp
