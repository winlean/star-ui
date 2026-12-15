[中文](README.md)

# Star UI · Compose Multiplatform

`:compose` is the shared Compose library for Android, JVM and wasmJs. It preserves the existing Star Music imports (`com.zxhhyj.ui.basic`, `com.zxhhyj.ui.basic.item`, `com.zxhhyj.ui.theme`, `com.zxhhyj.ui.resources`, and `com.kyant.shapes`). No Material library or music-specific application modules are required.

In a Gradle build that includes this module:

```kotlin
commonMain.dependencies {
    implementation(project(":compose"))
}
```

Wrap your content in `StarTheme`. Colors, geometry, typography, elevation and opacity default to `:tokens`; a caller can still configure Compose color schemes, typography and the base card radius as before. Star UI does not ship font files; the default typography uses the platform system font, and the application can inject its own font through `starTextStyles(fontFamily)` or `StarTheme(typography = ...)`.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column
import com.zxhhyj.ui.basic.AppButton
import com.zxhhyj.ui.basic.AppSearchTextField
import com.zxhhyj.ui.basic.Text
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.starLightColorScheme

@Composable
fun Example() {
    var query by remember { mutableStateOf("") }
    StarTheme(colorScheme = starLightColorScheme()) {
        Column {
            AppSearchTextField(query, { query = it }, placeholder = "Search")
            AppButton(onClick = {}, text = { Text("Continue") }, enabled = query.isNotBlank())
        }
    }
}
```

## Liquid Glass

Set `material = StarMaterial.LiquidGlass` on the existing `StarTheme` or restore `StarMaterial.Classic` without changing the color scheme. `AppScaffold` supplies its body to `AppTopBar` and `AppCenterTopBar` for backdrop blur. For custom layouts, put artwork, gradients or scrolling content in a separate background slot:

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.zxhhyj.ui.basic.Card
import com.zxhhyj.ui.basic.StarGlassBackdrop
import com.zxhhyj.ui.theme.StarMaterial

@Composable
fun MaterialExample(glass: Boolean) {
    StarTheme(material = if (glass) StarMaterial.LiquidGlass else StarMaterial.Classic) {
        StarGlassBackdrop(background = {
            val colors = StarTheme.colors
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(colors.primary, colors.surface))))
        }) {
            Card(Modifier.padding(StarTheme.spacing.lg)) {
                Text("Star UI", Modifier.padding(StarTheme.spacing.lg))
            }
        }
    }
}
```

The foreground and `modifier` size the box. Only the background slot is sampled, keeping labels and icons sharp. Prefer detailed backgrounds: refraction is invisible over flat colors. Classic mode skips recording.

Put `StarAdaptiveScaffold` in the foreground to share one backdrop across navigation, cards, search and text fields. Controls inside a card show the card, not the wallpaper behind it.

For a stable wallpaper on Wasm, pass `backgroundKey = wallpaperRevision`. Skia can then reuse the blur and refraction of a large rounded panel when nested controls sample it repeatedly, without caching foreground text or buttons. Change the key when the wallpaper changes. Use `null` (the live default) during transitions, video or scrolling backgrounds. The gallery opts in only once a light wallpaper has settled.

To frost the page behind a dialog, put the whole page in an outer `StarGlassBackdrop`'s `background` slot and place `YesNoDialog`, `AppAlertDialog`, `SheetHost` and `ComposeToast` in its foreground, as in the [gallery](src/commonTest/kotlin/com/zxhhyj/ui/examples/ComponentGallery.kt). In the same window, only the page is blurred; dialog text and actions stay sharp. Dialogs in separate windows or without a backdrop retain translucent fills and edge highlights without sampling across windows.

Keep the theme and wallpaper above the navigation host and switch pages in the foreground. Provide `LocalAppBackHandler` and a localized `LocalAppBackLabel` to `AppCenterTopBar` or `AppTopBar`. Back buttons sample the frosted bar, not sharp text scrolling underneath. Controls inside `RoundColumn` sample the group's face in the same way. Use `gutter = false` on `StarAdaptiveScaffold` when `SettingsSection` or `SettingsRowSection` already supplies horizontal padding.

Place `Button(onClick = onPlay, colors = ButtonDefaults.clearButtonColors(tint = 0f)) { Text("Play") }` directly in the foreground to refract details without frosting. The default tint of 0.6 is more legible on busy backgrounds. Primary buttons keep their accent. `AppSlider`, `AppContinuousSlider`, `AppSwitch` and `StarSegmentedControl` capture their own tracks or labels; no additional backdrop is needed.

Place several `Button` instances directly inside `Row(horizontalArrangement = Arrangement.spacedBy(10.dp))`. Pull one toward its neighbour, or reduce the gap to 0–2 dp. Each button can reflect and join the nearest two siblings in the same layout. `StarGlassBackdrop` is only needed for sampling background artwork, not for the mutual reflection and merging. Text, disabled, explicitly bordered and elevated buttons stay separate.

[Kyant0 Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) 2.0.1 supplies the lens on supported rounded shapes on Android 13+, desktop and wasmJs. Android 12 / 12L and unsupported shapes omit refraction and fusion but preserve frost on panels. Android 11 or earlier and OpenHarmony use translucent fills and highlights.

## Adaptive layouts

`StarAdaptiveScaffold` measures the available outer width after safe-area insets, and selects bottom navigation, a rail, or a full sidebar using the same `StarAdaptiveLayouts` tokens as Vue. A nested `AppScaffold` inherits the outer layout policy. Ordinary `AppScaffold` calls also derive available width automatically unless a caller explicitly supplies `LocalAppWindowSize`.

```kotlin
@Composable
fun AdaptiveExample() {
    var selected by remember { mutableStateOf("home") }
    val entries = listOf(
        StarNavigationEntry("home", "Home", icon = { Text("H") }),
        StarNavigationEntry("settings", "Settings", icon = { Text("S") }),
    )
    StarAdaptiveScaffold(
        entries = entries,
        selectedId = selected,
        onSelect = { selected = it },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Text("Current page: $selected")
            Text("Layout: ${currentAdaptiveLayout.widthClass}")
        }
    }
}
```

Import `StarAdaptiveScaffold` and `StarNavigationEntry` from `com.zxhhyj.ui.basic`, and `currentAdaptiveLayout` from `com.zxhhyj.ui.theme`. The scaffold is full-size by default. Set `gutter = false` if the page handles its own horizontal padding; top/bottom inset padding continues to be supplied to the content slot. `currentAdaptiveLayout` exposes the shared grid, navigation and typography policy. For custom shells, `currentAppWindowSize()` reads the nearest adaptive scope or the platform window.

## Component examples

Copy the [examples directory](src/commonTest/kotlin/com/zxhhyj/ui/examples) into `commonMain` and call `ComponentGallery()` from your Compose host. These examples compile in the test source set and are not bundled in the library. Open **Settings → General** to change material, wallpaper and color mode, or **Details** for groups, surfaces and navigation. Each page keeps its own scroll and editing state.

For Wasm, also copy [BrowserGallery.kt](src/wasmJsTest/kotlin/com/zxhhyj/ui/examples/BrowserGallery.kt) into `wasmJsMain` and call `BrowserGallery()` for browser history and deep links such as `#settings/general`, `#settings/inputs` or `#details/items`. On direct entry, the toolbar back button returns to the parent page.

| Family | APIs demonstrated |
|---|---|
| Foundation | `Text` (plain/annotated), `Icon` (vector/painter), `Surface`, `Card`, `AppCard`, `Divider`, `AppDivider` |
| Actions | `Button`, `TextButton`, `IconButton`, `AppButton`, `AppIconButton`, `silentClickable` |
| Input & selection | `AppTextField` (both value types), `AppOutlinedTextField`, `AppSearchTextField`, `AppSwitch` (standard/compact), `AppSlider`, `AppContinuousSlider`, `SettingsField`, `SettingsChoiceRow` |
| Navigation | `StarAdaptiveScaffold`, `StarNavigationEntry`, `AppScaffold`, `AppTopBar`, `AppCenterTopBar`, `HorizontalNavigationBar`, `VerticalNavigationBar`, `NavigationItem`, `AppTabRow`, `AppTab` |
| Lists | `RoundColumn`, `roundColumn`, `groupedRoundColumn`, `Item`, `ItemCheckbox`, `ItemSlider`, `ItemSwitcher`, `ItemArrowRight`, `ItemDivider`, `ItemSubTitle`, `ItemSpacer`, `ItemTint`, `AppVerticalScrollBar` |
| Feedback | `LinearProgressIndicator`, `CircularProgressIndicator` (determinate and indeterminate), `AppAlertDialog`, `YesNoDialog`, `ComposeToast`, `LoadingContent`, `ErrorContent`, `EmptyContent` |
| Layout | `SlidingPanel`, `PanelController`, `SheetHost`, `BottomSheetProperties`, `SettingsSection`, `SettingsRowSection`, `DetailStats`, `DetailSectionTitle`, adaptive window sizes, continuous-curvature shapes |

The reusable toast and content-state/layout components previously living under the application's music package now use `com.zxhhyj.ui.basic`. Mount exactly one `ComposeToast.ComposeToast()` host in the root of the application, and call `ComposeToast.postToast(message)`. Error/empty components accept localized `title` and `message` from the caller and offer `icon` and `action` composable slots. They have no dependency on music resources or application state classes. Supply localized `showPasswordLabel` and `hidePasswordLabel` for secret `SettingsField` controls. `SheetHost` receives a nullable caller-owned item, a stable string key, an accessible `closeLabel` and an `onDismissRequest` callback; set the item to null to dismiss it. With `BottomSheetProperties(skipHalfExpanded = false)`, content taller than half the viewport supports half and full expansion.

## Build and verify

```bash
./gradlew :compose:assembleAndroidMain :compose:testAndroidHostTest
./gradlew :compose:jvmTest
./gradlew :compose:compileKotlinWasmJs :compose:compileTestKotlinWasmJs
```

The source license and third-party acknowledgements are included in [LICENSE](LICENSE), [NOTICE](NOTICE) and [Kyant Shapes license](licenses/kyant0-shapes-LICENSE.txt). HarmonyOS uses the separate `ohos` build host with matching CPF Kotlin/Compose forks and the same `:tokens` source.
