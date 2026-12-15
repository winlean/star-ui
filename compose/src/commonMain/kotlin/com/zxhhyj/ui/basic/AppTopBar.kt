package com.zxhhyj.ui.basic

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.zxhhyj.ui.resources.Res
import com.zxhhyj.ui.resources.ic_material_keyboard_arrow_right
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.adaptiveContentHorizontalPadding
import com.zxhhyj.ui.theme.currentAdaptiveLayout
import kotlin.math.abs
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.vectorResource

val LocalAppBackHandler = compositionLocalOf<(() -> Unit)?> { null }

/** Accessible name of the page-level back action, localized by the host. */
val LocalAppBackLabel = compositionLocalOf { "Back" }

/** 常驻页面导航控件插槽；宿主可提供后退／前进，不改变标题栏高度。 / Host-provided persistent history controls without adding another toolbar row. */
val LocalAppNavigationControls = compositionLocalOf<(@Composable () -> Unit)?> { null }

/** 当前页面的稳定键；由导航宿主提供，用于恢复标题栏折叠进度。 / Page key provided by the host for top-bar progress. */
val LocalAppTopBarKey = compositionLocalOf { "" }

private object AppTopBarProgress {
    private val progress = mutableMapOf<String, Float>()
    private val active = mutableMapOf<String, StarTopBarState>()

    fun register(key: String, state: StarTopBarState) {
        if (key.isNotEmpty()) active[key] = state
    }

    fun unregister(key: String) {
        active.remove(key)
    }

    fun get(key: String): Float? = progress[key]

    fun captureAll() {
        active.forEach { (key, state) -> progress[key] = state.progress }
    }
}

/** 导航前抓取标题栏折叠进度；由宿主在切换页面前调用。 / Capture top-bar progress before navigation. */
fun captureAppTopBarProgress() = AppTopBarProgress.captureAll()

private val adaptiveToolbarHeight
    @Composable get() = currentAdaptiveLayout.toolbarHeight.dp

@Composable
private fun ToolbarSurface(
    modifier: Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    LayeredSurface(modifier, RectangleShape, StarTheme.colors.background, overlay = true) {
        Box(Modifier.padding(horizontal = adaptiveContentHorizontalPadding), contentAlignment = contentAlignment, content = content)
    }
}

/** 普通导航标题：固定栏与折叠后的标题共用，不随屏幕宽度放大。 / Shared navigation-title style for fixed and collapsed bars. */
private val navigationTitleTextStyle
    @Composable get() = StarTheme.typography.navigationTitle.copy(
        color = StarTheme.colors.onSurface,
        textAlign = TextAlign.Center,
    )

@Composable
private fun BackButton() {
    val backHandler = LocalAppBackHandler.current ?: return
    AppIconButton(
        onClick = backHandler,
        modifier = Modifier.size(StarTheme.sizes.actionLarge)
    ) {
        Icon(
            imageVector = vectorResource(Res.drawable.ic_material_keyboard_arrow_right),
            contentDescription = LocalAppBackLabel.current,
            tint = secondaryContentColor(accent = true),
            modifier = Modifier
                .size(StarTheme.sizes.backIcon)
                .rotate(if (LocalLayoutDirection.current == LayoutDirection.Ltr) 180f else 0f)
        )
    }
}

/** 统一标题栏 action 的颜色与间距。 / Apply the shared color and spacing contract to top-bar actions. */
@Composable
private fun RowScope.TopBarActionContent(content: @Composable RowScope.() -> Unit) {
    CompositionLocalProvider(LocalContentColor provides StarTheme.colors.primary) {
        content()
    }
}

/**
 * 折叠标题栏状态，对应 Material3 的 `TopAppBarState`。
 *
 * 展开态高度记 [expandedHeight]，折叠态高度记 [collapsedHeight]，[heightOffset] 在
 * `0`（展开）与 `-collapseRange`（折叠）之间变化；固定标题栏把两者设成同一高度，折叠距离为 0。
 * Collapsing top bar state aligned with Material3's `TopAppBarState`: `expandedHeight` and
 * `collapsedHeight` bound `heightOffset` between 0 (expanded) and `-collapseRange` (collapsed).
 * A fixed bar sets both heights equal, so the collapse range is 0.
 */
class StarTopBarState(private val contentScrollOffset: (() -> Float)? = null) {

    /** 展开态高度（工具栏 + 大标题区）。 / Height when expanded (toolbar plus the large title area). */
    var expandedHeight by mutableIntStateOf(0)

    /** 折叠态高度（工具栏，含可选分隔线）。 / Height when collapsed (toolbar, optional divider included). */
    var collapsedHeight by mutableIntStateOf(0)

    internal val followsContent: Boolean get() = contentScrollOffset != null
    private var nestedScrollOffset by mutableFloatStateOf(0f)

    /** 相对展开态的偏移（联动模式直接读取内容位置）。 / Offset from expanded, derived from content in linked mode. */
    var heightOffset: Float
        get() = (contentScrollOffset?.invoke()?.let { -it } ?: nestedScrollOffset)
            .coerceIn(-collapseRange, 0f)
        set(value) {
            // 联动模式只有一个滚动位置来源，不接受独立的标题栏偏移。
            // Linked mode has one scroll-position source, so independent offsets are ignored.
            if (!followsContent) nestedScrollOffset = value.coerceIn(-collapseRange, 0f)
        }

    /** 可折叠距离；固定栏为 0。 / Collapse distance; 0 for a fixed bar. */
    val collapseRange: Float
        get() = (expandedHeight - collapsedHeight).coerceAtLeast(0).toFloat()

    /** 折叠进度：0 展开、1 折叠。 / Collapse progress: 0 expanded, 1 collapsed. */
    val progress: Float
        get() {
            val range = collapseRange
            return if (range <= 0f) 1f else (abs(heightOffset) / range).coerceIn(0f, 1f)
        }

    /** 当前占用的高度，用于给内容让位。 / Height currently occupied, used to inset the content. */
    val currentHeight: Int
        get() = (expandedHeight + heightOffset).roundToInt()
            .coerceIn(minOf(collapsedHeight, expandedHeight), expandedHeight)
}

/**
 * 折叠标题栏滚动行为，对应 Material3 的 `TopAppBarScrollBehavior`。
 *
 * 默认 `exitUntilCollapsed`：手指上滑时先折叠标题栏，列表回到顶部后继续下拉才重新展开。
 * 传 `enterAlways = true` 则等价于 Material3 的 `enterAlwaysScrollBehavior`。
 * Collapsing top bar scroll behavior aligned with Material3's `TopAppBarScrollBehavior`.
 * The default is `exitUntilCollapsed`; `enterAlways = true` matches
 * `enterAlwaysScrollBehavior`.
 */
class StarTopBarScrollBehavior(
    val state: StarTopBarState = StarTopBarState(),
    private val enterAlways: Boolean = false,
) : NestedScrollConnection {

    private fun consume(delta: Float): Float {
        val range = state.collapseRange
        if (range <= 0f) return 0f
        val previous = state.heightOffset
        state.heightOffset = (previous + delta).coerceIn(-range, 0f)
        return state.heightOffset - previous
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (state.followsContent || state.collapseRange <= 0f) return Offset.Zero
        val consumes = available.y < 0f || (enterAlways && available.y > 0f)
        return if (consumes) Offset(x = 0f, y = consume(available.y)) else Offset.Zero
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (state.followsContent || state.collapseRange <= 0f || available.y <= 0f) return Offset.Zero
        // 列表已经到顶，剩余的下拉用来展开标题栏。 / The list is already at the top, so the leftover drag expands the bar.
        return Offset(x = 0f, y = consume(available.y))
    }

    companion object {
        /**
         * 配合固定展开态 contentPadding 使用，且列表首项不短于标题栏折叠距离。
         * 标题直接跟随列表位置，不额外消费滚动；拖动、惯性、程序定位与导航恢复均使用同一状态。
         * With stable expanded-height content padding and a first item at least as tall as the collapse range,
         * follow the list position without consuming deltas. Drag, fling, programmatic jumps and restoration share one state.
         */
        fun followingList(listState: LazyListState): StarTopBarScrollBehavior = StarTopBarScrollBehavior(
            state = StarTopBarState(contentScrollOffset = {
                if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat()
                else Float.POSITIVE_INFINITY
            }),
        )
    }
}

/** 默认行为：等价 Material3 `exitUntilCollapsedScrollBehavior`。 / Default behavior, matching Material3's exitUntilCollapsedScrollBehavior. */
@Composable
fun rememberStarTopBarScrollBehavior(): StarTopBarScrollBehavior =
    rememberPersistedTopBarScrollBehavior(enterAlways = false)

/** 立即展开行为：等价 Material3 `enterAlwaysScrollBehavior`。 / Matching Material3's enterAlwaysScrollBehavior. */
@Composable
fun rememberEnterAlwaysStarTopBarScrollBehavior(): StarTopBarScrollBehavior =
    rememberPersistedTopBarScrollBehavior(enterAlways = true)

@Composable
private fun rememberPersistedTopBarScrollBehavior(enterAlways: Boolean): StarTopBarScrollBehavior {
    val key = LocalAppTopBarKey.current
    val behavior = remember(key, enterAlways) { StarTopBarScrollBehavior(enterAlways = enterAlways) }
    DisposableEffect(key, behavior) {
        AppTopBarProgress.register(key, behavior.state)
        onDispose { AppTopBarProgress.unregister(key) }
    }
    LaunchedEffect(key, behavior) {
        val saved = AppTopBarProgress.get(key) ?: return@LaunchedEffect
        // 等标题栏量出折叠范围后再恢复，固定标题栏 range 永远为 0。
        // Wait for the collapse range before restoring; a fixed bar never gets one.
        repeat(120) {
            withFrameNanos { }
            val range = behavior.state.collapseRange
            if (range > 0f) {
                behavior.state.heightOffset = -range * saved
                return@LaunchedEffect
            }
        }
    }
    return behavior
}

/** 当前 Scaffold 提供的标题栏滚动行为。 / Top bar scroll behavior provided by the enclosing Scaffold. */
val LocalStarTopBarScrollBehavior = compositionLocalOf { StarTopBarScrollBehavior() }

/**
 * 固定标题栏：标题默认相对整栏居中，左右均可放置多个 action。
 * Fixed top bar with a centered title and independent leading/trailing action slots.
 *
 * [actions] 是旧版右侧插槽的兼容别名；新代码使用 [leadingActions] 与 [trailingActions]。
 * [actions] is the legacy trailing slot; prefer the symmetric action parameters.
 */
@Composable
fun AppCenterTopBar(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit = {},
    actions: (@Composable RowScope.() -> Unit)? = null,
    leadingActions: @Composable RowScope.() -> Unit = {},
    trailingActions: @Composable RowScope.() -> Unit = {},
) {
    val topBarState = LocalStarTopBarScrollBehavior.current.state
    var leadingWidth by remember { mutableIntStateOf(0) }
    var trailingWidth by remember { mutableIntStateOf(0) }
    // 测量结果先记下来，帧后再写进 scrollBehavior。
    // 直接在 onSizeChanged 里写 expandedHeight/collapsedHeight/heightOffset 会让布局重入：
    // 这几个值会立刻被同一帧的 offset/padding 读取，Compose/Web 上会抛
    // performMeasureAndLayout called during measure layout。
    var measuredHeight by remember { mutableIntStateOf(0) }
    LaunchedEffect(topBarState, measuredHeight) {
        if (measuredHeight > 0) {
            // 固定标题栏没有折叠距离，滚动行为不会消费滚动。
            topBarState.expandedHeight = measuredHeight
            topBarState.collapsedHeight = measuredHeight
            topBarState.heightOffset = 0f
        }
    }
    val actionSpacing = StarTheme.spacing.sm
    val widestActionWidth = maxOf(leadingWidth, trailingWidth)
    val titleHorizontalPadding = with(LocalDensity.current) { widestActionWidth.toDp() } +
        if (widestActionWidth > 0) actionSpacing else 0.dp
    ToolbarSurface(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { size ->
                // 只记录测量结果；真正的状态回写放到下面的 LaunchedEffect 里。
                // 在测量阶段直接写 expandedHeight / heightOffset 会让布局重入，
                // Compose/Web 上会抛 performMeasureAndLayout called during measure layout。
                measuredHeight = size.height
            }
            .clickable(enabled = false) {
                // 阻止点击穿透到底层内容。 / Prevent clicks from reaching the content below.
            },
    ) {
        Box(
            modifier = Modifier
                .height(adaptiveToolbarHeight)
                .fillMaxWidth()
                .padding(horizontal = titleHorizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalTextStyle provides navigationTitleTextStyle) {
                title()
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .onSizeChanged { leadingWidth = it.width },
            horizontalArrangement = Arrangement.spacedBy(actionSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LocalAppNavigationControls.current?.invoke()
            BackButton()
            TopBarActionContent(leadingActions)
        }
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .onSizeChanged { trailingWidth = it.width },
            horizontalArrangement = Arrangement.spacedBy(actionSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopBarActionContent(trailingActions)
            actions?.let { TopBarActionContent(it) }
        }
    }
}

/**
 * 可折叠标题栏：展开大标题左对齐；有返回键时折叠标题位于其右侧，否则居中。
 * Collapsing top bar: expanded title starts at the edge; collapsed title follows the back button or centers.
 *
 * [actions] 是旧版右侧插槽的兼容别名；新代码使用 [leadingActions] 与 [trailingActions]。
 * [actions] is the legacy trailing slot; prefer the symmetric action parameters.
 */
@Composable
fun AppTopBar(
    modifier: Modifier = Modifier,
    topBarProperties: TopBarProperties = TopBarProperties(),
    title: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    leadingActions: @Composable RowScope.() -> Unit = {},
    trailingActions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = adaptiveContentHorizontalPadding)
                .height(adaptiveToolbarHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            val titleStyle = if (currentAdaptiveLayout.pageTitleRole == "pageTitleCompact") {
                StarTheme.typography.pageTitleCompact
            } else {
                StarTheme.typography.pageTitle
            }
            CompositionLocalProvider(
                LocalTextStyle provides titleStyle.copy(color = StarTheme.colors.onSurface, textAlign = TextAlign.Start)
            ) {
                title()
            }
        }
    }
) {
    val topBarState = LocalStarTopBarScrollBehavior.current.state
    var contentSize by remember {
        mutableStateOf(IntSize.Zero)
    }
    var leadingWidth by remember { mutableIntStateOf(0) }
    var trailingWidth by remember { mutableIntStateOf(0) }
    // 同 AppCenterTopBar：测量结果先记账，帧后再写回，避免测量阶段改布局状态
    var measuredHeight by remember { mutableIntStateOf(0) }
    var measuredCollapsedHeight by remember { mutableIntStateOf(0) }
    LaunchedEffect(topBarState, measuredCollapsedHeight) {
        if (measuredCollapsedHeight > 0) topBarState.collapsedHeight = measuredCollapsedHeight
    }
    LaunchedEffect(topBarState, measuredHeight) {
        if (measuredHeight > 0) {
            topBarState.expandedHeight = measuredHeight
            // 布局变化后把偏移重新夹回新的折叠范围
            topBarState.heightOffset =
                topBarState.heightOffset.coerceIn(-topBarState.collapseRange, 0f)
        }
    }
    val actionSpacing = StarTheme.spacing.sm
    val widestActionWidth = maxOf(leadingWidth, trailingWidth)
    val titleHorizontalPadding = with(LocalDensity.current) { widestActionWidth.toDp() } +
        if (widestActionWidth > 0) actionSpacing else 0.dp
    val collapseToLeading = LocalAppBackHandler.current != null
    val collapsedStartPadding = if (collapseToLeading) {
        with(LocalDensity.current) { leadingWidth.toDp() } + actionSpacing
    } else {
        titleHorizontalPadding
    }
    val collapsedEndPadding = if (collapseToLeading) {
        with(LocalDensity.current) { trailingWidth.toDp() } + actionSpacing
    } else {
        titleHorizontalPadding
    }
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged {
                    // 同上：测量阶段只记录，状态回写推迟到帧后
                    measuredHeight = it.height
                }) {
            // 工具栏 + 分隔线决定折叠态高度，展开区决定折叠距离。
            // Toolbar plus divider define the collapsed height; the expanded area defines the collapse range.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(1f)
                    .onSizeChanged { measuredCollapsedHeight = it.height }
            ) {
            ToolbarSurface(
                modifier = Modifier
                    .clickable(enabled = false) {
                        // 阻止点击穿透到底层内容。 / Prevent clicks from reaching the content below.
                    }
                    .height(adaptiveToolbarHeight)
                    .fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd,
                content = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = collapsedStartPadding, end = collapsedEndPadding)
                            .offset {
                                return@offset IntOffset(
                                    x = 0,
                                    y = (contentSize.height + topBarState.heightOffset)
                                        .roundToInt()
                                        .coerceIn(0, contentSize.height)
                                )
                            },
                        contentAlignment = if (collapseToLeading) Alignment.CenterStart else Alignment.Center,
                    ) {
                        CompositionLocalProvider(
                            LocalTextStyle provides navigationTitleTextStyle.copy(
                                textAlign = if (collapseToLeading) TextAlign.Start else TextAlign.Center,
                            )
                        ) {
                            title()
                        }
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .onSizeChanged { leadingWidth = it.width },
                        horizontalArrangement = Arrangement.spacedBy(actionSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LocalAppNavigationControls.current?.invoke()
                        BackButton()
                        TopBarActionContent(leadingActions)
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .onSizeChanged { trailingWidth = it.width },
                        horizontalArrangement = Arrangement.spacedBy(actionSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TopBarActionContent(trailingActions)
                        TopBarActionContent(actions)
                    }
                }
            )
            if (topBarProperties.showDivider) {
                AppDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            // Scroll updates only this layer, not the title, actions or frosted surface.
                            alpha = topBarState.progress
                            clip = alpha < 1f
                        }
                )
            }
            }
            Box(modifier = Modifier
                // Clip in the original slot before translating: a translucent toolbar cannot hide the old title.
                .clipToBounds()
                .offset {
                    return@offset IntOffset(
                        x = 0,
                        y = topBarState.heightOffset.roundToInt()
                    )
                }
                .surface(RectangleShape, StarTheme.colors.background, overlay = true)
                .onSizeChanged {
                    contentSize = it
                }
                .clickable(enabled = false) {
                    //用户修复点击事件穿透的问题
                }
            ) {
                content.invoke()
            }
        }

    }
}

/**
 * @param showDivider 是否显示中间的线条
 */
class TopBarProperties(val showDivider: Boolean = true)
