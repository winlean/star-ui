package com.zxhhyj.ui.examples

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.shapes.UnevenRoundedRectangle
import androidx.compose.ui.graphics.Shape
import com.zxhhyj.ui.basic.*
import com.zxhhyj.ui.basic.item.*
import com.zxhhyj.ui.resources.Res
import com.zxhhyj.ui.resources.ic_material_check
import com.zxhhyj.ui.resources.ic_material_keyboard_arrow_right
import com.zxhhyj.starui.tokens.StarNavigationMode
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarPalette
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.adaptiveContentHorizontalPadding
import com.zxhhyj.ui.theme.starDarkColorScheme
import com.zxhhyj.ui.theme.starLightColorScheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.math.abs
import kotlin.math.roundToInt

/** Mount this gallery in an Android, desktop, or wasm Compose host. */
@Composable
fun ComponentGallery() {
    val history = remember { mutableStateListOf(GalleryPage.Overview) }
    ComponentGallery(history.last(), navigate = { history.add(it) }, goBack = {
        if (history.size > 1) history.removeAt(history.lastIndex)
    })
}

@Composable
internal fun ComponentGallery(current: GalleryPage, navigate: (GalleryPage) -> Unit, goBack: () -> Unit) {
    val preferences = remember { GalleryPreferences() }
    val pages = rememberSaveableStateHolder()
    var dialog by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<String?>(null) }
    val colors = if (preferences.dark) starDarkColorScheme() else starLightColorScheme()
    StarTheme(colorScheme = colors, material = preferences.material) {
        val overviewList = rememberLazyListState()
        val arrival = remember { Animatable(0f) }
        var previous by remember { mutableStateOf(current) }
        LaunchedEffect(current) {
            val from = previous
            previous = current
            if (current != from && preferences.material == StarMaterial.LiquidGlass) {
                arrival.snapTo(if (current == from.parent || current.ordinal < from.ordinal) -1f else 1f)
                arrival.animateTo(0f, tween(260))
            } else arrival.snapTo(0f)
        }
        // Only animate the incoming body. There is never a second interactive page behind the glass.
        val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
        val entrance = Modifier.graphicsLayer {
            translationX = arrival.value * 24.dp.toPx() * direction
            alpha = 1f - .65f * abs(arrival.value)
        }
        val page: @Composable () -> Unit = {
            val overview = current == GalleryPage.Overview
            val scrollBehavior = remember(overview) {
                if (overview) StarTopBarScrollBehavior.followingList(overviewList) else StarTopBarScrollBehavior()
            }
            val showToggle by remember { derivedStateOf { overviewList.firstVisibleItemIndex > 0 } }
            StarAdaptiveScaffold(
                entries = GalleryPage.tabs.mapIndexed { index, tab ->
                    StarNavigationEntry(tab, tab.title, icon = { GalleryIcon(index) })
                },
                selectedId = if (current in GalleryPage.tabs) current else current.parent,
                onSelect = navigate,
                navigationVisible = { current in GalleryPage.tabs || it.navigation != StarNavigationMode.Bottom },
                gutter = overview,
                modifier = Modifier.fillMaxSize(),
                // Keep the moving layer on the scaffold, outside the disposed lazy-list slots.
                contentModifier = entrance,
                scrollBehavior = scrollBehavior,
                navigationHeader = { mode ->
                    if (mode == StarNavigationMode.Sidebar) Text("Star UI", style = StarTheme.typography.brand)
                    else Text("★", style = StarTheme.typography.brand)
                },
                topBar = {
                    if (overview) {
                        AppTopBar(title = { Text(current.title, maxLines = 1) }, leadingActions = {
                            if (showToggle) {
                                val glass = preferences.material == StarMaterial.LiquidGlass
                                TextButton(onClick = { preferences.material = if (glass) StarMaterial.Classic else StarMaterial.LiquidGlass }) {
                                    Text(if (glass) "Classic" else "Liquid Glass")
                                }
                            }
                        }, trailingActions = { ThemeAction(preferences) })
                    } else {
                        CompositionLocalProvider(LocalAppBackHandler provides goBack) {
                            AppCenterTopBar(
                                title = { Text(current.title, entrance, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                trailingActions = { ThemeAction(preferences) },
                            )
                        }
                    }
                },
            ) { insets ->
                val spacing = StarTheme.spacing
                pages.SaveableStateProvider(current.path) {
                    val listState = if (overview) overviewList else rememberLazyListState()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = listState,
                        contentPadding = insets + PaddingValues(top = if (overview) 0.dp else spacing.lg, bottom = spacing.xxl),
                        verticalArrangement = Arrangement.spacedBy(if (overview) spacing.md else 0.dp),
                    ) {
                        when (current) {
                            GalleryPage.Overview -> {
                                item { MaterialExample { preferences.material = it } }
                                item {
                                    GalleryControls(
                                        preferences.wallpaper, { preferences.wallpaper = it }, preferences.waves, { preferences.waves = it },
                                        onDialog = { dialog = true }, onSheet = { sheet = "Options" },
                                    )
                                }
                                item { Text("Actions", style = StarTheme.typography.sectionTitle) }
                                item { ButtonExamples() }
                                item {
                                    Card(Modifier.fillMaxWidth(), shape = StarTheme.shapes.navigationRailItem) {
                                        Column { GalleryLinks(GalleryPage.tabs.drop(1), navigate) }
                                    }
                                }
                            }
                            GalleryPage.Settings -> item { SettingsPage(preferences, navigate) }
                            GalleryPage.General -> item { GeneralPage(preferences) }
                            GalleryPage.Privacy -> item { PrivacyPage(preferences) }
                            GalleryPage.Inputs -> {
                                item { PageGroup { FormExamples() } }
                                item { SettingsExamples() }
                            }
                            GalleryPage.Progress -> item { SettingsSection("Sliders and indicators") { ProgressExamples() } }
                            GalleryPage.Details -> item { DetailsPage(navigate) }
                            GalleryPage.Containers -> item { PageGroup { ContainerExamples() } }
                            GalleryPage.Shapes -> item { PageGroup { ShapeExamples() } }
                            GalleryPage.Items -> {
                                item { ItemExamples() }
                                item { DetailSectionTitle("Grouped settings") }
                                groupedRoundColumn(listOf(GalleryPage.General, GalleryPage.Privacy)) { _, target ->
                                    ItemArrowRight(text = { Text(target.title) }, subText = { Text(target.caption) }) { navigate(target) }
                                }
                                item { DetailSectionTitle("More examples") }
                                roundColumn {
                                    items(2) { index ->
                                        val target = if (index == 0) GalleryPage.Inputs else GalleryPage.Progress
                                        ItemArrowRight(text = { Text(target.title) }, subText = { Text(target.caption) }) { navigate(target) }
                                    }
                                }
                            }
                            GalleryPage.Navigation -> item { PageGroup { NavigationExamples() } }
                            GalleryPage.Feedback -> {
                                item { PageGroup { StatusExamples() } }
                                item { DetailSectionTitle("Sliding panel") }
                                item { PageGroup { PanelExample() } }
                            }
                        }
                    }
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
                        AppVerticalScrollBar(listState, Modifier.padding(top = insets.calculateTopPadding()))
                    }
                }
            }
        }
        // Controls read the wallpaper; all overlays read the completed page, never themselves.
        StarGlassBackdrop(modifier = Modifier.fillMaxSize(), background = {
            GalleryWallpaper(preferences.wallpaper, preferences.waves, preferences.intensity) {
                page()
            }
        }) {
            SheetHost(
                item = sheet,
                itemKey = { it },
                onDismissRequest = { sheet = null },
                closeLabel = "Close options",
                properties = BottomSheetProperties(skipHalfExpanded = false),
            ) { title ->
                Column(
                    Modifier.fillMaxWidth().fillMaxHeight(0.75f).verticalScroll(rememberScrollState())
                        .padding(StarTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md),
                ) {
                    Text(title, style = StarTheme.typography.sectionTitle)
                    Text("Drag up to expand, down to dismiss, or tap outside.")
                    Button(onClick = { sheet = null }) { Text("Close") }
                    SettingsExamples()
                    ProgressExamples()
                }
            }
            ComposeToast.ComposeToast()
            if (dialog) {
                YesNoDialog(
                    onDismissRequest = { dialog = false },
                    title = "Settings",
                    positive = { TextButton(onClick = { dialog = false }) { Text("Save") } },
                    negative = { TextButton(onClick = { dialog = false }) { Text("Cancel") } },
                    neutral = { TextButton(onClick = { ComposeToast.postToast("Reset") }) { Text("Reset") } },
                ) { Text("Save changes to your settings?") }
            }
        }
    }
}

@Composable
private fun PageGroup(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = adaptiveContentHorizontalPadding)) { content() }
}

@Composable
private fun CheckIcon() {
    Icon(vectorResource(Res.drawable.ic_material_check), contentDescription = null, Modifier.size(StarTheme.sizes.icon))
}

@Composable
private fun ButtonExamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        AppButton(onClick = { ComposeToast.postToast("Saved") }, icon = { CheckIcon() }, text = { Text("Toast") })
        IconButton(onClick = { ComposeToast.postToast("Icon button") }) { CheckIcon() }
        Button(onClick = {}, enabled = false) { Text("Disabled") }
        AppIconButton(onClick = {}, enabled = false, modifier = Modifier.size(StarTheme.sizes.iconButton)) { CheckIcon() }
    }
}

@Composable
private fun ContainerExamples() {
    val spacing = StarTheme.spacing
    val padding = Modifier.fillMaxWidth().padding(spacing.lg)
    val shape = RoundedCornerShape(18.dp)
    Column(verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
        Surface(shape = StarTheme.shapes.button, color = StarTheme.colors.primaryContainer) {
            Text(AnnotatedString("Surface with continuous-curvature corners"), padding)
        }
        Card(shape = shape) {
            Column(padding, verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                Text("Typography", style = StarTheme.typography.pageTitle)
                Divider()
                Text("Section heading", style = StarTheme.typography.sectionTitle)
                Text("Body text", style = StarTheme.typography.body)
                Text("Caption", style = StarTheme.typography.caption)
            }
        }
        AppCard(shape = shape, backgroundColor = StarTheme.colors.surface, elevation = StarTheme.elevation.floating) {
            Column(padding, verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                Text("Floating AppCard", style = StarTheme.typography.detailTitle)
                AppDivider(Modifier)
                StarTheme(colorScheme = starLightColorScheme(StarPalette.lightSurface)) {
                    Button(onClick = { ComposeToast.postToast("Card clicked") }) { Text("Custom light accent") }
                }
            }
        }
    }
}

@Composable
private fun ShapeExamples() {
    val shapes = StarTheme.shapes
    val specimens: List<Pair<String, Shape>> = listOf(
        "Card" to shapes.card,
        "Button" to shapes.button,
        "Input" to shapes.input,
        "Segment track" to shapes.segmentTrack,
        "Segment" to shapes.segment,
        "Icon badge" to shapes.iconBadge,
        "Navigation" to shapes.navigationItem,
        "Rail" to shapes.navigationRailItem,
        "Brand" to shapes.brand,
        "Pill" to shapes.pill,
        "Sheet top" to UnevenRoundedRectangle(
            topStart = shapes.input.cornerRadius,
            topEnd = shapes.input.cornerRadius,
            style = shapes.input.style,
        ),
    )
    val glass = StarTheme.material == StarMaterial.LiquidGlass
    val face = if (glass) StarTheme.colors.surface else StarTheme.colors.primary
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
        specimens.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm)) {
                row.forEach { (label, shape) ->
                    Surface(Modifier.weight(1f).height(76.dp), shape, color = face) {
                        Box(contentAlignment = Alignment.Center) { Text(label, style = StarTheme.typography.caption) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.md), verticalAlignment = Alignment.CenterVertically) {
            LinearProgressIndicator(1f, Modifier.weight(1f))
            Text("Pill track", style = StarTheme.typography.caption)
        }
    }
}

@Composable
private fun FormExamples() {
    var search by rememberSaveable { mutableStateOf("") }
    var value by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var textFieldValue by remember { mutableStateOf(TextFieldValue("Editable selection")) }
    var checked by rememberSaveable { mutableStateOf(true) }
    var compactChecked by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
        AppSearchTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = "Search", leadingIcon = { SearchIcon() })
        AppTextField(value, { value = it }, Modifier.fillMaxWidth(), placeholder = { Text("Text input") }, singleLine = true)
        AppTextField(textFieldValue, { textFieldValue = it }, Modifier.fillMaxWidth(), readOnly = true)
        AppOutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Name") }, singleLine = true)
        AppOutlinedTextField("Invalid", {}, Modifier.fillMaxWidth(), isError = true,
            label = { Text("Code") }, errorMessage = "Invalid code", singleLine = true)
        AppTextField("Invalid", {}, Modifier.fillMaxWidth(), enabled = false, isError = true)
        Row(horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            AppSwitch(checked = checked, onCheckedChange = { checked = it })
            AppSwitch(checked = compactChecked, onCheckedChange = { compactChecked = it }, style = AppSwitchStyle.Compact)
            AppSwitch(checked = false, onCheckedChange = {}, enabled = false)
        }
        AppTabRow {
            AppTab(tab == 0, { tab = 0 }) { Text("All") }
            AppTab(tab == 1, { tab = 1 }) { Text("Active") }
            AppTab(false, {}, enabled = false) { Text("Disabled") }
        }
    }
}

@Composable
private fun SettingsExamples() {
    var name by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("example-secret") }
    var choice by rememberSaveable { mutableStateOf("automatic") }
    var enabled by rememberSaveable { mutableStateOf(true) }
    SettingsSection("Account settings") {
        SettingsField("Name", name, { name = it }, placeholder = "Display name")
        SettingsField("Password", password, { password = it }, isSecret = true,
            showPasswordLabel = "Show password", hidePasswordLabel = "Hide password")
        SettingsField("Invalid field", "", {}, isError = true, description = "A value is required")
        SettingsChoiceRow(listOf("automatic" to "Automatic", "manual" to "Manual"), choice, { choice = it })
    }
    SettingsRowSection("Preferences") {
        ItemSwitcher(text = { Text("Notifications") }, subText = { Text("Enable system alerts") },
            checked = enabled, onCheckedChange = { enabled = it })
    }
}

@Composable
private fun ProgressExamples() {
    var slider by rememberSaveable { mutableFloatStateOf(0.4f) }
    var committed by rememberSaveable { mutableFloatStateOf(0.4f) }
    val colors = StarTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg)) {
        Text("Position · ${(slider * 100).roundToInt()}%", style = StarTheme.typography.bodyMedium)
        AppSlider(slider, { slider = it }, modifier = Modifier.fillMaxWidth())
        Text("Continuous slider", style = StarTheme.typography.bodyMedium)
        AppContinuousSlider(
            value = slider,
            onValueChange = { slider = it },
            onValueChangeFinished = { committed = slider },
            onValueChangeCancelled = { slider = committed },
            colors = AppSliderColors(colors.primary, colors.primary, colors.outline,
                colors.onSurfaceDisabled, colors.onSurfaceDisabled, colors.outline),
        )
        Divider()
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg)) {
            CircularProgressIndicator(progress = slider)
            LinearProgressIndicator(progress = slider, modifier = Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg)) {
            CircularProgressIndicator()
            LinearProgressIndicator(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ItemExamples() {
    var checked by rememberSaveable { mutableStateOf(true) }
    var switched by rememberSaveable { mutableStateOf(false) }
    var value by rememberSaveable { mutableFloatStateOf(0.5f) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var label by rememberSaveable { mutableStateOf("Item") }
    RoundColumn {
        ItemTint { Text("Preferences") }
        ItemSubTitle { Text("General") }
        Item(icon = { CheckIcon() }, text = { Text(label.ifBlank { "Item" }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            subText = { Text("With icon and action") },
            actions = {
                Button(colors = ButtonDefaults.clearButtonColors(.36f), onClick = { editing = !editing }) {
                    Text(if (editing) "Done" else "Edit")
                }
            }, onClick = { ComposeToast.postToast("Item clicked") })
        AnimatedVisibility(editing) {
            AppTextField(label, { label = it }, Modifier.fillMaxWidth().padding(horizontal = StarTheme.spacing.lg, vertical = StarTheme.spacing.sm),
                placeholder = { Text("Item name") }, enabled = editing, singleLine = true)
        }
        ItemDivider()
        ItemCheckbox(text = { Text("Checkbox") }, subText = { Text("Selectable") }, checked = checked,
            onCheckedChange = { checked = it })
        ItemDivider()
        ItemSwitcher(text = { Text("Switch") }, subText = { Text("Tap to toggle") }, checked = switched,
            onCheckedChange = { switched = it })
        ItemSpacer()
        ItemSlider(text = { Text("Level") }, subText = { Text("${(value * 100).toInt()}%") }, value = value,
            onValueChange = { value = it })
    }
}

@Composable
private fun NavigationExamples() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
        CompositionLocalProvider(LocalStarTopBarScrollBehavior provides remember { StarTopBarScrollBehavior() }) {
            AppCenterTopBar(title = { Text("Centered title") }, leadingActions = {
                IconButton(onClick = { ComposeToast.postToast("Selected: ${selected + 1}") }) { CheckIcon() }
            })
        }
        Row(Modifier.height(180.dp)) {
            VerticalNavigationBar {
                listOf("One", "Two").forEachIndexed { index, label ->
                    NavigationItem(selected == index, { selected = index }, icon = { CheckIcon() }, label = { Text(label) })
                }
                NavigationItem(false, {}, icon = { CheckIcon() }, label = { Text("Disabled") }, enabled = false)
            }
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                if (StarTheme.material == StarMaterial.LiquidGlass) {
                    Card(shape = StarTheme.shapes.pill) {
                        Crossfade(selected, animationSpec = tween(190), label = "currentDestination") { index ->
                            Text("Current: ${index + 1}", Modifier.padding(horizontal = StarTheme.spacing.lg, vertical = StarTheme.spacing.sm))
                        }
                    }
                } else Text("Current: ${selected + 1}")
            }
        }
        DetailSectionTitle("Detail section")
        DetailStats("12" to "Items", "3" to "Groups", "100%" to "Complete")
    }
}

@Composable
private fun StatusExamples() {
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm)) {
        LoadingContent(Modifier.fillMaxWidth().height(100.dp))
        ErrorContent("Unable to load", Modifier.fillMaxWidth(), message = "Try again later.",
            icon = { Icon(painterResource(Res.drawable.ic_material_keyboard_arrow_right), null) },
            action = { AppButton(onClick = { ComposeToast.postToast("Retrying") }, text = { Text("Retry") }) })
        EmptyContent("No results", Modifier.fillMaxWidth(), message = "Change your search", icon = { CheckIcon() })
    }
}

@Composable
private fun PanelExample() {
    val requested = remember { mutableStateOf(PanelState.COLLAPSED) }
    val controller = remember { PanelController(requested) }
    SlidingPanel(
        modifier = Modifier.fillMaxWidth().height(220.dp).clipToBounds(),
        panelHeight = StarTheme.sizes.toolbarCompact,
        panelController = controller,
        content = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Background content") } },
        panel = {
            Card(Modifier.fillMaxSize(), shape = StarTheme.shapes.input) {
                Column(Modifier.padding(StarTheme.spacing.sm), verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
                    Button(colors = ButtonDefaults.clearButtonColors(.38f), onClick = {
                        controller.swipeTo(if (controller.panelState == PanelState.COLLAPSED) PanelState.EXPANDED else PanelState.COLLAPSED)
                    }) { Text(if (controller.panelState == PanelState.COLLAPSED) "Expand panel" else "Collapse panel") }
                    Text("Drag vertically or use the button to change the panel state.")
                }
            }
        },
    )
}
