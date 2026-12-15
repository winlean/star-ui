package com.zxhhyj.ui.examples

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zxhhyj.ui.basic.*
import com.zxhhyj.ui.basic.item.*
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.adaptiveContentHorizontalPadding
import kotlin.math.roundToInt

/** The same pages can be hosted by Compose state or by the browser's history. */
internal enum class GalleryPage(val title: String, val caption: String, val parent: GalleryPage? = null) {
    Overview("Overview", ""),
    Settings("Settings", "Appearance, privacy and controls", Overview),
    Details("Details", "Components and layouts", Overview),
    General("General", "Material, colour and wallpaper", Settings),
    Privacy("Privacy", "Profile and name visibility", Settings),
    Inputs("Inputs", "Search, text fields and selection", Settings),
    Progress("Progress", "Sliders and progress indicators", Settings),
    Containers("Containers", "Typography, surfaces and cards", Details),
    Shapes("Shapes", "Corner and track presets", Details),
    Items("Grouped items", "Settings rows, switches and checkboxes", Details),
    Navigation("Navigation", "Top bar, rail and detail stats", Details),
    Feedback("Feedback", "Loading, error, empty state and sliding panel", Details);

    val path: String = when {
        parent == null -> ""
        parent.path.isEmpty() -> name.lowercase()
        else -> "${parent.path}/${name.lowercase()}"
    }

    companion object {
        val tabs = listOf(Overview, Settings, Details)
    }
}

@Stable
internal class GalleryPreferences {
    var dark by mutableStateOf(false)
    var material by mutableStateOf(StarMaterial.LiquidGlass)
    var wallpaper by mutableIntStateOf(0)
    var waves by mutableStateOf(true)
    var intensity by mutableFloatStateOf(.75f)
    var name by mutableStateOf("Alex")
    var showName by mutableStateOf(true)
    var initialsOnly by mutableStateOf(false)
    val displayName get() = when {
        !showName || name.isBlank() -> "Private"
        initialsOnly -> name.trim().take(1).uppercase()
        else -> name.trim()
    }
}

@Composable
internal fun ThemeAction(preferences: GalleryPreferences) {
    val label = if (preferences.dark) "Light" else "Dark"
    val toggle = { preferences.dark = !preferences.dark }
    if (StarTheme.material == StarMaterial.LiquidGlass) {
        Button(onClick = toggle, colors = ButtonDefaults.clearButtonColors(.42f)) { Text(label) }
    } else TextButton(onClick = toggle) { Text(label) }
}

@Composable
private fun PageIcon(page: GalleryPage) {
    val color = when (page) {
        GalleryPage.General, GalleryPage.Shapes, GalleryPage.Settings -> Color(0xff3369e6)
        GalleryPage.Privacy, GalleryPage.Navigation -> Color(0xff078277)
        GalleryPage.Inputs, GalleryPage.Containers -> Color(0xff854ad4)
        else -> Color(0xffd94657)
    }
    Surface(Modifier.size(36.dp), shape = RoundedCornerShape(11.dp), color = color, contentColor = Color.White) {
        Box(contentAlignment = Alignment.Center) {
            when (page) {
                GalleryPage.Privacy -> Canvas(Modifier.size(20.dp)) {
                    val u = size.width / 20
                    val stroke = Stroke(1.7f * u, cap = StrokeCap.Round)
                    drawArc(Color.White, 180f, 180f, false, Offset(6f, 2f) * u, Size(8f, 12f) * u, style = stroke)
                    drawRoundRect(Color.White, Offset(3f, 8f) * u, Size(14f, 10f) * u, CornerRadius(2f * u), style = stroke)
                    drawLine(Color.White, Offset(10f, 12f) * u, Offset(10f, 14f) * u, stroke.width, stroke.cap)
                }
                GalleryPage.Progress, GalleryPage.Feedback -> Canvas(Modifier.size(19.dp)) {
                    drawCircle(Color.White.copy(.38f), style = Stroke(2.dp.toPx()))
                    drawArc(Color.White, -90f, 232f, false, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                }
                GalleryPage.Inputs, GalleryPage.Containers -> Text("Aa", style = StarTheme.typography.labelStrong)
                GalleryPage.General, GalleryPage.Settings -> GalleryIcon(1)
                GalleryPage.Navigation, GalleryPage.Items -> GalleryIcon(2)
                else -> GalleryIcon(0)
            }
        }
    }
}

@Composable
internal fun GalleryLinks(targets: List<GalleryPage>, navigate: (GalleryPage) -> Unit) {
    targets.forEachIndexed { index, target ->
        if (index != 0) ItemDivider()
        ItemArrowRight(icon = { PageIcon(target) }, text = { Text(target.title) }, subText = { Text(target.caption) }) {
            navigate(target)
        }
    }
}

@Composable
internal fun SettingsPage(preferences: GalleryPreferences, navigate: (GalleryPage) -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    val matches = GalleryPage.entries.filter {
        it.parent == GalleryPage.Settings && "${it.title} ${it.caption}".contains(search.trim(), ignoreCase = true)
    }
    Column {
        AppSearchTextField(search, { search = it }, Modifier.padding(horizontal = adaptiveContentHorizontalPadding),
            placeholder = "Search settings", leadingIcon = { SearchIcon() })
        if (matches.isEmpty()) {
            EmptyContent("No results", Modifier.fillMaxWidth().padding(top = StarTheme.spacing.xxl), message = "Try another setting")
        }
        val options = matches.filter { it == GalleryPage.General || it == GalleryPage.Privacy }
        if (options.isNotEmpty()) SettingsRowSection("Preferences") { GalleryLinks(options, navigate) }
        if (search.isBlank()) {
            SettingsRowSection("Appearance") {
                AppearanceRows(preferences)
            }
        }
        val controls = matches - options.toSet()
        if (controls.isNotEmpty()) SettingsRowSection("Controls") { GalleryLinks(controls, navigate) }
        if (search.isBlank()) SettingsRowSection("Profile") {
            ItemArrowRight(text = { Text(preferences.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                subText = { Text("Edit name and visibility") }) { navigate(GalleryPage.Privacy) }
        }
    }
}

@Composable
private fun AppearanceRows(preferences: GalleryPreferences) {
    ItemSwitcher(text = { Text("Liquid Glass") }, subText = { Text("Apply to all pages") },
        checked = preferences.material == StarMaterial.LiquidGlass,
        onCheckedChange = { preferences.material = if (it) StarMaterial.LiquidGlass else StarMaterial.Classic })
    ItemDivider()
    ItemSwitcher(text = { Text("Dark mode") }, subText = {}, checked = preferences.dark,
        onCheckedChange = { preferences.dark = it })
}

@Composable
internal fun GeneralPage(preferences: GalleryPreferences) {
    val glass = preferences.material == StarMaterial.LiquidGlass
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = adaptiveContentHorizontalPadding).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(StarTheme.spacing.md)) {
            wallpaperNames.forEachIndexed { index, name ->
                val active = index == preferences.wallpaper
                val shape = RoundedCornerShape(18.dp)
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val press = if (glass) animateFloatAsState(if (pressed) 1f else 0f, spring(.57f, 580f), label = "previewPress").value else 0f
                val highlight = if (glass) animateFloatAsState(if (active) 1f else 0f, spring(.74f, 390f), label = "previewBorder").value
                    else if (active) 1f else 0f
                val stroke = Modifier.border(2.dp, StarTheme.colors.primary.copy(alpha = highlight.coerceIn(0f, 1f)), shape)
                StarGlassBackdrop(
                    modifier = Modifier.weight(1f).height(128.dp)
                        .graphicsLayer { scaleX = 1f - .045f * press; scaleY = scaleX }
                        .clip(shape).then(stroke)
                        .selectable(active, role = Role.RadioButton, interactionSource = interaction) { preferences.wallpaper = index },
                    background = { GalleryWallpaper(index, waves = true, preview = true) },
                ) {
                    Surface(Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp), shape = StarTheme.shapes.pill) {
                        Text(name, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = StarTheme.typography.caption)
                    }
                }
            }
        }
        SettingsRowSection("Appearance") { AppearanceRows(preferences) }
        SettingsRowSection("Wallpaper") {
            ItemSwitcher(text = { Text("Background waves") }, subText = { Text(if (glass) wallpaperNames[preferences.wallpaper] else "Available in Liquid Glass") },
                enabled = glass, checked = preferences.waves, onCheckedChange = { preferences.waves = it })
            ItemDivider()
            ItemSlider(text = { Text("Colour intensity") }, subText = { Text("${(preferences.intensity * 100).roundToInt()}%") },
                value = preferences.intensity, onValueChange = { preferences.intensity = it }, enabled = glass)
        }
    }
}

@Composable
internal fun PrivacyPage(preferences: GalleryPreferences) {
    Column {
        RoundColumn {
            Column(Modifier.fillMaxWidth().padding(StarTheme.spacing.xxl), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(StarTheme.spacing.sm)) {
                PageIcon(GalleryPage.Privacy)
                Text(preferences.displayName, style = StarTheme.typography.sectionTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Profile preview", style = StarTheme.typography.caption)
            }
        }
        SettingsRowSection("Profile visibility") {
            ItemSwitcher(text = { Text("Show display name") }, subText = { Text("Visible on the settings page") },
                checked = preferences.showName, onCheckedChange = { preferences.showName = it })
            ItemDivider()
            ItemSwitcher(text = { Text("Use initial only") }, subText = {}, checked = preferences.initialsOnly,
                enabled = preferences.showName, onCheckedChange = { preferences.initialsOnly = it })
        }
        SettingsSection("Profile") {
            SettingsField("Display name", if (preferences.showName) preferences.name else "", { preferences.name = it },
                placeholder = "Private", enabled = preferences.showName)
        }
    }
}

@Composable
internal fun DetailsPage(navigate: (GalleryPage) -> Unit) {
    val pages = GalleryPage.entries.filter { it.parent == GalleryPage.Details }
    Column {
        Box(Modifier.padding(horizontal = adaptiveContentHorizontalPadding)) {
            DetailStats("${pages.size}" to "Sections", "${StarMaterial.entries.size}" to "Materials", "${wallpaperNames.size}" to "Wallpapers")
        }
        SettingsRowSection("Design") { GalleryLinks(pages.take(2), navigate) }
        SettingsRowSection("Components") { GalleryLinks(pages.drop(2), navigate) }
    }
}
