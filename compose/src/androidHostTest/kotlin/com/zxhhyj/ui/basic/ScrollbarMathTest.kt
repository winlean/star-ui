package com.zxhhyj.ui.basic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ScrollbarMathTest {
    private fun geometry(
        items: List<ScrollbarItem> = (0..10).map { ScrollbarItem(it, 100) },
        total: Int = 100,
        firstIndex: Int = 0,
        firstOffset: Int = 0,
        track: Float = 900f,
        minThumb: Float = 36f,
        viewport: Int = 900,
        before: Int = 100,
        after: Int = 50,
        spacing: Int = 0,
        backward: Boolean = firstIndex > 0 || firstOffset > 0,
        forward: Boolean = true,
    ) = ScrollbarMath.geometry(
        trackHeight = track,
        minThumbHeight = minThumb,
        viewportStart = -before,
        viewportEnd = viewport + after,
        beforePadding = before,
        afterPadding = after,
        totalCount = total,
        visibleItems = items,
        itemSpacing = spacing,
        firstVisibleIndex = firstIndex,
        firstVisibleOffset = firstOffset,
        canScrollBackward = backward,
        canScrollForward = forward,
    )

    @Test
    fun thumbHeightUsesEffectiveViewportAndMinimumSize() {
        val bar = geometry()
        // The 100px header padding and 50px footer padding are not extra content viewport.
        assertEquals(81f, bar.thumbHeight, 0.01f)
        assertEquals(91f, bar.scrollableItems, 0.001f)
        assertEquals(36f, geometry(total = 10_000).thumbHeight)
        assertEquals(900f, geometry(total = 5, items = (0..4).map { ScrollbarItem(it, 100) }, forward = false).thumbHeight)
    }

    @Test
    fun pointerMappingUsesTheSameThumbGeometryAtDifferentGrabFractions() {
        val bar = geometry(firstIndex = 45, firstOffset = 50)
        assertEquals(0.5f, bar.progress, 0.0001f)
        for (grab in listOf(0f, 0.25f, 0.5f, 1f)) {
            val y = bar.thumbTop + grab * bar.thumbHeight
            assertEquals(grab, assertNotNull(bar.grabFraction(y)), 0.0001f)
            assertEquals(bar.progress, bar.progressAt(y, grab), 0.0001f)
            assertEquals(ScrollbarTarget(45, 50), bar.target(bar.progressAt(y, grab)))
            assertEquals(ScrollbarTarget(0), bar.target(bar.progressAt(0f, grab)))
            assertEquals(ScrollbarTarget(99, end = true), bar.target(bar.progressAt(bar.trackHeight, grab)))
        }
    }

    @Test
    fun draggingToEndIgnoresPaddedVisibleItemCountAndHeterogeneousHeaders() {
        val bar = geometry(
            items = listOf(ScrollbarItem(0, 250), ScrollbarItem(1, 12)) + (2..10).map { ScrollbarItem(it, 76) },
            total = 97,
            spacing = 2,
        )
        assertEquals(ScrollbarTarget(96, end = true), bar.target(1f))
        assertEquals(ScrollbarTarget(96, end = true), bar.target(bar.progressAt(bar.trackHeight, 0.5f)))
        assertEquals(ScrollbarTarget(96, end = true), bar.target(bar.progressAt(bar.trackHeight + 100f, 0.25f)))
        assertEquals(ScrollbarTarget(96, end = true), bar.target(bar.progressAt(bar.trackHeight - 1f, 1f)))
        val thumbAlignedAtEnd = bar.travel + bar.thumbHeight * 0.5f
        assertEquals(ScrollbarTarget(96, end = true), bar.target(bar.progressAt(thumbAlignedAtEnd - 0.25f, 0.5f)))
    }

    @Test
    fun actualListEdgesAlignTheThumbEvenWhenEstimatedProgressIsWrong() {
        val top = geometry(firstIndex = 0, firstOffset = 0)
        assertEquals(0f, top.progress)
        assertEquals(0f, top.thumbTop)
        val bottom = geometry(firstIndex = 84, firstOffset = 11, items = (83..99).map { ScrollbarItem(it, 100) }, forward = false)
        assertEquals(1f, bottom.progress)
        assertEquals(bottom.trackHeight, bottom.thumbTop + bottom.thumbHeight, 0.001f)
        val underestimated = geometry(firstIndex = 98, firstOffset = 90, items = (90..99).map { ScrollbarItem(it, 100) })
        assertTrue(underestimated.progress < 1f)
        assertTrue(underestimated.thumbTop + underestimated.thumbHeight <= underestimated.trackHeight - 0.5f)
    }

    @Test
    fun usesTheActualFirstVisibleItemRatherThanAnItemVisibleOnlyInTopPadding() {
        val bar = geometry(
            items = listOf(ScrollbarItem(4, 400)) + (5..14).map { ScrollbarItem(it, 100) },
            firstIndex = 5,
            firstOffset = 50,
        )
        assertEquals(5.5f / 91f, bar.progress, 0.0001f)
    }

    @Test
    fun subItemMovementRemainsContinuousAcrossAnItemBoundary() {
        val before = geometry(firstIndex = 9, firstOffset = 99)
        val after = geometry(firstIndex = 10, firstOffset = 0)
        assertTrue(after.progress > before.progress)
        assertTrue(after.progress - before.progress < 0.001f)
        assertEquals(ScrollbarTarget(9, 99), before.target(before.progress))
        assertEquals(ScrollbarTarget(10), after.target(after.progress))
    }

    @Test
    fun aSingleTallItemAndAllPartiallyVisibleItemsStillHaveATravelRange() {
        val tall = geometry(total = 1, items = listOf(ScrollbarItem(0, 1900)), viewport = 900)
        assertTrue(tall.travel > 0f)
        assertEquals(ScrollbarTarget(0, end = true), tall.target(1f))
        assertEquals(ScrollbarTarget(0, 500), tall.target(0.5f))
        val allVisible = geometry(total = 3, items = (0..2).map { ScrollbarItem(it, 330) })
        assertTrue(allVisible.travel > 0f)
        assertEquals(ScrollbarTarget(2, end = true), allVisible.target(1f))
    }

    @Test
    fun underestimatedContentAndVeryShortTracksStillAllowAnEndSeek() {
        val short = geometry(total = 8, items = (0..2).map { ScrollbarItem(it, 20) }, track = 20f)
        assertTrue(short.travel > 0f)
        assertEquals(ScrollbarTarget(7, end = true), short.target(short.progressAt(20f, 0.5f)))
    }

    @Test
    fun endSeekCompletesOversizedFinalItemIncludingTrailingPadding() {
        assertEquals(0f, ScrollbarMath.remainingToEnd(lastOffset = 800, lastSize = 100, viewportEnd = 950, afterPadding = 50))
        assertEquals(1000f, ScrollbarMath.remainingToEnd(lastOffset = 0, lastSize = 1900, viewportEnd = 950, afterPadding = 50))
        assertEquals(0f, ScrollbarMath.remainingToEnd(lastOffset = 600, lastSize = 100, viewportEnd = 950, afterPadding = 50))
    }
}
