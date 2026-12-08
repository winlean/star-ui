// Modified for Star UI: palette and semantic color derivations use the shared tokens.
package com.zxhhyj.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.zxhhyj.starui.tokens.StarColor
import com.zxhhyj.starui.tokens.StarColorScheme as TokenColorScheme
import com.zxhhyj.starui.tokens.StarPalette as TokenPalette
import com.zxhhyj.starui.tokens.starDarkColorScheme as tokenDarkColorScheme
import com.zxhhyj.starui.tokens.starLightColorScheme as tokenLightColorScheme

private fun StarColor.toComposeColor(): Color = Color(argb)

private fun Color.toTokenColor(): StarColor = StarColor.of(toArgb().toLong())

/** 默认品牌与中性色的唯一来源，动态主题不依赖这组固定值。 / Default brand and neutral palette; dynamic themes supply their own base colors. */
object StarPalette {
    val brand = TokenPalette.brand.toComposeColor()
    val white = TokenPalette.white.toComposeColor()
    val black = TokenPalette.black.toComposeColor()
    val lightBackground = TokenPalette.lightBackground.toComposeColor()
    val lightSurface = TokenPalette.lightSurface.toComposeColor()
    val lightOutline = TokenPalette.lightOutline.toComposeColor()
    val darkBackground = TokenPalette.darkBackground.toComposeColor()
    val darkSurface = TokenPalette.darkSurface.toComposeColor()
    val darkOutline = TokenPalette.darkOutline.toComposeColor()
    val secondaryText = TokenPalette.secondaryText.toComposeColor()
    val disabled = TokenPalette.disabled.toComposeColor()
    val errorLight = TokenPalette.errorLight.toComposeColor()
    val errorDark = TokenPalette.errorDark.toComposeColor()
}

/** 只保存基础语义色，其余角色按需派生并随 copy 更新。 / Stores only base semantic colors; derived roles stay current after copy. */
@Immutable
data class StarColorScheme(
    val primary: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val background: Color,
    val surface: Color,
    val outline: Color,
    val onSurfaceDisabled: Color,
) {
    private val tokens = TokenColorScheme(
        primary = primary.toTokenColor(),
        onSurface = onSurface.toTokenColor(),
        onSurfaceVariant = onSurfaceVariant.toTokenColor(),
        background = background.toTokenColor(),
        surface = surface.toTokenColor(),
        outline = outline.toTokenColor(),
        onSurfaceDisabled = onSurfaceDisabled.toTokenColor(),
    )

    val onPrimary: Color get() = tokens.onPrimary.toComposeColor()
    val onBackground: Color get() = onSurface
    val surfaceContainer: Color get() = background
    val primaryContainer: Color get() = primary.copy(alpha = tokens.primaryContainer.alpha)
    val selectedContainer: Color get() = primary.copy(alpha = tokens.selectedContainer.alpha)
    val focusRing: Color get() = primary.copy(alpha = tokens.focusRing.alpha)
    val disabledContainer: Color get() = tokens.disabledContainer.toComposeColor()
    val isDark: Boolean get() = tokens.isDark
    val error: Color get() = tokens.error.toComposeColor()
    val errorContainer: Color get() = tokens.errorContainer.toComposeColor()
    val onError: Color get() = tokens.onError.toComposeColor()
    val scrim: Color get() = tokens.scrim.toComposeColor()
    val toastContainer: Color get() = tokens.toastContainer.toComposeColor()
    val onToast: Color get() = tokens.onToast.toComposeColor()
    val onArtwork: Color get() = tokens.onArtwork.toComposeColor()
    val onArtworkSecondary: Color get() = tokens.onArtworkSecondary.toComposeColor()
}

private fun TokenColorScheme.toComposeScheme(primary: Color): StarColorScheme = StarColorScheme(
    primary = primary,
    onSurface = onSurface.toComposeColor(),
    onSurfaceVariant = onSurfaceVariant.toComposeColor(),
    background = background.toComposeColor(),
    surface = surface.toComposeColor(),
    outline = outline.toComposeColor(),
    onSurfaceDisabled = onSurfaceDisabled.toComposeColor(),
)

/** 默认浅色方案。 / Default light color scheme. */
fun starLightColorScheme(primary: Color = StarPalette.brand): StarColorScheme =
    tokenLightColorScheme(primary.toTokenColor()).toComposeScheme(primary)

/** 默认深色方案。 / Default dark color scheme. */
fun starDarkColorScheme(primary: Color = StarPalette.brand): StarColorScheme =
    tokenDarkColorScheme(primary.toTokenColor()).toComposeScheme(primary)

/** 背景与前景显式配对，未知的装饰底色沿用当前正文色。 / Pairs backgrounds and content explicitly, including locally overridden surfaces. */
fun StarColorScheme.contentColorFor(color: Color): Color = when (color) {
    primary -> onPrimary
    surface -> onSurface
    background -> onBackground
    error -> onError
    else -> onSurface
}
