package com.zxhhyj.starui.tokens

enum class StarShapeCornerStyle { Continuous, Circular }

data class StarShapeToken(val radius: Float, val style: StarShapeCornerStyle = StarShapeCornerStyle.Continuous)

/** 圆角半径（dp）及曲线类型；各端根据实际尺寸构造轮廓。 */
object StarShapes {
    const val card = 8f
    const val button = 12f
    const val input = 16f
    const val segmentTrack = 14f
    const val segment = 10f
    const val iconBadge = 12f
    const val navigationItem = 11f
    const val navigationRailItem = 14f
    const val brand = 13f
    // 胶囊用足够大的固定半径，不能用百分比：百分比圆角是「各自宽高的百分比」，
    // 落在非正方形上会变成椭圆（宽而扁的进度条会被削成透镜形）。
    const val pill = 999f

    val presets: Map<String, StarShapeToken> = linkedMapOf(
        "card" to StarShapeToken(card),
        "button" to StarShapeToken(button),
        "input" to StarShapeToken(input),
        "segmentTrack" to StarShapeToken(segmentTrack),
        "segment" to StarShapeToken(segment),
        "iconBadge" to StarShapeToken(iconBadge),
        "navigationItem" to StarShapeToken(navigationItem),
        "navigationRailItem" to StarShapeToken(navigationRailItem),
        "brand" to StarShapeToken(brand),
        "pill" to StarShapeToken(pill, StarShapeCornerStyle.Circular),
    )
}

/** 阴影层级，单位 dp；普通内容保持平面。 */
object StarElevation {
    const val none = 0f
    const val floating = 4f
    const val raised = 8f
}

/** 状态层透明度。 */
object StarOpacity {
    const val subtle = 0.08f
    const val selected = 0.12f
    const val focus = 0.55f
    const val disabled = 0.38f
    const val scrim = 0.32f
    const val toast = 0.7f
}
