package com.zxhhyj.starui.tokens

/** 页面宽度、栅格与留白，单位 dp（[panelDismissFraction] 为无量纲比例）。 */
object StarLayout {
    const val contentMaxWidth = 1280f
    const val gutterCompact = 16f
    const val gutterMedium = 24f
    const val gutterExpanded = 32f
    const val searchMaxWidth = 720f
    const val segmentsMaxWidth = 520f
    const val gridMinCompact = 144f
    const val gridMin = 180f
    const val gridGapCompact = 12f
    const val gridGap = 16f
    const val sidebarWidth = 248f
    const val railWidth = 84f
    const val playbackTwoPaneMinWidth = 840f
    const val playbackTwoPaneMinHeight = 480f
    const val panelDismissFraction = 0.25f
    const val panelDismissVelocity = 600f
}

/** Material 3 WindowSizeClass 断点，单位 dp。 */
object StarMaterialWindowBreakpoints {
    const val widthMedium = 600f
    const val widthExpanded = 840f
    const val heightMedium = 480f
    const val heightExpanded = 900f
}

/** 自适应外壳断点，单位 dp。 */
object StarBreakpoints {
    const val medium = StarMaterialWindowBreakpoints.widthMedium
    const val expanded = 960f
}

enum class StarWidthClass { Compact, Medium, Expanded }

enum class StarNavigationMode { Bottom, Rail, Sidebar }

data class StarAdaptiveLayout(
    val widthClass: StarWidthClass,
    val navigation: StarNavigationMode,
    val minWidth: Float,
    val navigationWidth: Float,
    val navigationHeight: Float,
    val gutter: Float,
    val toolbarHeight: Float,
    val pageTitleRole: String,
    val gridMinWidth: Float,
    val gridGap: Float,
    val contentMaxWidth: Float,
)

object StarAdaptiveLayouts {
    val compact = StarAdaptiveLayout(
        widthClass = StarWidthClass.Compact,
        navigation = StarNavigationMode.Bottom,
        minWidth = 0f,
        navigationWidth = 0f,
        navigationHeight = StarSizes.bottomNavigationHeight,
        gutter = StarLayout.gutterCompact,
        toolbarHeight = StarSizes.toolbarCompact,
        pageTitleRole = "pageTitleCompact",
        gridMinWidth = StarLayout.gridMinCompact,
        gridGap = StarLayout.gridGapCompact,
        contentMaxWidth = StarLayout.contentMaxWidth,
    )

    val medium = StarAdaptiveLayout(
        widthClass = StarWidthClass.Medium,
        navigation = StarNavigationMode.Rail,
        minWidth = StarBreakpoints.medium,
        navigationWidth = StarLayout.railWidth,
        navigationHeight = 0f,
        gutter = StarLayout.gutterMedium,
        toolbarHeight = StarSizes.toolbar,
        pageTitleRole = "pageTitle",
        gridMinWidth = StarLayout.gridMin,
        gridGap = StarLayout.gridGap,
        contentMaxWidth = StarLayout.contentMaxWidth,
    )

    val expanded = StarAdaptiveLayout(
        widthClass = StarWidthClass.Expanded,
        navigation = StarNavigationMode.Sidebar,
        minWidth = StarBreakpoints.expanded,
        navigationWidth = StarLayout.sidebarWidth,
        navigationHeight = 0f,
        gutter = StarLayout.gutterExpanded,
        toolbarHeight = StarSizes.toolbar,
        pageTitleRole = "pageTitle",
        gridMinWidth = StarLayout.gridMin,
        gridGap = StarLayout.gridGap,
        contentMaxWidth = StarLayout.contentMaxWidth,
    )

    val all = listOf(compact, medium, expanded)

    fun resolve(width: Float): StarAdaptiveLayout = when {
        width >= expanded.minWidth -> expanded
        width >= medium.minWidth -> medium
        else -> compact
    }
}
