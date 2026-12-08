package com.zxhhyj.ui.basic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * 懒列表右侧滚动条：滚动时出现，可按住拖动，内容不足时不显示。
 * Lazy-list scrollbar: appears while scrolling, supports press-and-drag, hidden when content fits.
 */
@Composable
fun AppVerticalScrollBar(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    alwaysVisible: Boolean = false,
) {
    val layoutInfo = listState.layoutInfo
    // All items may be partially visible while the list still has a scroll range (including a tall single item).
    if (layoutInfo.totalItemsCount <= 0 || layoutInfo.visibleItemsInfo.isEmpty() ||
        (!listState.canScrollForward && !listState.canScrollBackward)
    ) return

    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val minThumbPx = with(density) { StarTheme.sizes.scrollbarMinThumbHeight.toPx() }
    var dragging by remember { mutableStateOf(false) }
    var dragGesture by remember { mutableIntStateOf(0) }
    var revealed by remember(listState) { mutableStateOf(false) }

    // 注意：这里不要在组合阶段算 geometry。轨道高度是测量阶段得到的，
    // 组合期读它（再喂回 .height()）会形成「测量→写状态→重组→再测量」的环，
    // 在 Compose/Web 上直接抛 performMeasureAndLayout called during measure layout。
    // 滑块的位置和高度改在下面的 layout 修饰符里按约束算。

    LaunchedEffect(listState) {
        // 即便瞬时跳转或短按在两次快照之间完成，滚动位置/手势序号的变化仍会重新计时。
        // Position and gesture sequence changes restart the timer even if a jump or quick press
        // starts and ends between snapshots. While active, no hide timer is needed.
        snapshotFlow {
            if (listState.isScrollInProgress || dragging) {
                ScrollbarActivity(active = true)
            } else {
                ScrollbarActivity(
                    active = false,
                    firstIndex = listState.firstVisibleItemIndex,
                    firstOffset = listState.firstVisibleItemScrollOffset,
                    dragGesture = dragGesture,
                )
            }
        }.map { it.active }.collectScrollbarVisibility { revealed = it }
    }

    AnimatedVisibility(
        visible = alwaysVisible || dragging || revealed,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(StarTheme.sizes.scrollbarHitWidth)
                .pointerInput(listState, minThumbPx) {
                    // The track and item sizes may change during a drag (e.g. when the title collapses).
                    // Read them per event, not as pointerInput keys, so the grab survives layout changes.
                    var scrollJob: Job? = null
                    try {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            scrollJob?.cancel()
                            val initial = listState.scrollbarGeometry(size.height.toFloat(), minThumbPx)
                            val grabbedThumb = initial.grabFraction(down.position.y)
                            val grabFraction = grabbedThumb ?: 0.5f
                            var released = false
                            var lastTarget: ScrollbarTarget? = null
                            dragging = true
                            dragGesture++
                            down.consume()

                            fun seekTo(y: Float) {
                                val current = listState.scrollbarGeometry(size.height.toFloat(), minThumbPx)
                                if (current.totalCount <= 0) return
                                val target = current.target(current.progressAt(y, grabFraction))
                                if (target == lastTarget && scrollJob?.isCancelled == false) return
                                lastTarget = target
                                // Only the latest seek may run, but releasing the pointer must not cancel it.
                                scrollJob?.cancel()
                                scrollJob = scope.launch { listState.seekScrollbarTarget(target) }
                            }

                            try {
                                // Track clicks center the thumb; grabbing the thumb itself preserves the grab offset.
                                if (grabbedThumb == null) seekTo(down.position.y)
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    // Compose reports system cancellation as an already-consumed synthetic UP.
                                    if (change.isConsumed) break
                                    val moved = change.position.y != change.previousPosition.y
                                    if (change.changedToUp()) {
                                        change.consume()
                                        // Do not remap an unchanged release after the track was resized by the seek.
                                        if (moved) seekTo(change.position.y)
                                        released = true
                                        break
                                    }
                                    if (change.pressed) {
                                        change.consume()
                                        if (moved) seekTo(change.position.y)
                                    }
                                }
                            } finally {
                                // A normal UP commits the final position; an interrupted gesture cancels it.
                                if (!released) scrollJob?.cancel()
                                dragging = false
                            }
                        }
                    } finally {
                        scrollJob?.cancel()
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = StarTheme.spacing.xs)
                    .width(StarTheme.sizes.scrollbarWidth)
                    .layout { measurable, constraints ->
                        // 轨道高度 = 滑块可用的最大高度；在测量阶段读取是安全的（只读不写）
                        val track = constraints.maxHeight.toFloat()
                        val geometry = listState.scrollbarGeometry(track, minThumbPx)
                        val thumb = geometry.thumbHeight.roundToInt()
                            .coerceIn(1, constraints.maxHeight.coerceAtLeast(1))
                        val placeable = measurable.measure(
                            constraints.copy(minHeight = thumb, maxHeight = thumb)
                        )
                        layout(placeable.width, placeable.height) {
                            placeable.place(0, geometry.thumbTop.roundToInt())
                        }
                    }
                    .clip(CircleShape)
                    .background(
                        StarTheme.colors.onSurfaceVariant.copy(alpha = if (dragging) 0.72f else 0.45f)
                    )
            )
        }
    }
}

private data class ScrollbarActivity(
    val active: Boolean,
    val firstIndex: Int = 0,
    val firstOffset: Int = 0,
    val dragGesture: Int = 0,
)

private fun LazyListState.scrollbarGeometry(trackHeight: Float, minThumbHeight: Float): ScrollbarGeometry {
    val info = layoutInfo
    return ScrollbarMath.geometry(
        trackHeight = trackHeight,
        minThumbHeight = minThumbHeight,
        viewportStart = info.viewportStartOffset,
        viewportEnd = info.viewportEndOffset,
        beforePadding = info.beforeContentPadding,
        afterPadding = info.afterContentPadding,
        totalCount = info.totalItemsCount,
        visibleItems = info.visibleItemsInfo.map { ScrollbarItem(it.index, it.size) },
        itemSpacing = info.mainAxisItemSpacing,
        firstVisibleIndex = firstVisibleItemIndex,
        firstVisibleOffset = firstVisibleItemScrollOffset,
        canScrollBackward = canScrollBackward,
        canScrollForward = canScrollForward,
    )
}

/** Jumping to the last item's top is not enough when that item is taller than the viewport. */
private suspend fun LazyListState.seekScrollbarTarget(target: ScrollbarTarget) {
    val count = layoutInfo.totalItemsCount
    if (count <= 0) return
    if (!target.end) {
        scrollToItem(target.index.coerceIn(0, count - 1), target.offset)
        return
    }
    scrollToItem(count - 1)
    val info = layoutInfo
    val last = info.visibleItemsInfo.lastOrNull { it.index == info.totalItemsCount - 1 } ?: return
    val remaining = ScrollbarMath.remainingToEnd(last.offset, last.size, info.viewportEndOffset, info.afterContentPadding)
    if (remaining > 0f && canScrollForward) scrollBy(remaining)
}

internal data class ScrollbarItem(val index: Int, val size: Int)
internal data class ScrollbarTarget(val index: Int, val offset: Int = 0, val end: Boolean = false)

/** One model for thumb drawing, pointer hit testing and continuous item/offset seeking. */
internal data class ScrollbarGeometry(
    val trackHeight: Float,
    val thumbHeight: Float,
    val progress: Float,
    val totalCount: Int,
    val estimatedItemExtent: Float,
    val scrollableItems: Float,
) {
    val travel: Float get() = (trackHeight - thumbHeight).coerceAtLeast(0f)
    val thumbTop: Float get() = travel * progress

    fun grabFraction(y: Float): Float? =
        if (thumbHeight > 0f && y >= thumbTop && y <= thumbTop + thumbHeight) {
            ((y - thumbTop) / thumbHeight).coerceIn(0f, 1f)
        } else null

    fun progressAt(y: Float, grabFraction: Float): Float {
        if (trackHeight <= 0f || !y.isFinite()) return progress
        // Pointer pixels stop just inside the layout bounds on some devices. Snap that last pixel too.
        val trackEdge = minOf(1f, trackHeight / 4f)
        if (y <= trackEdge) return 0f
        if (y >= trackHeight - trackEdge) return 1f
        return if (travel > 0f) {
            val top = y - thumbHeight * grabFraction.coerceIn(0f, 1f)
            val edge = minOf(0.5f, travel / 4f)
            when {
                top <= edge -> 0f
                top >= travel - edge -> 1f
                else -> (top / travel).coerceIn(0f, 1f)
            }
        } else {
            // Even a tiny viewport whose minimum thumb covers it remains addressable.
            (y / trackHeight).coerceIn(0f, 1f)
        }
    }

    fun target(position: Float): ScrollbarTarget {
        if (totalCount <= 0 || position <= 0f || !position.isFinite()) return ScrollbarTarget(0)
        // An approximate visible-count estimate must never limit the exact end of the list.
        if (position >= 1f) return ScrollbarTarget(totalCount - 1, end = true)
        val item = (position * scrollableItems).coerceIn(0f, totalCount.toFloat())
        val index = item.toInt().coerceIn(0, totalCount - 1)
        val offset = ((item - index) * estimatedItemExtent).roundToInt().coerceAtLeast(0)
        return ScrollbarTarget(index, offset)
    }
}

/** 滚动条几何计算，独立出来便于测试。 / Scrollbar geometry, extracted for testability. */
internal object ScrollbarMath {
    fun geometry(
        trackHeight: Float,
        minThumbHeight: Float,
        viewportStart: Int,
        viewportEnd: Int,
        beforePadding: Int,
        afterPadding: Int,
        totalCount: Int,
        visibleItems: List<ScrollbarItem>,
        itemSpacing: Int,
        firstVisibleIndex: Int,
        firstVisibleOffset: Int,
        canScrollBackward: Boolean,
        canScrollForward: Boolean,
    ): ScrollbarGeometry {
        val track = trackHeight.coerceAtLeast(0f)
        val viewport = (viewportEnd.toFloat() - viewportStart - beforePadding - afterPadding).coerceAtLeast(0f)
        val sizes = visibleItems.map { it.size.toFloat() }.sorted()
        val typicalExtent = ((sizes.getOrNull(sizes.size / 2) ?: 1f) + itemSpacing).coerceAtLeast(1f)
        val measured = visibleItems.sumOf { it.size.toLong() }.toFloat() +
            (visibleItems.size - 1).coerceAtLeast(0).toFloat() * itemSpacing
        val estimatedContent = if (totalCount <= visibleItems.size) measured else
            maxOf(measured, typicalExtent * totalCount - itemSpacing)
        val scrollable = canScrollBackward || canScrollForward
        // Even if heterogeneous item sizes cause an underestimate, keep positive thumb travel.
        val content = maxOf(estimatedContent, viewport + if (scrollable) 1f else 0f, 1f)
        val estimatedExtent = (content / totalCount.coerceAtLeast(1)).coerceAtLeast(1f)
        val span = ((content - viewport) / estimatedExtent).coerceAtLeast(0f)
        val firstExtent = ((visibleItems.firstOrNull { it.index == firstVisibleIndex }?.size?.toFloat()
            ?: typicalExtent - itemSpacing) + itemSpacing).coerceAtLeast(1f)
        val scrolled = firstVisibleIndex + firstVisibleOffset / firstExtent
        val thumb = if (scrollable) {
            val maxThumb = (track - minOf(1f, track / 2f)).coerceAtLeast(0f)
            (track * viewport / content).coerceIn(minThumbHeight.coerceIn(0f, maxThumb), maxThumb)
        } else track
        val travel = track - thumb
        // Heterogeneous items can make estimates overshoot either edge. Reserve the exact endpoint
        // for canScroll == false, including after integer pixel rounding of the thumb.
        val interiorMargin = if (travel > 0f) minOf(1f / travel, 0.25f) else 0f
        val progress = when {
            !canScrollBackward -> 0f
            !canScrollForward -> 1f
            span > 0f -> (scrolled / span).coerceIn(interiorMargin, 1f - interiorMargin)
            else -> 0.5f
        }
        return ScrollbarGeometry(track, thumb, progress, totalCount, estimatedExtent, span)
    }

    fun remainingToEnd(lastOffset: Int, lastSize: Int, viewportEnd: Int, afterPadding: Int): Float =
        (lastOffset.toFloat() + lastSize + afterPadding - viewportEnd).coerceAtLeast(0f)
}
