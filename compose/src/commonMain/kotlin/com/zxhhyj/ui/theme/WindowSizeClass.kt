package com.zxhhyj.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.zxhhyj.starui.tokens.StarMaterialWindowBreakpoints

/**
 * 宽度窗口尺寸档位；断点与 Material 3 WindowSizeClass 一致。
 * Width window-size class using the Material 3 WindowSizeClass breakpoints.
 */
enum class WindowWidthSizeClass {
    Compact,
    Medium,
    Expanded,
}

/** 高度窗口尺寸档位；断点与 Material 3 WindowSizeClass 一致。 / Height window-size class. */
enum class WindowHeightSizeClass {
    Compact,
    Medium,
    Expanded,
}

/**
 * 平台窗口尺寸档位：宽度 600/840dp、高度 480/900dp，与 Material 3 WindowSizeClass 完全一致。
 *
 * 这里不额外引入 Material 3（项目仍用 Material 2 稳定版），但尺寸语义与官方 API 对齐；
 * 自适应布局只判断档位，不再散落 `maxWidth >= xxx.dp` 这类业务断点。
 * Platform window-size class with the official Material 3 breakpoints (width 600/840dp, height
 * 480/900dp). Material 3 is not added (the project stays on stable Material 2), but the semantics match
 * the official API so responsive layouts compare classes instead of scattering raw dp thresholds.
 */
@Immutable
class WindowSizeClass private constructor(
    val widthSizeClass: WindowWidthSizeClass,
    val heightSizeClass: WindowHeightSizeClass,
) {

    companion object {

        /** 官方断点：宽度 600/840dp。 / Official width breakpoints: 600/840dp. */
        val WIDTH_MEDIUM = StarMaterialWindowBreakpoints.widthMedium.dp
        val WIDTH_EXPANDED = StarMaterialWindowBreakpoints.widthExpanded.dp

        /** 官方断点：高度 480/900dp。 / Official height breakpoints: 480/900dp. */
        val HEIGHT_MEDIUM = StarMaterialWindowBreakpoints.heightMedium.dp
        val HEIGHT_EXPANDED = StarMaterialWindowBreakpoints.heightExpanded.dp

        fun calculateFromSize(size: DpSize): WindowSizeClass {
            val widthClass = when {
                size.width < WIDTH_MEDIUM -> WindowWidthSizeClass.Compact
                size.width < WIDTH_EXPANDED -> WindowWidthSizeClass.Medium
                else -> WindowWidthSizeClass.Expanded
            }
            val heightClass = when {
                size.height < HEIGHT_MEDIUM -> WindowHeightSizeClass.Compact
                size.height < HEIGHT_EXPANDED -> WindowHeightSizeClass.Medium
                else -> WindowHeightSizeClass.Expanded
            }
            return WindowSizeClass(widthClass, heightClass)
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is WindowSizeClass) return false
        return widthSizeClass == other.widthSizeClass && heightSizeClass == other.heightSizeClass
    }

    override fun hashCode(): Int = 31 * widthSizeClass.hashCode() + heightSizeClass.hashCode()

    override fun toString(): String = "WindowSizeClass($widthSizeClass, $heightSizeClass)"
}

/**
 * 读取**平台窗口**（不是某个面板）的尺寸档位；窗口跨断点时随重组更新。
 * Reads the **platform window** (not a panel) size class and recomposes when it crosses a breakpoint.
 */
@Composable
fun calculateWindowSizeClass(): WindowSizeClass {
    val size = platformAppWindowSize()
    return WindowSizeClass.calculateFromSize(DpSize(size.width, size.height))
}
