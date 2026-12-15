package com.zxhhyj.ui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import com.zxhhyj.ui.basic.GlassButtons
import com.zxhhyj.ui.basic.LocalGlassButtons

/** 材质只影响容器绘制，与亮暗配色无关。 / Material affects container paint independently of the color scheme. */
enum class StarMaterial { Classic, LiquidGlass }

@Immutable
private data class StarThemeValues(
    val colors: StarColorScheme = starLightColorScheme(),
    val typography: StarTextStyles? = null,
    val shapes: StarShapes = StarShapes(),
    val material: StarMaterial = StarMaterial.Classic,
    val spacing: StarSpacing = StarSpacing,
    val sizes: StarSizes = StarSizes,
    val layout: StarLayout = StarLayout,
    val elevation: StarElevation = StarElevation,
)

private val LocalStarTheme = compositionLocalOf { StarThemeValues() }

/** 所有属性统一从同一个 Local 读取，局部主题只覆盖显式传入的值。 / Every property reads the same local; nested themes override only explicitly supplied values. */
object StarTheme {
    val colors: StarColorScheme @Composable get() = LocalStarTheme.current.colors
    val typography: StarTextStyles @Composable get() = LocalStarTheme.current.typography ?: starTextStyles()
    val shapes: StarShapes @Composable get() = LocalStarTheme.current.shapes
    val material: StarMaterial @Composable get() = LocalStarTheme.current.material
    val spacing: StarSpacing @Composable get() = LocalStarTheme.current.spacing
    val sizes: StarSizes @Composable get() = LocalStarTheme.current.sizes
    val layout: StarLayout @Composable get() = LocalStarTheme.current.layout
    val elevation: StarElevation @Composable get() = LocalStarTheme.current.elevation
}

/** 保留原签名（含第四个位置参数 content），继承上层材质。 / Retains the original positional content slot and inherits the material. */
@Composable
fun StarTheme(
    colorScheme: StarColorScheme = StarTheme.colors,
    typography: StarTextStyles = StarTheme.typography,
    shapes: StarShapes = StarTheme.shapes,
    content: @Composable () -> Unit,
) = StarTheme(colorScheme, typography, shapes, StarTheme.material, content)

/** 显式选择材质，嵌套调用继承其余配置。 / Selects a material and inherits unspecified tokens. */
@Composable
fun StarTheme(
    colorScheme: StarColorScheme = StarTheme.colors,
    typography: StarTextStyles = StarTheme.typography,
    shapes: StarShapes = StarTheme.shapes,
    material: StarMaterial,
    content: @Composable () -> Unit,
) {
    val current = LocalStarTheme.current
    val resolvedTypography = if (typography.body.fontFamily == null ||
        typography.caption.fontFamily == null || typography.paragraph.fontFamily == null
    ) {
        typography.withFallbackFontFamilies(StarTheme.typography)
    } else {
        typography
    }
    val theme = remember(current, colorScheme, resolvedTypography, shapes, material) {
        current.copy(colors = colorScheme, typography = resolvedTypography, shapes = shapes, material = material)
    }
    val textSelectionColors = remember(colorScheme.primary) {
        TextSelectionColors(
            handleColor = colorScheme.primary,
            backgroundColor = colorScheme.primary.copy(alpha = 0.4f),
        )
    }
    val isDark = colorScheme.isDark
    val ripple = remember(isDark) { StarRipple(isDark) }
    val buttons = if (material == StarMaterial.LiquidGlass) remember { GlassButtons() } else null
    CompositionLocalProvider(
        LocalStarTheme provides theme,
        LocalGlassButtons provides buttons,
        LocalIndication provides ripple,
        LocalContentColor provides colorScheme.onSurface,
        LocalContentAlpha provides 1f,
        LocalTextStyle provides resolvedTypography.body,
        LocalTextSelectionColors provides textSelectionColors,
        content = content,
    )
}
