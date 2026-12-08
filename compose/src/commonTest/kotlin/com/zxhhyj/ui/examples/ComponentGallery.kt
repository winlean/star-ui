package com.zxhhyj.ui.examples

import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.kyant.shapes.UnevenRoundedRectangle
import androidx.compose.ui.graphics.Shape
import com.zxhhyj.ui.basic.*
import com.zxhhyj.ui.basic.item.*
import com.zxhhyj.ui.resources.Res
import com.zxhhyj.ui.resources.ic_material_check
import com.zxhhyj.ui.resources.ic_material_keyboard_arrow_right
import com.zxhhyj.starui.tokens.StarNavigationMode
import com.zxhhyj.starui.tokens.StarTypography as TokenTypography
import com.zxhhyj.ui.theme.currentAdaptiveLayout
import com.zxhhyj.ui.theme.StarPalette
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.starDarkColorScheme
import com.zxhhyj.ui.theme.starLightColorScheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource

/** Mount this gallery in an Android, desktop, or wasm Compose host. */
@Composable
fun ComponentGallery() {
    var dark by remember { mutableStateOf(false) }
    var alert by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val scrollBehavior = remember(listState) { StarTopBarScrollBehavior.followingList(listState) }
    val colors = if (dark) starDarkColorScheme() else starLightColorScheme()
    StarTheme(colorScheme = colors) {
        Box(Modifier.fillMaxSize().background(colors.background)) {
            val destinations = listOf("Overview", "Settings", "Details")
            StarAdaptiveScaffold(
                entries = destinations.mapIndexed { index, label -> StarNavigationEntry(index, label, icon = { CheckIcon() }) },
                selectedId = selected,
                onSelect = { selected = it },
                modifier = Modifier.fillMaxSize(),
                scrollBehavior = scrollBehavior,
                navigationHeader = { mode ->
                    if (mode == StarNavigationMode.Sidebar) Text("Star UI", style = StarTheme.typography.brand)
                    else CheckIcon()
                },
                topBar = {
                    AppTopBar(title = { Text(destinations[selected]) }, trailingActions = {
                        TextButton(onClick = { dark = !dark }) { Text(if (dark) "Light" else "Dark") }
                    })
                },
            ) { insets ->
                val spacing = StarTheme.spacing
                val policy = currentAdaptiveLayout
                Box(Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = listState,
                        contentPadding = insets + PaddingValues(bottom = spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        item { Text("${policy.widthClass} · ${policy.navigation}", style = StarTheme.typography.caption) }
                        item {
                            Text(
                                "This software uses ${TokenTypography.fontFamily}. Copyright 2021 Huawei Device Co., Ltd.",
                                color = StarTheme.colors.onSurfaceVariant,
                                style = StarTheme.typography.caption,
                            )
                        }
                        item { Text("Buttons", style = StarTheme.typography.sectionTitle) }
                        item { ButtonExamples(onAlert = { alert = true }, onDialog = { dialog = true }, onSheet = { sheet = "Options" }) }
                        item { Text("Typography & containers", style = StarTheme.typography.sectionTitle) }
                        item { ContainerExamples() }
                        item { Text("Shape presets", style = StarTheme.typography.sectionTitle) }
                        item { ShapeExamples() }
                        item { Text("Inputs & selection", style = StarTheme.typography.sectionTitle) }
                        item { FormExamples() }
                        item { SettingsExamples() }
                        item { Text("Progress", style = StarTheme.typography.sectionTitle) }
                        item { ProgressExamples() }
                        item { Text("Grouped items", style = StarTheme.typography.sectionTitle) }
                        item { ItemExamples() }
                        groupedRoundColumn(listOf("General", "Privacy")) { _, label ->
                            ItemArrowRight(text = { Text(label) }, subText = { Text("Open this setting") }, onClick = {})
                        }
                        roundColumn {
                            items(2) { index ->
                                Item(text = { Text("Legacy group ${index + 1}") }, subText = { Text("Grouped shape") }, onClick = {})
                            }
                        }
                        item { Text("Navigation", style = StarTheme.typography.sectionTitle) }
                        item { NavigationExamples() }
                        item { Text("Loading, error & empty", style = StarTheme.typography.sectionTitle) }
                        item { StatusExamples() }
                        item { Text("Sliding panel", style = StarTheme.typography.sectionTitle) }
                        item { PanelExample() }
                    }
                    AppVerticalScrollBar(
                        listState = listState,
                        modifier = Modifier.align(Alignment.CenterEnd).padding(top = insets.calculateTopPadding()),
                        alwaysVisible = true,
                    )
                }
            }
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
                    repeat(12) { Text("Option ${it + 1}") }
                }
            }
            ComposeToast.ComposeToast()
        }
        if (alert) {
            AppAlertDialog(
                onDismissRequest = { alert = false },
                title = { Text("Confirm", style = StarTheme.typography.sectionTitle) },
                text = { Text("This is a standard alert dialog.") },
                dismissButton = { TextButton(onClick = { alert = false }) { Text("Cancel") } },
                confirmButton = { Button(onClick = { alert = false }) { Text("OK") } },
            )
        }
        if (dialog) {
            YesNoDialog(
                onDismissRequest = { dialog = false },
                title = "Settings",
                positive = { TextButton(onClick = { dialog = false }) { Text("Save") } },
                negative = { TextButton(onClick = { dialog = false }) { Text("Cancel") } },
                neutral = { TextButton(onClick = { ComposeToast.postToast("Reset") }) { Text("Reset") } },
            ) { Text("Dialog with three action slots") }
        }
    }
}

@Composable
private fun CheckIcon() {
    Icon(vectorResource(Res.drawable.ic_material_check), contentDescription = null, Modifier.size(StarTheme.sizes.icon))
}

@Composable
private fun ButtonExamples(onAlert: () -> Unit, onDialog: () -> Unit, onSheet: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm)) {
        Row(horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onAlert) { Text("Alert") }
            TextButton(onClick = onDialog) { Text("Dialog") }
            TextButton(onClick = onSheet) { Text("Sheet") }
            Button(onClick = {}, enabled = false) { Text("Disabled") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            AppButton(onClick = { ComposeToast.postToast("Saved") }, icon = { CheckIcon() }, text = { Text("Toast") })
            IconButton(onClick = { ComposeToast.postToast("Icon button") }) { CheckIcon() }
            AppIconButton(onClick = {}, enabled = false, modifier = Modifier.size(StarTheme.sizes.iconButton)) { CheckIcon() }
        }
    }
}

@Composable
private fun ContainerExamples() {
    val padding = Modifier.padding(StarTheme.spacing.md)
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm)) {
        Surface(shape = StarTheme.shapes.button, color = StarTheme.colors.primaryContainer) {
            Text(AnnotatedString("Surface with continuous-curvature corners"), padding)
        }
        Card { Text("Card", padding) }
        AppCard(backgroundColor = StarTheme.colors.surface, elevation = StarTheme.elevation.floating) {
            Text("Floating AppCard", padding.silentClickable { ComposeToast.postToast("Card clicked") })
        }
        StarTheme(colorScheme = starLightColorScheme(StarPalette.lightSurface)) {
            Button(onClick = {}) { Text("Custom light accent with contrasting text") }
        }
        Divider()
        AppDivider(Modifier)
        Text("Body", style = StarTheme.typography.body)
        Text("Caption", style = StarTheme.typography.caption)
        Text("Page title", style = StarTheme.typography.pageTitle)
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
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
        specimens.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm)) {
                row.forEach { (label, shape) ->
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.xs),
                    ) {
                        Box(Modifier.fillMaxWidth().height(48.dp).background(StarTheme.colors.primary, shape))
                        Text(label, style = StarTheme.typography.caption)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.md), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(StarTheme.sizes.progressStroke).background(StarTheme.colors.primary, shapes.pill))
            Text("Pill track", style = StarTheme.typography.caption)
        }
    }
}

@Composable
private fun FormExamples() {
    var value by remember { mutableStateOf("") }
    var textFieldValue by remember { mutableStateOf(TextFieldValue("Editable selection")) }
    var checked by remember { mutableStateOf(true) }
    var compactChecked by remember { mutableStateOf(false) }
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
        AppSearchTextField(value, { value = it }, Modifier.fillMaxWidth(), placeholder = "Search")
        AppTextField(value, { value = it }, Modifier.fillMaxWidth(), placeholder = { Text("Text input") }, singleLine = true)
        AppTextField(textFieldValue, { textFieldValue = it }, Modifier.fillMaxWidth(), readOnly = true)
        AppOutlinedTextField(value, { value = it }, Modifier.fillMaxWidth(), label = { Text("Name") }, singleLine = true)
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
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("example-secret") }
    var choice by remember { mutableStateOf("automatic") }
    var enabled by remember { mutableStateOf(true) }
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
    var slider by remember { mutableFloatStateOf(0.4f) }
    var committed by remember { mutableFloatStateOf(0.4f) }
    val colors = StarTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg)) {
        AppSlider(slider, { slider = it }, modifier = Modifier.fillMaxWidth())
        AppContinuousSlider(
            value = slider,
            onValueChange = { slider = it },
            onValueChangeFinished = { committed = slider },
            onValueChangeCancelled = { slider = committed },
            colors = AppSliderColors(colors.primary, colors.primary, colors.outline,
                colors.onSurfaceDisabled, colors.onSurfaceDisabled, colors.outline),
        )
        LinearProgressIndicator(progress = slider)
        LinearProgressIndicator()
        Row(horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.lg)) {
            CircularProgressIndicator(progress = slider)
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun ItemExamples() {
    var checked by remember { mutableStateOf(true) }
    var switched by remember { mutableStateOf(false) }
    var value by remember { mutableFloatStateOf(0.5f) }
    RoundColumn {
        ItemTint { Text("Preferences") }
        ItemSubTitle { Text("General") }
        Item(icon = { CheckIcon() }, text = { Text("Item") }, subText = { Text("With icon and action") },
            actions = { Text("Edit") }, onClick = { ComposeToast.postToast("Item clicked") })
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
    var selected by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
        CompositionLocalProvider(LocalStarTopBarScrollBehavior provides remember { StarTopBarScrollBehavior() }) {
            AppCenterTopBar(title = { Text("Centered title") }, leadingActions = {
                IconButton(onClick = {}) { CheckIcon() }
            })
        }
        Row(Modifier.height(180.dp)) {
            VerticalNavigationBar {
                listOf("One", "Two").forEachIndexed { index, label ->
                    NavigationItem(selected == index, { selected = index }, icon = { CheckIcon() }, label = { Text(label) })
                }
                NavigationItem(false, {}, icon = { CheckIcon() }, label = { Text("Disabled") }, enabled = false)
            }
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) { Text("Current: ${selected + 1}") }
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
            Surface(Modifier.fillMaxSize(), shape = StarTheme.shapes.card) {
                Column(Modifier.padding(StarTheme.spacing.md), verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
                    TextButton(onClick = {
                        controller.swipeTo(if (controller.panelState == PanelState.COLLAPSED) PanelState.EXPANDED else PanelState.COLLAPSED)
                    }) { Text(if (controller.panelState == PanelState.COLLAPSED) "Expand panel" else "Collapse panel") }
                    Text("Drag vertically or use the button to change the panel state.")
                }
            }
        },
    )
}
