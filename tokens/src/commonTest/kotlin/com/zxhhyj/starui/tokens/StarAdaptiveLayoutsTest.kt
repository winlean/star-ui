package com.zxhhyj.starui.tokens

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class StarAdaptiveLayoutsTest {
    @Test
    fun resolvesWidthsAtAndAroundBreakpoints() {
        assertSame(StarAdaptiveLayouts.compact, StarAdaptiveLayouts.resolve(0f))
        assertSame(StarAdaptiveLayouts.compact, StarAdaptiveLayouts.resolve(599.99f))
        assertSame(StarAdaptiveLayouts.medium, StarAdaptiveLayouts.resolve(600f))
        assertSame(StarAdaptiveLayouts.medium, StarAdaptiveLayouts.resolve(600.01f))
        assertSame(StarAdaptiveLayouts.medium, StarAdaptiveLayouts.resolve(959.99f))
        assertSame(StarAdaptiveLayouts.expanded, StarAdaptiveLayouts.resolve(960f))
        assertSame(StarAdaptiveLayouts.expanded, StarAdaptiveLayouts.resolve(960.01f))
        assertSame(StarAdaptiveLayouts.expanded, StarAdaptiveLayouts.resolve(1920f))
    }

    @Test
    fun profilesDefineConsistentLayoutValues() {
        assertEquals(
            listOf(
                StarAdaptiveLayout(
                    widthClass = StarWidthClass.Compact,
                    navigation = StarNavigationMode.Bottom,
                    minWidth = 0f,
                    navigationWidth = 0f,
                    navigationHeight = 56f,
                    gutter = 16f,
                    toolbarHeight = 56f,
                    pageTitleRole = "pageTitleCompact",
                    gridMinWidth = 144f,
                    gridGap = 12f,
                    contentMaxWidth = 1280f,
                ),
                StarAdaptiveLayout(
                    widthClass = StarWidthClass.Medium,
                    navigation = StarNavigationMode.Rail,
                    minWidth = 600f,
                    navigationWidth = 84f,
                    navigationHeight = 0f,
                    gutter = 24f,
                    toolbarHeight = 64f,
                    pageTitleRole = "pageTitle",
                    gridMinWidth = 180f,
                    gridGap = 16f,
                    contentMaxWidth = 1280f,
                ),
                StarAdaptiveLayout(
                    widthClass = StarWidthClass.Expanded,
                    navigation = StarNavigationMode.Sidebar,
                    minWidth = 960f,
                    navigationWidth = 248f,
                    navigationHeight = 0f,
                    gutter = 32f,
                    toolbarHeight = 64f,
                    pageTitleRole = "pageTitle",
                    gridMinWidth = 180f,
                    gridGap = 16f,
                    contentMaxWidth = 1280f,
                ),
            ),
            StarAdaptiveLayouts.all,
        )
    }

    @Test
    fun materialWindowBreakpointsRemainDistinct() {
        assertEquals(600f, StarMaterialWindowBreakpoints.widthMedium)
        assertEquals(840f, StarMaterialWindowBreakpoints.widthExpanded)
        assertEquals(480f, StarMaterialWindowBreakpoints.heightMedium)
        assertEquals(900f, StarMaterialWindowBreakpoints.heightExpanded)
        assertSame(StarAdaptiveLayouts.medium, StarAdaptiveLayouts.resolve(StarMaterialWindowBreakpoints.widthExpanded))
    }
}
