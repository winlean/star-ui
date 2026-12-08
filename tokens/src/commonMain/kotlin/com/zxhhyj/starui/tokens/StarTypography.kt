package com.zxhhyj.starui.tokens

/** 字重档位，与 CSS `font-weight` 取值一致。 */
object StarFontWeight {
    const val normal = 400
    const val medium = 500
    const val semiBold = 600
    const val bold = 700
}

/** 字级，[sizeSp] 单位 sp，[lineHeight] 为字号的倍数（null 表示用平台默认行高）。 */
data class StarTextStyle(
    val sizeSp: Float,
    val weight: Int = StarFontWeight.normal,
    val lineHeight: Float? = null,
)

data class StarFontFace(val fileName: String, val minWeight: Int, val maxWeight: Int = minWeight)

/** 全部字级都已展开成固定值：web 侧没有派生能力，派生逻辑不能留到消费端。 */
object StarTypography {
    const val fontFamily = "HarmonyOS Sans SC"

    val fontFaces = listOf(StarFontFace("harmonyos_sans_sc_variable.ttf", 40, 900))

    val body = StarTextStyle(sizeSp = 16f)
    val bodyMedium = StarTextStyle(sizeSp = 16f, weight = StarFontWeight.medium)
    val bodySmall = StarTextStyle(sizeSp = 15f)
    val caption = StarTextStyle(sizeSp = 13f)
    val paragraph = StarTextStyle(sizeSp = 13f, lineHeight = 1.5f)
    val micro = StarTextStyle(sizeSp = 12f)
    val label = StarTextStyle(sizeSp = 14f)
    val labelStrong = StarTextStyle(sizeSp = 14f, weight = StarFontWeight.semiBold)
    val navigationTitle = StarTextStyle(sizeSp = 18f)
    val sectionTitle = StarTextStyle(sizeSp = 24f, weight = StarFontWeight.semiBold)
    val detailTitle = StarTextStyle(sizeSp = 22f, weight = StarFontWeight.semiBold)
    val emptyTitle = StarTextStyle(sizeSp = 17f, weight = StarFontWeight.medium)
    val emptyTitleStrong = StarTextStyle(sizeSp = 17f, weight = StarFontWeight.semiBold)
    val pageTitleCompact = StarTextStyle(sizeSp = 26f)
    val pageTitle = StarTextStyle(sizeSp = 34f, weight = StarFontWeight.bold)
    // 展示级字级：官网首屏与宣传页用，应用内不用。
    val display = StarTextStyle(sizeSp = 44f, weight = StarFontWeight.bold)
    val hero = StarTextStyle(sizeSp = 56f, weight = StarFontWeight.bold)
    val brand = StarTextStyle(sizeSp = 21f, weight = StarFontWeight.bold)
    val navigationRailLabel = StarTextStyle(sizeSp = 10f)

    val all: Map<String, StarTextStyle> = linkedMapOf(
        "body" to body,
        "body-medium" to bodyMedium,
        "body-small" to bodySmall,
        "caption" to caption,
        "paragraph" to paragraph,
        "micro" to micro,
        "label" to label,
        "label-strong" to labelStrong,
        "navigation-title" to navigationTitle,
        "section-title" to sectionTitle,
        "detail-title" to detailTitle,
        "empty-title" to emptyTitle,
        "empty-title-strong" to emptyTitleStrong,
        "page-title-compact" to pageTitleCompact,
        "page-title" to pageTitle,
        "display" to display,
        "hero" to hero,
        "brand" to brand,
        "navigation-rail-label" to navigationRailLabel,
    )
}
