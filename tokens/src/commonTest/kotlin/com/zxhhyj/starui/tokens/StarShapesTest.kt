package com.zxhhyj.starui.tokens

import kotlin.test.Test
import kotlin.test.assertEquals

class StarShapesTest {
    @Test
    fun sharedPresetsUseContinuousCornersExceptForCircularPills() {
        val expected = linkedMapOf(
            "card" to StarShapes.card,
            "button" to StarShapes.button,
            "input" to StarShapes.input,
            "segmentTrack" to StarShapes.segmentTrack,
            "segment" to StarShapes.segment,
            "iconBadge" to StarShapes.iconBadge,
            "navigationItem" to StarShapes.navigationItem,
            "navigationRailItem" to StarShapes.navigationRailItem,
            "brand" to StarShapes.brand,
            "pill" to StarShapes.pill,
        )
        assertEquals(expected, StarShapes.presets.mapValues { it.value.radius })
        assertEquals(setOf("pill"), StarShapes.presets.filterValues { it.style == StarShapeCornerStyle.Circular }.keys)
    }
}
