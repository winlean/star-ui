package com.zxhhyj.starui.tokens

/**
 * 只保存基础语义色，派生角色按需计算。
 *
 * 派生逻辑必须留在本模块：web 侧跑不了 Kotlin，导出时要把派生值算平成静态值，
 * 否则 Compose 与 CSS 两侧会出现两套「同一角色不同颜色」的实现。
 */
data class StarColorScheme(
    val primary: StarColor,
    val onSurface: StarColor,
    val onSurfaceVariant: StarColor,
    val background: StarColor,
    val surface: StarColor,
    val outline: StarColor,
    val onSurfaceDisabled: StarColor,
) {
    val onPrimary: StarColor get() = StarColor.contrastingContent(primary)
    val onBackground: StarColor get() = onSurface
    val surfaceContainer: StarColor get() = background
    val primaryContainer: StarColor get() = primary.withAlpha(StarOpacity.subtle)
    val selectedContainer: StarColor get() = primary.withAlpha(StarOpacity.selected)
    val focusRing: StarColor get() = primary.withAlpha(StarOpacity.focus)
    val disabledContainer: StarColor
        get() = onSurface.withAlpha(StarOpacity.selected).compositeOver(surface)
    val isDark: Boolean get() = background.luminance() < 0.5f
    val error: StarColor get() = if (isDark) StarPalette.errorDark else StarPalette.errorLight
    val errorContainer: StarColor get() = error.withAlpha(StarOpacity.subtle)
    val onError: StarColor get() = StarColor.contrastingContent(error)
    val scrim: StarColor get() = StarPalette.black.withAlpha(StarOpacity.scrim)
    val toastContainer: StarColor get() = StarPalette.black.withAlpha(StarOpacity.toast)
    val onToast: StarColor get() = StarPalette.white
    val onArtwork: StarColor get() = StarPalette.white
    val onArtworkSecondary: StarColor get() = StarPalette.white.withAlpha(0.5f)

    fun contentColorFor(color: StarColor): StarColor = when (color) {
        primary -> onPrimary
        surface -> onSurface
        background -> onBackground
        error -> onError
        else -> onSurface
    }
}

fun starLightColorScheme(primary: StarColor = StarPalette.brand): StarColorScheme = StarColorScheme(
    primary = primary,
    onSurface = StarPalette.black,
    onSurfaceVariant = StarPalette.secondaryText,
    background = StarPalette.lightBackground,
    surface = StarPalette.lightSurface,
    outline = StarPalette.lightOutline,
    onSurfaceDisabled = StarPalette.disabled,
)

fun starDarkColorScheme(primary: StarColor = StarPalette.brand): StarColorScheme = StarColorScheme(
    primary = primary,
    onSurface = StarPalette.white,
    onSurfaceVariant = StarPalette.secondaryText,
    background = StarPalette.darkBackground,
    surface = StarPalette.darkSurface,
    outline = StarPalette.darkOutline,
    onSurfaceDisabled = StarPalette.disabled,
)
