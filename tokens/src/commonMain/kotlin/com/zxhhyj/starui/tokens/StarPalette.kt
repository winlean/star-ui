package com.zxhhyj.starui.tokens

/** 品牌与中性色的原始值；语义色由 [StarColorScheme] 从这里派生。 */
object StarPalette {
    val brand = StarColor.of(0xFFE41308)

    val white = StarColor.of(0xFFFFFFFF)
    val black = StarColor.of(0xFF000000)

    val lightBackground = StarColor.of(0xFFF1F0F5)
    val lightSurface = StarColor.of(0xFFFFFFFF)
    val lightOutline = StarColor.of(0xFFDFDFDF)

    val darkBackground = StarColor.of(0xFF070707)
    val darkSurface = StarColor.of(0xFF1C1C1E)
    val darkOutline = StarColor.of(0xFF383838)

    val secondaryText = StarColor.of(0xFF7A7A7A)
    val disabled = StarColor.of(0xFF8D8D8D)

    val errorLight = StarColor.of(0xFFB3261E)
    val errorDark = StarColor.of(0xFFFFB4AB)
}
