[中文](README.md)

# Star UI · Compose Multiplatform

`:compose` is the shared Compose library for Android, JVM and wasmJs. It preserves the existing Star Music imports (`com.zxhhyj.ui.basic`, `com.zxhhyj.ui.basic.item`, `com.zxhhyj.ui.theme`, `com.zxhhyj.ui.resources`, and `com.kyant.shapes`). No Material library or music-specific application modules are required.

In a Gradle build that includes this module:

```kotlin
commonMain.dependencies {
    implementation(project(":compose"))
}
```

Wrap your content in `StarTheme`. Colors, geometry, typography, elevation and opacity default to `:tokens`; a caller can still configure Compose color schemes, typography and the base card radius as before. The default typography uses the bundled, unmodified HarmonyOS Sans SC variable font with the shared token weights. An explicitly supplied custom font family overrides it. This software uses HarmonyOS Sans SC. Copyright 2021 Huawei Device Co., Ltd. The [font agreement](src/commonMain/composeResources/files/harmonyos_sans_license.txt) is bundled in the resources; downstream apps must retain it and display a prominent font-use notice.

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

## Wasm startup font

For browser executables using the default Star UI typography, include the startup font in the initial webpack entry bundle rather than loading it as a Compose resource after the first frame. In the consuming executable module's `build.gradle.kts` (after configuring `kotlin`), apply the shared packaging script, using the project path of the Star UI Compose module:

```kotlin
extra["starUiStartupFontProjectPath"] = ":compose"
apply(from = project(":compose").file("wasm-startup-font.gradle"))
```

In the Wasm entry point, call `com.zxhhyj.ui.theme.installStarUiStartupFont()` before creating the Compose viewport. The entry bundle contains the complete unmodified HarmonyOS Sans SC font; installation creates blocking font faces for the shared weights before rendering. Production distributions omit the duplicate standalone font resource while retaining its license. The first download is necessarily larger, but the renderer never needs to use the incomplete default Skia font for this startup typography. Native targets continue to use their bundled Compose resource font.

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

[`ComponentGallery.kt`](src/commonTest/kotlin/com/zxhhyj/ui/examples/ComponentGallery.kt) is an interactive common-source gallery, compiled with the test source set (not bundled into the UI library). Copy it into your application's `commonMain` and invoke `ComponentGallery()` in your existing Compose host. It demonstrates light/dark and custom accents, selected/disabled states, editable fields, retry actions, dialogs, both slider styles, grouped items, scrollbars, the scaffold, and a draggable panel. It does not need music data or resources.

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

The source license and third-party acknowledgements are included in [LICENSE](LICENSE), [NOTICE](NOTICE) and [Kyant Shapes license](licenses/kyant0-shapes-LICENSE.txt). HarmonyOS uses the separate `ohos` build host with matching CPF Kotlin/Compose forks and the same `:tokens` source. The Wasm startup-font packaging is only applied to browser executables.
