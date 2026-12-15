package com.zxhhyj.ui.basic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.zxhhyj.starui.tokens.StarAdaptiveLayout
import com.zxhhyj.starui.tokens.StarNavigationMode
import com.zxhhyj.ui.theme.LocalAppWindowSize
import com.zxhhyj.ui.theme.LocalContentAlpha
import com.zxhhyj.ui.theme.LocalContentColor
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.availableAppWindowSize

class StarNavigationEntry<K : Any>(
    val id: K,
    val label: String,
    val icon: @Composable () -> Unit,
    val enabled: Boolean = true,
)

/** Uses the available width for navigation and its page; gutter pads the body without changing content's inset padding. */
@Composable
fun <K : Any> StarAdaptiveScaffold(
    entries: List<StarNavigationEntry<K>>,
    selectedId: K?,
    onSelect: (K) -> Unit,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
    adaptiveContent: Boolean = true,
    gutter: Boolean = true,
    scrollBehavior: StarTopBarScrollBehavior = rememberStarTopBarScrollBehavior(),
    topBar: (@Composable () -> Unit)? = null,
    navigationHeader: (@Composable (StarNavigationMode) -> Unit)? = null,
    navigationFooter: (@Composable (StarNavigationMode) -> Unit)? = null,
    navigationVisible: (StarAdaptiveLayout) -> Boolean = { true },
    entriesForLayout: ((StarAdaptiveLayout) -> List<StarNavigationEntry<K>>)? = null,
    navigationContent: (@Composable (StarAdaptiveLayout) -> Unit)? = null,
    bottomBar: (@Composable (StarAdaptiveLayout) -> Unit)? = null,
    insetPaddingValues: PaddingValues = PaddingValues(),
    content: @Composable (PaddingValues) -> Unit,
) {
    // Do not cover an explicit StarGlassBackdrop with the scaffold's solid page colour.
    val hasBackdrop = StarTheme.material == StarMaterial.LiquidGlass && LocalGlassLayer.current != null
    val base = if (hasBackdrop) Modifier else Modifier.background(StarTheme.colors.background)
    BoxWithConstraints(modifier.fillMaxSize().then(base).windowInsetsPadding(windowInsets)) {
        val windowSize = availableAppWindowSize()
        val policy = windowSize.adaptiveLayout
        val bottom = policy.navigation == StarNavigationMode.Bottom
        val showNavigation = navigationVisible(policy)
        CompositionLocalProvider(LocalAppWindowSize provides windowSize) {
            Layout(
                modifier = Modifier.fillMaxSize(),
                content = {
                    Box {
                        if (showNavigation) {
                            if (navigationContent != null) {
                                navigationContent(policy)
                            } else {
                                val navigationEntries = entriesForLayout?.invoke(policy) ?: entries
                                if (bottom) {
                                    AdaptiveBottomNavigation(policy, navigationEntries, selectedId, onSelect)
                                } else {
                                    AdaptiveSideNavigation(policy.navigation, navigationEntries, selectedId, onSelect, navigationHeader, navigationFooter)
                                }
                            }
                        }
                    }
                    Box(Modifier.clipToBounds()) {
                        AppScaffold(
                            modifier = Modifier.fillMaxSize(),
                            contentModifier = if (gutter) Modifier.padding(horizontal = policy.gutter.dp).then(contentModifier) else contentModifier,
                            insetPaddingValues = insetPaddingValues,
                            adaptiveContent = adaptiveContent,
                            scrollBehavior = scrollBehavior,
                            topBar = topBar,
                            content = content,
                        )
                    }
                    Box { bottomBar?.invoke(policy) }
                },
            ) { measurables, constraints ->
                val width = if (constraints.hasBoundedWidth) constraints.maxWidth
                else constraints.constrainWidth(windowSize.width.roundToPx())
                val height = if (constraints.hasBoundedHeight) constraints.maxHeight
                else constraints.constrainHeight(windowSize.height.roundToPx())
                val navigationConstraints = when {
                    !showNavigation -> Constraints.fixed(0, 0)
                    bottom -> Constraints(minWidth = width, maxWidth = width, maxHeight = height)
                    else -> Constraints.fixed(policy.navigationWidth.dp.roundToPx().coerceAtMost(width), height)
                }
                val navigation = measurables[0].measure(navigationConstraints)
                val bodyX = if (bottom) 0 else navigation.width
                val bodyWidth = width - bodyX
                val bodyAvailableHeight = height - if (bottom) navigation.height else 0
                val persistentBar = measurables[2].measure(
                    Constraints(minWidth = bodyWidth, maxWidth = bodyWidth, maxHeight = bodyAvailableHeight),
                )
                val body = measurables[1].measure(Constraints.fixed(bodyWidth, bodyAvailableHeight - persistentBar.height))
                // Page and persistent bar stay in separate composition slots across layout changes.
                layout(width, height) {
                    body.placeRelative(bodyX, 0)
                    persistentBar.placeRelative(bodyX, body.height)
                    if (showNavigation) navigation.placeRelative(0, if (bottom) bodyAvailableHeight else 0)
                }
            }
        }
    }
}

@Composable
private fun <K : Any> AdaptiveBottomNavigation(
    policy: StarAdaptiveLayout,
    entries: List<StarNavigationEntry<K>>,
    selectedId: K?,
    onSelect: (K) -> Unit,
) {
    val spacing = StarTheme.spacing
    val border = StarTheme.sizes.border
    val minItemHeight = (policy.navigationHeight.dp - border - spacing.xs * 2).coerceAtLeast(0.dp)
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    LayeredSurface(
        modifier = Modifier.fillMaxWidth().heightIn(min = policy.navigationHeight.dp),
        shape = if (glass) StarTheme.shapes.navigationRailItem else RectangleShape,
    ) {
        Column {
            if (!glass) AppDivider(Modifier.fillMaxWidth(), thickness = border)
            GlassSelectionTrack(Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.xs)) {
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    entries.forEach { entry ->
                        key(entry.id) {
                            AdaptiveNavigationItem(entry, entry.id == selectedId, onSelect, policy.navigation,
                                modifier = Modifier.weight(1f), minHeight = minItemHeight)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <K : Any> AdaptiveSideNavigation(
    mode: StarNavigationMode,
    entries: List<StarNavigationEntry<K>>,
    selectedId: K?,
    onSelect: (K) -> Unit,
    header: (@Composable (StarNavigationMode) -> Unit)?,
    footer: (@Composable (StarNavigationMode) -> Unit)?,
) {
    val rail = mode == StarNavigationMode.Rail
    val spacing = StarTheme.spacing
    val sizes = StarTheme.sizes
    val alignment = if (rail) Alignment.CenterHorizontally else Alignment.Start
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    LayeredSurface(
        modifier = if (glass && !rail) Modifier.fillMaxSize().padding(spacing.sm) else Modifier.fillMaxSize(),
        shape = if (glass) StarTheme.shapes.navigationRailItem else RectangleShape,
    ) {
        Row(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(
                    horizontal = if (rail) spacing.sm else spacing.md,
                    vertical = spacing.md,
                ),
                horizontalAlignment = alignment,
                verticalArrangement = Arrangement.spacedBy(if (rail) spacing.md else spacing.sm),
            ) {
                header?.invoke(mode)
                GlassSelectionTrack(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    shape = if (rail) StarTheme.shapes.navigationRailItem else StarTheme.shapes.pill,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().selectableGroup(),
                        horizontalAlignment = alignment,
                        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                    ) {
                        entries.forEach { entry ->
                            key(entry.id) {
                                AdaptiveNavigationItem(
                                    entry = entry,
                                    selected = entry.id == selectedId,
                                    onSelect = onSelect,
                                    mode = mode,
                                    modifier = if (rail) Modifier.width(sizes.railItemWidth) else Modifier.fillMaxWidth(),
                                    minHeight = if (rail) sizes.railItemHeight else sizes.sidebarItemHeight,
                                )
                            }
                        }
                    }
                }
                footer?.invoke(mode)
            }
            if (!glass) Box(Modifier.width(sizes.border).fillMaxHeight().background(StarTheme.colors.outline))
        }
    }
}

@Composable
private fun <K : Any> AdaptiveNavigationItem(
    entry: StarNavigationEntry<K>,
    selected: Boolean,
    onSelect: (K) -> Unit,
    mode: StarNavigationMode,
    modifier: Modifier,
    minHeight: Dp,
) {
    val colors = StarTheme.colors
    val spacing = StarTheme.spacing
    val typography = StarTheme.typography
    val sidebar = mode == StarNavigationMode.Sidebar
    val rail = mode == StarNavigationMode.Rail
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val source = remember { MutableInteractionSource() }
    val foreground = when {
        !entry.enabled -> colors.onSurfaceDisabled
        glass -> animateColorAsState(colors.glassLabel(selected), tween(190), label = "navigationInk").value
        selected -> colors.primary
        else -> colors.onSurfaceVariant
    }
    val shape = if (rail) StarTheme.shapes.navigationRailItem else StarTheme.shapes.navigationItem
    val selection = if (glass) {
        val outline = if (rail) shape else StarTheme.shapes.pill
        Modifier.glassSelectionTarget(selected && entry.enabled, outline).clip(outline).glassFeedback(source, entry.enabled)
    } else Modifier.surface(shape, if (selected) colors.selectedContainer else Color.Transparent, enabled = entry.enabled, tinted = true)
    val itemModifier = modifier
        .heightIn(min = minHeight)
        .then(selection)
        .selectable(selected, source, if (glass) null else LocalIndication.current, entry.enabled, Role.Tab) {
            if (!selected) onSelect(entry.id)
        }
        .padding(horizontal = if (sidebar) spacing.md else 0.dp, vertical = spacing.xs)
    val labelStyle = when (mode) {
        StarNavigationMode.Sidebar -> typography.label
        StarNavigationMode.Rail -> typography.navigationRailLabel
        StarNavigationMode.Bottom -> typography.micro
    }
    val icon: @Composable () -> Unit = {
        Box(
            Modifier.size(if (rail) StarTheme.sizes.railIcon else StarTheme.sizes.navigationIcon).clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
            content = { entry.icon() },
        )
    }
    val label: @Composable () -> Unit = {
        Text(
            entry.label,
            color = foreground,
            fontWeight = if (selected) typography.labelStrong.fontWeight else null,
            textAlign = if (sidebar) TextAlign.Start else TextAlign.Center,
            maxLines = if (sidebar) 1 else 2,
            overflow = TextOverflow.Ellipsis,
            style = labelStyle,
        )
    }
    CompositionLocalProvider(LocalContentColor provides foreground, LocalContentAlpha provides foreground.alpha) {
        if (sidebar) {
            Row(itemModifier, horizontalArrangement = Arrangement.spacedBy(spacing.md), verticalAlignment = Alignment.CenterVertically) {
                icon()
                label()
            }
        } else {
            Column(itemModifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.xxs, Alignment.CenterVertically)) {
                icon()
                label()
            }
        }
    }
}
