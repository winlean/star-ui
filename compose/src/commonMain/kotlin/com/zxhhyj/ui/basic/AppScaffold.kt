package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.theme.LocalAppWindowSize
import com.zxhhyj.ui.theme.availableAppWindowSize
import com.zxhhyj.ui.theme.providedAppWindowSize

private val NothingPaddingValues = PaddingValues()

/**
 * 页面骨架：内容铺满整页，标题栏覆盖在内容之上；标题栏展开态高度通过 content 的内边距传入。
 * 折叠时保持此内边距稳定，避免列表因逐帧改变 padding 而重新锚定首可见项。
 *
 * 底部栏的高度用 [SubcomposeLayout] 先量后放，而不是 `onSizeChanged` 写状态再回来改 padding：
 * 后者在测量阶段修改影响布局的状态，会形成「测量→改状态→再测量」的环。Android 上表现为多一帧，
 * 但在 Compose/Web (wasm) 上会直接抛 `performMeasureAndLayout called during measure layout`，
 * 并伴随栈溢出。先因子测量、再布局把这条反馈彻底断掉。
 * The body fills the page and the bar draws on top. The bottom bar is measured first inside a
 * [SubcomposeLayout] and only then do we lay out the content, so no size feedback loop exists.
 */
@Composable
fun AppScaffold(
    modifier: Modifier,
    contentModifier: Modifier = Modifier,
    insetPaddingValues: PaddingValues = NothingPaddingValues,
    adaptiveContent: Boolean = true,
    scrollBehavior: StarTopBarScrollBehavior = rememberStarTopBarScrollBehavior(),
    topBar: (@Composable () -> Unit)? = null,
    bottomNavigationBar: @Composable (ColumnScope.() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val layoutDirection = LocalLayoutDirection.current
    // 顶栏采样正文及其底图，不录制顶栏本身。 / Sample the body and its backdrop, never the bar itself.
    val toolbarLayer = if (topBar != null) rememberGlassLayer(includePage = true) else null
    // 注意：这里**不能**读 scrollBehavior.state.expandedHeight。那个值由标题栏在自己测量时写回，
    // 在组合阶段读它就会形成「测量→写状态→重组→再测量」的环——Android 上只是慢一帧，
    // Compose/Web (wasm) 会直接抛 performMeasureAndLayout called during measure layout。
    // 标题栏展开高度改为在 SubcomposeLayout 里先量出来（见下）。

    BoxWithConstraints(
        modifier = modifier.nestedScroll(scrollBehavior),
        contentAlignment = Alignment.TopCenter
    ) {
        val windowSize = providedAppWindowSize ?: availableAppWindowSize()
        CompositionLocalProvider(LocalAppWindowSize provides windowSize) {
            val containerModifier = if (adaptiveContent) {
                Modifier
                    .fillMaxHeight()
                    .widthIn(max = windowSize.adaptiveLayout.contentMaxWidth.dp)
                    .fillMaxWidth()
            } else {
                Modifier.fillMaxSize()
            }

            SubcomposeLayout(modifier = containerModifier) { constraints ->
                val barConstraints = constraints.copy(minWidth = 0, minHeight = 0)
                // 1) 先量标题栏：它的展开高度决定内容顶部的内边距
                val topPlaceables = if (topBar == null) {
                    emptyList()
                } else {
                    subcompose("topBar") {
                        CompositionLocalProvider(
                            LocalStarTopBarScrollBehavior provides scrollBehavior,
                            LocalGlassLayer provides toolbarLayer,
                        ) {
                            topBar()
                        }
                    }.map { it.measure(barConstraints) }
                }
                val topHeight = topPlaceables.maxOfOrNull { it.height } ?: 0
                // MeasureScope 本身就是 Density，toDp() 可直接用
                val contentPadding = PaddingValues(
                    top = insetPaddingValues.calculateTopPadding() + topHeight.toDp(),
                    bottom = insetPaddingValues.calculateBottomPadding(),
                    start = insetPaddingValues.calculateLeftPadding(layoutDirection),
                    end = insetPaddingValues.calculateRightPadding(layoutDirection),
                )

                // 2) 再量底部栏，拿到高度后再决定内容可用高度
                val bottomPlaceables = if (bottomNavigationBar == null) {
                    emptyList()
                } else {
                    subcompose("bottomBar") {
                        CompositionLocalProvider(LocalStarTopBarScrollBehavior provides scrollBehavior) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                bottomNavigationBar()
                            }
                        }
                    }.map { it.measure(barConstraints) }
                }
                val bottomHeight = bottomPlaceables.maxOfOrNull { it.height } ?: 0

                // 2) 内容在扣掉底栏高度后的约束下测量
                val contentConstraints = constraints.copy(
                    minHeight = (constraints.minHeight - bottomHeight).coerceAtLeast(0),
                    maxHeight = (constraints.maxHeight - bottomHeight).coerceAtLeast(0),
                )
                val contentPlaceables = subcompose("content") {
                    CompositionLocalProvider(LocalStarTopBarScrollBehavior provides scrollBehavior) {
                        Box(modifier = Modifier.fillMaxSize().then(toolbarLayer?.capture ?: Modifier).then(contentModifier)) {
                            content(contentPadding)
                        }
                    }
                }.map { it.measure(contentConstraints) }

                val width = if (constraints.hasBoundedWidth) {
                    constraints.maxWidth
                } else {
                    (contentPlaceables.maxOfOrNull { it.width } ?: 0)
                        .coerceAtLeast(bottomPlaceables.maxOfOrNull { it.width } ?: 0)
                }
                val height = if (constraints.hasBoundedHeight) {
                    constraints.maxHeight
                } else {
                    ((contentPlaceables.maxOfOrNull { it.height } ?: 0) + bottomHeight)
                }

                layout(width, height) {
                    contentPlaceables.forEach { it.place(0, 0) }
                    topPlaceables.forEach { it.place(0, 0) }
                    var y = height - bottomHeight
                    bottomPlaceables.forEach { placeable ->
                        placeable.place(0, y)
                        y += placeable.height
                    }
                }
            }
        }
    }
}
