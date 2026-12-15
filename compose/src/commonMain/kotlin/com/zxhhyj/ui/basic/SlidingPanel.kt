// Modified from Star Music for Star UI: generic sliding panel.
package com.zxhhyj.ui.basic

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.roundToInt

/** Collapsed and expanded states of the sliding panel. */
enum class PanelState { COLLAPSED, EXPANDED }

/** Externally controlled panel state. */
@Stable
class PanelController(panelStateMutableState: MutableState<PanelState>) {
    var panelState by panelStateMutableState
        private set

    fun swipeTo(state: PanelState) {
        panelState = state
    }
}

/** 默认启用跨尺寸拖动；距离与甩动速度阈值由主题令牌统一定义。 / Enables dragging at every size by default, using the theme's distance and velocity thresholds. */
@Composable
fun SlidingPanel(
    modifier: Modifier = Modifier,
    panelHeight: Dp,
    panelController: PanelController,
    panelAnimationSpec: AnimationSpec<Float> = SpringSpec(),
    gesturesEnabled: Boolean = true,
    content: @Composable () -> Unit,
    panel: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.BottomCenter) {
        val requestedState = panelController.panelState
        val density = LocalDensity.current
        val travel = with(density) { (maxHeight - panelHeight).toPx().coerceAtLeast(0f) }
        val thresholdFraction = StarTheme.layout.panelDismissFraction
        val flingPolicy = PanelFlingPolicy(
            fraction = thresholdFraction,
            velocityThreshold = with(density) { StarTheme.layout.panelDismissVelocity.toPx() },
        )
        val anchors = remember(travel, if (travel == 0f) requestedState else null) {
            DraggableAnchors {
                if (travel > 0f) {
                    PanelState.EXPANDED at 0f
                    PanelState.COLLAPSED at travel
                } else {
                    requestedState at 0f
                }
            }
        }
        val dragState = remember(panelController) { AnchoredDraggableState(requestedState, anchors) }
        SideEffect { dragState.updateAnchors(anchors, requestedState) }
        LaunchedEffect(dragState, requestedState, panelAnimationSpec) {
            dragState.animateTo(requestedState, panelAnimationSpec)
        }

        val latestPolicy by rememberUpdatedState(flingPolicy)
        val latestAnimationSpec by rememberUpdatedState(panelAnimationSpec)
        val flingBehavior = remember(dragState, panelController) {
            object : FlingBehavior {
                override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                    val requestBeforeFling = panelController.panelState
                    val from = dragState.requireOffset()
                    val origin = dragState.settledValue
                    val target = if (requestBeforeFling == origin) {
                        latestPolicy.target(origin, from, dragState.anchors.maxPosition(), initialVelocity)
                    } else {
                        requestBeforeFling
                    }
                    settleAnchor(from, dragState.anchors.positionOf(target), initialVelocity, latestAnimationSpec)
                    if (panelController.panelState == requestBeforeFling) panelController.swipeTo(target)
                    return 0f
                }
            }
        }

        // 收起时面板位于正文的预留区，沿用外层背景，不必录制整页。
        // The collapsed panel sits in the bottom padding. Only capture the body when they overlap.
        val overlapsBody by remember(dragState, travel) { derivedStateOf { dragState.offset < travel } }
        val panelLayer = if (overlapsBody) rememberGlassLayer(includePage = true) else null
        Box(Modifier.fillMaxSize().then(panelLayer?.capture ?: Modifier).padding(bottom = panelHeight)) { content() }

        val overscrollThreshold = with(density) { (maxHeight * thresholdFraction).toPx() }
        val collapseOnOverscroll = remember(panelController, requestedState, gesturesEnabled, overscrollThreshold) {
            object : NestedScrollConnection {
                private var overscroll = 0f

                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (available.y < 0f) overscroll = 0f
                    return Offset.Zero
                }

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    // 滚动子项优先，只有顶部剩余的下拉才收起面板。 / Scroll children first; only a leftover pull at the top collapses the panel.
                    if (!gesturesEnabled || panelController.panelState != PanelState.EXPANDED || available.y <= 0f) {
                        return Offset.Zero
                    }
                    overscroll += available.y
                    if (overscroll >= overscrollThreshold) {
                        overscroll = 0f
                        panelController.swipeTo(PanelState.COLLAPSED)
                    }
                    return Offset(0f, available.y)
                }
            }
        }
        Box(
            Modifier
                .absoluteOffset { IntOffset(0, dragState.requireOffset().roundToInt()) }
                .fillMaxSize()
                .nestedScroll(collapseOnOverscroll)
                .anchoredDraggable(
                    state = dragState,
                    orientation = Orientation.Vertical,
                    enabled = gesturesEnabled && travel > 0f,
                    flingBehavior = flingBehavior,
                ),
        ) {
            CompositionLocalProvider(LocalGlassLayer provides (panelLayer ?: LocalGlassLayer.current), content = panel)
        }
    }
}

/** 从上次停靠位置计算相对拖动距离，高速甩动可越过距离限制。 / Measures travel from the last settled anchor; a fast fling can bypass the distance threshold. */
internal class PanelFlingPolicy(private val fraction: Float, private val velocityThreshold: Float) {
    fun target(origin: PanelState, offset: Float, travel: Float, velocity: Float): PanelState {
        if (travel <= 0f) return origin
        val expand = origin == PanelState.COLLAPSED
        val distance = if (expand) travel - offset else offset
        val speedTowardTarget = if (expand) -velocity else velocity
        return if (distance > 0f && (distance >= travel * fraction || speedTowardTarget >= velocityThreshold)) {
            if (expand) PanelState.EXPANDED else PanelState.COLLAPSED
        } else {
            origin
        }
    }
}

/** 在 anchoredDraggable 持有拖动锁时落到锚点。 / Settles at an anchor while anchoredDraggable holds the drag lock. */
internal suspend fun ScrollScope.settleAnchor(from: Float, to: Float, velocity: Float, spec: AnimationSpec<Float>) {
    if (!from.isFinite() || !to.isFinite() || from == to) return
    var offset = from
    animate(from, to, velocity, spec) { value, _ -> offset += scrollBy(value - offset) }
    scrollBy(to - offset)
}
