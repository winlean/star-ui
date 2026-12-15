// Modified from Star Music: caller controls modal item, stable key, dismissal and accessibility copy.
package com.zxhhyj.ui.basic

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.kyant.shapes.UnevenRoundedRectangle
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarOpacity
import com.zxhhyj.ui.theme.StarPalette
import com.zxhhyj.ui.theme.StarTheme
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/** 底部 Sheet 的停靠位置。 / Resting positions of a bottom sheet. */
enum class BottomSheetValue { Hidden, HalfExpanded, Expanded }

/** 底部 Sheet 外观与交互参数。 / Bottom-sheet appearance and interaction parameters. */
@Immutable
class BottomSheetProperties(
    val animationSpec: AnimationSpec<Float> = spring(),
    val confirmValueChange: (BottomSheetValue) -> Boolean = { true },
    val skipHalfExpanded: Boolean = true,
    val scrimColor: Color = StarPalette.black.copy(alpha = StarOpacity.scrim),
)

/** Displays one caller-owned modal item; set item to null to close it and provide a stable saveable key. */
@Composable
fun <T : Any> SheetHost(
    item: T?,
    itemKey: (T) -> String,
    onDismissRequest: (T) -> Unit,
    closeLabel: String,
    modifier: Modifier = Modifier,
    properties: BottomSheetProperties = BottomSheetProperties(),
    sheetLayoutModifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val itemId = item?.let(itemKey)
    val latestItem by rememberUpdatedState(item)
    val latestItemId by rememberUpdatedState(itemId)
    val latestDismissRequest by rememberUpdatedState(onDismissRequest)
    val latestProperties by rememberUpdatedState(properties)
    val motion = rememberSaveable(saver = SheetMotionSaver) { AnchoredDraggableState(BottomSheetValue.Hidden) }
    val saveableStateHolder = rememberSaveableStateHolder()
    var retainedItem by remember { mutableStateOf(item) }
    var userTarget by remember(itemId) { mutableStateOf<BottomSheetValue?>(null) }

    fun dismissIfCurrent(id: String) {
        if (latestItemId == id) latestItem?.let(latestDismissRequest)
    }

    LaunchedEffect(item, userTarget) {
        if (item == null) {
            if (retainedItem != null) motion.animateTo(BottomSheetValue.Hidden, latestProperties.animationSpec)
            retainedItem = null
        } else {
            retainedItem = item
            val openingAnchor = snapshotFlow { motion.anchors.openingAnchor() }.filterNotNull().first()
            val target = userTarget?.takeIf { motion.anchors.hasPositionFor(it) }
                ?: motion.settledValue.takeIf { it != BottomSheetValue.Hidden && motion.anchors.hasPositionFor(it) }
                ?: openingAnchor
            motion.animateTo(target, latestProperties.animationSpec)
            if (target == BottomSheetValue.Hidden) {
                dismissIfCurrent(itemKey(item))
            } else {
                userTarget = null
            }
        }
    }

    val displayedItem = item ?: retainedItem
    Box(modifier.fillMaxSize()) {
        SheetScrim(
            color = properties.scrimColor,
            visible = displayedItem != null && motion.targetValue != BottomSheetValue.Hidden,
            interactive = item != null && motion.anchors.hasPositionFor(BottomSheetValue.Expanded),
            closeLabel = closeLabel,
            onDismiss = {
                if (latestProperties.confirmValueChange(BottomSheetValue.Hidden)) {
                    userTarget = BottomSheetValue.Hidden
                }
            },
        )
        if (displayedItem != null) {
            val displayedId = itemKey(displayedItem)
            key(displayedId) {
                val canDrag = item != null && userTarget != BottomSheetValue.Hidden &&
                    motion.settledValue != BottomSheetValue.Hidden
                SheetSurface(
                    modifier = Modifier.align(Alignment.TopCenter),
                    motion = motion,
                    properties = properties,
                    gesturesEnabled = canDrag,
                    onUserTarget = { target ->
                        if (latestProperties.confirmValueChange(target)) userTarget = target
                    },
                    onHiddenByDrag = { dismissIfCurrent(displayedId) },
                ) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        Box(sheetLayoutModifier) {
                            saveableStateHolder.SaveableStateProvider(displayedId) {
                                content(displayedItem)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetSurface(
    modifier: Modifier,
    motion: AnchoredDraggableState<BottomSheetValue>,
    properties: BottomSheetProperties,
    gesturesEnabled: Boolean,
    onUserTarget: (BottomSheetValue) -> Unit,
    onHiddenByDrag: () -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val positionalThreshold by rememberUpdatedState(with(density) { 56.dp.toPx() })
    val velocityThreshold by rememberUpdatedState(with(density) { 125.dp.toPx() })
    val latestProperties by rememberUpdatedState(properties)
    val latestOnHidden by rememberUpdatedState(onHiddenByDrag)
    val latestGesturesEnabled by rememberUpdatedState(gesturesEnabled)
    fun targetFor(velocity: Float): BottomSheetValue {
        val origin = motion.settledValue
        val target = sheetFlingTarget(motion.anchors, origin, motion.requireOffset(), velocity, positionalThreshold, velocityThreshold)
        return if (latestProperties.confirmValueChange(target)) target else origin
    }

    val fling = remember(motion) {
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                val target = targetFor(initialVelocity)
                settleAnchor(motion.requireOffset(), motion.anchors.positionOf(target), initialVelocity, latestProperties.animationSpec)
                if (target == BottomSheetValue.Hidden) latestOnHidden()
                return 0f
            }
        }
    }
    val nestedScroll = remember(motion) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                if (available.y < 0 && source == NestedScrollSource.UserInput) drag(available) else Offset.Zero

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
                if (source == NestedScrollSource.UserInput) drag(available) else Offset.Zero

            override suspend fun onPreFling(available: Velocity): Velocity =
                if (latestGesturesEnabled && available.y < 0 && motion.requireOffset() > motion.anchors.minPosition()) {
                    settle(available)
                } else {
                    Velocity.Zero
                }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = settle(available)

            private fun drag(available: Offset): Offset =
                if (latestGesturesEnabled) Offset(0f, motion.dispatchRawDelta(available.y)) else Offset.Zero

            private suspend fun settle(available: Velocity): Velocity {
                if (!latestGesturesEnabled || motion.requireOffset() == motion.anchors.positionOf(motion.settledValue)) {
                    return Velocity.Zero
                }
                val target = targetFor(available.y)
                motion.animateTo(target, latestProperties.animationSpec)
                if (target == BottomSheetValue.Hidden) latestOnHidden()
                return Velocity(0f, available.y)
            }
        }
    }
    val colors = StarTheme.colors
    val elevation = StarTheme.elevation.raised
    // 玻璃已有高光，旧版暗色海拔叠色只用于经典材质。 / Glass already supplies its own highlights.
    val sheetColor = if (colors.isDark && StarTheme.material == StarMaterial.Classic) {
        val overlayAlpha = (4.5f * ln(elevation.value + 1f) + 2f) / 100f
        colors.onSurface.copy(alpha = overlayAlpha).compositeOver(colors.surface)
    } else {
        colors.surface
    }
    // 不穿透调用方指定的不透明遮罩。 / An opaque scrim must also hide the sampled page.
    val scrim = properties.scrimColor
    val layer = if (scrim.isSpecified && scrim.alpha == 1f) null else LocalGlassLayer.current
    CompositionLocalProvider(LocalGlassLayer provides layer) {
        LayeredSurface(
            modifier = modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .positionSheet(motion, properties.skipHalfExpanded)
                .nestedScroll(nestedScroll)
                .anchoredDraggable(motion, Orientation.Vertical, enabled = gesturesEnabled, flingBehavior = fling)
                // 空白表面不应把点击交给后面的遮罩。 / Blank parts of the surface must not pass taps to the scrim.
                .pointerInput(Unit) { }
                .semantics {
                    if (gesturesEnabled) {
                        dismiss { onUserTarget(BottomSheetValue.Hidden); true }
                        if (motion.settledValue == BottomSheetValue.HalfExpanded) {
                            expand { onUserTarget(BottomSheetValue.Expanded); true }
                        } else if (motion.anchors.hasPositionFor(BottomSheetValue.HalfExpanded)) {
                            collapse { onUserTarget(BottomSheetValue.HalfExpanded); true }
                        }
                    }
                },
            shape = UnevenRoundedRectangle(
                topStart = StarTheme.shapes.input.cornerRadius,
                topEnd = StarTheme.shapes.input.cornerRadius,
                style = StarTheme.shapes.input.style,
            ),
            color = sheetColor,
            contentColor = colors.onSurface,
            elevation = elevation,
            overlay = true,
            content = content,
        )
    }
}

@Composable
private fun SheetScrim(color: Color, visible: Boolean, interactive: Boolean, closeLabel: String, onDismiss: () -> Unit) {
    if (!color.isSpecified) return
    val alpha by animateFloatAsState(if (visible) 1f else 0f, animationSpec = tween())
    val interactionModifier = if (interactive) {
        Modifier
            .semantics { contentDescription = closeLabel }
            .clickable(interactionSource = null, indication = null, onClick = onDismiss)
    } else {
        Modifier
    }
    Canvas(Modifier.fillMaxSize().then(interactionModifier)) {
        drawRect(color = color, alpha = alpha.coerceIn(0f, 1f))
    }
}

private fun Modifier.positionSheet(motion: AnchoredDraggableState<BottomSheetValue>, skipHalfExpanded: Boolean): Modifier =
    layout { measurable, constraints ->
        val sheet = measurable.measure(constraints)
        val anchors = bottomSheetAnchors(constraints.maxHeight, sheet.height, skipHalfExpanded)
        val target = motion.targetValue.takeIf { anchors.hasPositionFor(it) }
            ?: anchors.openingAnchor()
            ?: BottomSheetValue.Hidden
        motion.updateAnchors(anchors, target)
        layout(sheet.width, sheet.height) {
            sheet.place(0, motion.requireOffset().roundToInt())
        }
    }

/** 仅在内容超过半屏时提供半展开锚点。 / Provides a half-expanded anchor only for content taller than half the viewport. */
internal fun bottomSheetAnchors(viewportHeight: Int, sheetHeight: Int, skipHalfExpanded: Boolean): DraggableAnchors<BottomSheetValue> =
    DraggableAnchors {
        val height = viewportHeight.toFloat()
        BottomSheetValue.Hidden at height
        if (!skipHalfExpanded && sheetHeight > height / 2f) BottomSheetValue.HalfExpanded at height / 2f
        if (sheetHeight > 0) BottomSheetValue.Expanded at (height - sheetHeight).coerceAtLeast(0f)
    }

private fun DraggableAnchors<BottomSheetValue>.openingAnchor(): BottomSheetValue? = when {
    hasPositionFor(BottomSheetValue.HalfExpanded) -> BottomSheetValue.HalfExpanded
    hasPositionFor(BottomSheetValue.Expanded) -> BottomSheetValue.Expanded
    else -> null
}

/** 在相邻 Sheet 锚点之间按甩动速度或已跨过的距离选择落点。 / Chooses between adjacent sheet anchors using fling speed or distance traveled. */
internal fun sheetFlingTarget(
    anchors: DraggableAnchors<BottomSheetValue>,
    origin: BottomSheetValue,
    offset: Float,
    velocity: Float,
    positionalThreshold: Float,
    velocityThreshold: Float,
): BottomSheetValue {
    val lower = anchors.closestAnchor(offset, searchUpwards = false) ?: return origin
    val upper = anchors.closestAnchor(offset, searchUpwards = true) ?: return origin
    if (lower == upper) return lower
    if (abs(velocity) >= velocityThreshold) return if (velocity > 0f) upper else lower
    val movingDown = offset >= anchors.positionOf(origin)
    val distance = if (movingDown) offset - anchors.positionOf(lower) else anchors.positionOf(upper) - offset
    return if (movingDown == (distance >= positionalThreshold)) upper else lower
}

private val SheetMotionSaver = Saver<AnchoredDraggableState<BottomSheetValue>, String>(
    save = { it.settledValue.name },
    restore = { AnchoredDraggableState(BottomSheetValue.valueOf(it)) },
)
