package com.zxhhyj.ui.basic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SheetAnchorTest {
    @Test
    fun halfExpansionExistsOnlyForTallContentWhenEnabled() {
        val tall = bottomSheetAnchors(1000, 800, skipHalfExpanded = false)
        assertEquals(200f, tall.positionOf(BottomSheetValue.Expanded))
        assertEquals(500f, tall.positionOf(BottomSheetValue.HalfExpanded))
        assertEquals(1000f, tall.positionOf(BottomSheetValue.Hidden))
        assertFalse(bottomSheetAnchors(1000, 400, false).hasPositionFor(BottomSheetValue.HalfExpanded))
        assertFalse(bottomSheetAnchors(1000, 800, true).hasPositionFor(BottomSheetValue.HalfExpanded))
        assertTrue(bottomSheetAnchors(1000, 400, false).hasPositionFor(BottomSheetValue.Expanded))
    }

    @Test
    fun dragAndFlingChooseAdjacentAnchors() {
        val anchors = bottomSheetAnchors(1000, 800, skipHalfExpanded = false)
        fun target(offset: Float, velocity: Float = 0f) = sheetFlingTarget(
            anchors, BottomSheetValue.HalfExpanded, offset, velocity,
            positionalThreshold = 56f, velocityThreshold = 125f,
        )
        assertEquals(BottomSheetValue.HalfExpanded, target(530f))
        assertEquals(BottomSheetValue.Hidden, target(570f))
        assertEquals(BottomSheetValue.Expanded, target(430f))
        assertEquals(BottomSheetValue.Expanded, target(490f, -200f))
        assertEquals(BottomSheetValue.Hidden, target(510f, 200f))
    }
}
