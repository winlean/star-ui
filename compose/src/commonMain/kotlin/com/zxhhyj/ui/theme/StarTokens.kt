// Modified for Star UI: Compose values adapt the shared platform-neutral tokens.
package com.zxhhyj.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.RoundedRectangle
import com.zxhhyj.starui.tokens.StarShapeCornerStyle
import com.zxhhyj.starui.tokens.StarShapeToken
import com.zxhhyj.starui.tokens.StarSpacing as TokenSpacing
import com.zxhhyj.starui.tokens.StarShapes as TokenShapes
import com.zxhhyj.starui.tokens.StarSizes as TokenSizes
import com.zxhhyj.starui.tokens.StarLayout as TokenLayout
import com.zxhhyj.starui.tokens.StarBreakpoints as TokenBreakpoints
import com.zxhhyj.starui.tokens.StarElevation as TokenElevation
import com.zxhhyj.starui.tokens.StarOpacity as TokenOpacity

/** 固定的通用间距，不参与主题配置。 / Fixed shared spacing, independent of theme configuration. */
object StarSpacing {
    val xxs = TokenSpacing.xxs.dp
    val xs = TokenSpacing.xs.dp
    val sm = TokenSpacing.sm.dp
    val md = TokenSpacing.md.dp
    val lg = TokenSpacing.lg.dp
    val xl = TokenSpacing.xl.dp
    val xxl = TokenSpacing.xxl.dp
    val xxxl = TokenSpacing.xxxl.dp
    val huge = TokenSpacing.huge.dp
}

/**
 * 只配置基础圆角，其余组件形状保持固定；非 100% 圆角一律使用连续曲率形状。
 * Configures only the base corner radius; other component shapes stay fixed and use continuous curvature.
 */
@Immutable
data class StarShapes(val cornerRadius: Dp = TokenShapes.card.dp) {
    // Fixed-radius tokens are clamped to the actual bounds by the Compose shape.
    val card: RoundedRectangle = TokenShapes.presets.getValue("card").toComposeShape(cornerRadius)
    val button: RoundedRectangle = TokenShapes.presets.getValue("button").toComposeShape()
    val input: RoundedRectangle = TokenShapes.presets.getValue("input").toComposeShape()
    val segmentTrack: RoundedRectangle = TokenShapes.presets.getValue("segmentTrack").toComposeShape()
    val segment: RoundedRectangle = TokenShapes.presets.getValue("segment").toComposeShape()
    val iconBadge: RoundedRectangle = TokenShapes.presets.getValue("iconBadge").toComposeShape()
    val navigationItem: RoundedRectangle = TokenShapes.presets.getValue("navigationItem").toComposeShape()
    val navigationRailItem: RoundedRectangle = TokenShapes.presets.getValue("navigationRailItem").toComposeShape()
    val brand: RoundedRectangle = TokenShapes.presets.getValue("brand").toComposeShape()
    val pill: RoundedCornerShape = RoundedCornerShape(TokenShapes.presets.getValue("pill").radius.dp)
}

private fun StarShapeToken.toComposeShape(cornerRadius: Dp = radius.dp): RoundedRectangle =
    RoundedRectangle(
        cornerRadius = cornerRadius,
        style = when (style) {
            StarShapeCornerStyle.Continuous -> RoundedCornerStyle.Continuous
            StarShapeCornerStyle.Circular -> RoundedCornerStyle.Circular
        },
    )

/** 固定的控件与图标尺寸。 / Fixed component and icon dimensions. */
object StarSizes {
    val iconSmall = TokenSizes.iconSmall.dp
    val icon = TokenSizes.icon.dp
    val iconDefault = TokenSizes.iconDefault.dp
    val iconLarge = TokenSizes.iconLarge.dp
    val backIcon = TokenSizes.backIcon.dp
    val actionCompact = TokenSizes.actionCompact.dp
    val action = TokenSizes.action.dp
    val actionLarge = TokenSizes.actionLarge.dp
    val folderBadge = TokenSizes.folderBadge.dp
    val detailBadge = TokenSizes.detailBadge.dp
    val emptyBadge = TokenSizes.emptyBadge.dp
    val emptyIcon = TokenSizes.emptyIcon.dp
    val inputHeight = TokenSizes.inputHeight.dp
    val tabMinHeight = TokenSizes.tabMinHeight.dp
    val buttonMinHeight = TokenSizes.buttonMinHeight.dp
    val buttonMinWidth = TokenSizes.buttonMinWidth.dp
    val iconButton = TokenSizes.iconButton.dp
    val progressIndicator = TokenSizes.progressIndicator.dp
    val progressStroke = TokenSizes.progressStroke.dp
    val toolbarCompact = TokenSizes.toolbarCompact.dp
    val toolbar = TokenSizes.toolbar.dp
    val border = TokenSizes.border.dp
    val segmentVerticalPadding = TokenSizes.segmentVerticalPadding.dp
    val itemVerticalPadding = TokenSizes.itemVerticalPadding.dp
    val rowTitleGap = TokenSizes.rowTitleGap.dp
    val rowSubtitleGap = TokenSizes.rowSubtitleGap.dp
    val relatedGap = TokenSizes.relatedGap.dp
    val sidebarItemHeight = TokenSizes.sidebarItemHeight.dp
    val sidebarPlaylistHeight = TokenSizes.sidebarPlaylistHeight.dp
    val sidebarPlaylistIcon = TokenSizes.sidebarPlaylistIcon.dp
    val bottomNavigationHeight = TokenSizes.bottomNavigationHeight.dp
    val railItemWidth = TokenSizes.railItemWidth.dp
    val railItemHeight = TokenSizes.railItemHeight.dp
    val brand = TokenSizes.brand.dp
    val navigationIcon = TokenSizes.navigationIcon.dp
    val railIcon = TokenSizes.railIcon.dp
    val playbackControl = TokenSizes.playbackControl.dp
    val playbackPrimaryControl = TokenSizes.playbackPrimaryControl.dp
    val playerDragHandleWidth = TokenSizes.playerDragHandleWidth.dp
    val playerDragHandleHeight = TokenSizes.playerDragHandleHeight.dp
    val scrollbarWidth = TokenSizes.scrollbarWidth.dp
    val scrollbarHitWidth = TokenSizes.scrollbarHitWidth.dp
    val scrollbarMinThumbHeight = TokenSizes.scrollbarMinThumbHeight.dp
    val switchWidth = TokenSizes.switchWidth.dp
    val switchHeight = TokenSizes.switchHeight.dp
}

/** 固定的页面宽度、栅格和留白；窗口状态独立维护。 / Fixed page widths, grids, and gutters; window state is maintained separately. */
object StarLayout {
    val contentMaxWidth = TokenLayout.contentMaxWidth.dp
    val gutterCompact = TokenLayout.gutterCompact.dp
    val gutterMedium = TokenLayout.gutterMedium.dp
    val gutterExpanded = TokenLayout.gutterExpanded.dp
    val searchMaxWidth = TokenLayout.searchMaxWidth.dp
    val segmentsMaxWidth = TokenLayout.segmentsMaxWidth.dp
    val gridMinCompact = TokenLayout.gridMinCompact.dp
    val gridMin = TokenLayout.gridMin.dp
    val gridGapCompact = TokenLayout.gridGapCompact.dp
    val gridGap = TokenLayout.gridGap.dp
    val sidebarWidth = TokenLayout.sidebarWidth.dp
    val railWidth = TokenLayout.railWidth.dp
    val playbackTwoPaneMinWidth = TokenLayout.playbackTwoPaneMinWidth.dp
    val playbackTwoPaneMinHeight = TokenLayout.playbackTwoPaneMinHeight.dp
    const val panelDismissFraction = TokenLayout.panelDismissFraction
    val panelDismissVelocity = TokenLayout.panelDismissVelocity.dp
}

/** 自适应外壳共享断点。 / Shared adaptive-shell breakpoints. */
object StarBreakpoints {
    val medium = TokenBreakpoints.medium.dp
    val expanded = TokenBreakpoints.expanded.dp
}

/** 仅浮动控件使用阴影，普通内容保持平面。 / Elevation is reserved for floating controls; ordinary content stays flat. */
object StarElevation {
    val none = TokenElevation.none.dp
    val floating = TokenElevation.floating.dp
    val raised = TokenElevation.raised.dp
}

/** 状态层透明度，颜色方案按需派生。 / State-layer opacity used by derived color roles. */
object StarOpacity {
    const val subtle = TokenOpacity.subtle
    const val selected = TokenOpacity.selected
    const val focus = TokenOpacity.focus
    const val disabled = TokenOpacity.disabled
    const val scrim = TokenOpacity.scrim
    const val toast = TokenOpacity.toast
}
