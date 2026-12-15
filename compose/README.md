[English](README_EN.md)

# Star UI · Compose Multiplatform

`:compose` 是 Android、JVM 与 wasmJs 共用的 Compose 库。它保留 Star Music 原有的导入路径（`com.zxhhyj.ui.basic`、`com.zxhhyj.ui.basic.item`、`com.zxhhyj.ui.theme`、`com.zxhhyj.ui.resources` 与 `com.kyant.shapes`），不需要引入 Material 库或音乐业务的应用模块。

在包含该模块的 Gradle 构建中：

```kotlin
commonMain.dependencies {
    implementation(project(":compose"))
}
```

用 `StarTheme` 包裹界面内容。颜色、几何、字体排印、高度与透明度默认取自 `:tokens`；调用方仍可像以前一样配置 Compose 的配色方案、字体排印与基础卡片圆角。Star UI 不提供字体文件，默认字体排印使用平台默认字体；应用层可以通过 `starTextStyles(fontFamily)` 或 `StarTheme(typography = ...)` 注入自己的字体。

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

## 液态玻璃

给现有 `StarTheme` 传入 `material = StarMaterial.LiquidGlass` 即可切换，改回 `StarMaterial.Classic` 恢复原样。材质不影响配色。`AppScaffold` 会把正文提供给上方的 `AppTopBar` 和 `AppCenterTopBar` 做背景模糊。对于自定义布局，把图片、渐变或滚动内容放在独立的背景槽里：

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

前景和 `modifier` 决定容器大小。只有背景槽参与采样，文字和图标保持清晰。优先为有细节的背景使用这层容器，纯色背景看不出折射。经典模式不录制背景。

整页接入时，将 `StarAdaptiveScaffold` 放在前景。导航、卡片、搜索和输入框会共享背景；卡片内部的控件只透出当前卡片，不会穿透到壁纸。

Wasm 上的静态壁纸可以传入 `backgroundKey = wallpaperRevision`。当嵌套控件反复采样同一块大圆角面板时，Skia 可以复用面板的模糊和折射结果，不会缓存前景文字或按钮。壁纸内容变化时更新这个键；动画过渡、视频和滚动背景使用 `null`（默认实时采样）。组件陈列只在浅色壁纸过渡结束后启用复用。

要让对话框模糊背后的页面，像[组件陈列](src/commonTest/kotlin/com/zxhhyj/ui/examples/ComponentGallery.kt)一样，把整个页面放进外层 `StarGlassBackdrop` 的 `background` 槽，把 `YesNoDialog`、`AppAlertDialog`、`SheetHost` 和 `ComposeToast` 放进它的前景槽。同一窗口内，弹窗只模糊背景，正文与操作按钮保持清晰。若平台为对话框创建独立窗口，或未提供背景层，则保留半透明底色和边缘高光，不跨窗口读取画面。

二级页面与首页共用外层主题和壁纸，在前景切换内容即可。给 `AppCenterTopBar` 或 `AppTopBar` 提供 `LocalAppBackHandler` 和本地化的 `LocalAppBackLabel`。顶栏会先模糊滚动的正文，返回按钮再从顶栏取样；`RoundColumn` 内的控件同样只从分组底板取样。`SettingsSection`、`SettingsRowSection` 自带水平留白，配合 `StarAdaptiveScaffold` 时设置 `gutter = false`，避免重复缩进。

在背景容器的前景直接放 `Button(onClick = onPlay, colors = ButtonDefaults.clearButtonColors(tint = 0f)) { Text("Play") }` 可以观察清晰的边缘折射。`tint` 默认 0.6；复杂底图上保留一些底色更易读。普通主按钮保留强调色。`AppSlider`、`AppContinuousSlider`、`AppSwitch` 和 `StarSegmentedControl` 各自采集轨道或标签，不需要额外包裹背景容器。

将多个 `Button` 直接放在同一 `Row(horizontalArrangement = Arrangement.spacedBy(10.dp))` 内即可互相反射。按压后往相邻按钮拖动，或把间距缩至 0–2 dp，弧边就会连在一起。每个按钮最多采样同一布局中最近的两个邻居。背景图片需要 `StarGlassBackdrop`，相邻按钮之间的颜色反射和融合不需要。文字、禁用、有自定义边框或非零海拔的按钮不参与融合。

使用 [Kyant0 Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) 2.0.1。Android 13+、桌面和 wasmJs 在支持的圆角形状上使用镜片。Android 12 / 12L 或不支持镜片的形状无折射和液桥，磨砂面板仍有模糊。Android 11 及以下、鸿蒙使用透色和高光。

## 自适应布局

`StarAdaptiveScaffold` 在扣除安全区内边距后测量外层可用宽度，并使用与 Vue 相同的 `StarAdaptiveLayouts` 令牌，在底部导航、窄侧栏与完整侧栏之间选择。嵌套的 `AppScaffold` 继承外层的布局策略。普通的 `AppScaffold` 调用也会自动推导可用宽度，除非调用方显式提供 `LocalAppWindowSize`。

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

从 `com.zxhhyj.ui.basic` 导入 `StarAdaptiveScaffold` 与 `StarNavigationEntry`，从 `com.zxhhyj.ui.theme` 导入 `currentAdaptiveLayout`。该脚手架默认占满整个尺寸。若页面自行处理水平内边距，可设置 `gutter = false`；顶部与底部的内嵌内边距仍会传给内容槽位。`currentAdaptiveLayout` 暴露共享的网格、导航与字体排印策略。自定义外壳可调用 `currentAppWindowSize()` 读取最近的自适应作用域或平台窗口。

## 组件示例

将 [examples 目录](src/commonTest/kotlin/com/zxhhyj/ui/examples) 的示例复制到 `commonMain`，在 Compose 宿主中调用 `ComponentGallery()`。这些页面随测试源码集编译，不打包进 UI 库。进入 **Settings → General** 切换材质、壁纸和深色模式；进入 **Details** 查看分组、表面和导航。页面各自保留滚动位置与编辑状态。

Wasm 宿主可以另外复制 [BrowserGallery.kt](src/wasmJsTest/kotlin/com/zxhhyj/ui/examples/BrowserGallery.kt) 至 `wasmJsMain`，改用 `BrowserGallery()` 接入浏览器历史。可直接访问 `#settings/general`、`#settings/inputs` 和 `#details/items`；直接打开时，顶栏返回键回到上级页面。

| 类别 | 演示的 API |
|---|---|
| 基础 | `Text`（普通 / 标注）、`Icon`（矢量 / painter）、`Surface`、`Card`、`AppCard`、`Divider`、`AppDivider` |
| 操作 | `Button`、`TextButton`、`IconButton`、`AppButton`、`AppIconButton`、`silentClickable` |
| 输入与选择 | `AppTextField`（两种值类型）、`AppOutlinedTextField`、`AppSearchTextField`、`AppSwitch`（标准 / 紧凑）、`AppSlider`、`AppContinuousSlider`、`SettingsField`、`SettingsChoiceRow` |
| 导航 | `StarAdaptiveScaffold`、`StarNavigationEntry`、`AppScaffold`、`AppTopBar`、`AppCenterTopBar`、`HorizontalNavigationBar`、`VerticalNavigationBar`、`NavigationItem`、`AppTabRow`、`AppTab` |
| 列表 | `RoundColumn`、`roundColumn`、`groupedRoundColumn`、`Item`、`ItemCheckbox`、`ItemSlider`、`ItemSwitcher`、`ItemArrowRight`、`ItemDivider`、`ItemSubTitle`、`ItemSpacer`、`ItemTint`、`AppVerticalScrollBar` |
| 反馈 | `LinearProgressIndicator`、`CircularProgressIndicator`（确定式与不确定式）、`AppAlertDialog`、`YesNoDialog`、`ComposeToast`、`LoadingContent`、`ErrorContent`、`EmptyContent` |
| 布局 | `SlidingPanel`、`PanelController`、`SheetHost`、`BottomSheetProperties`、`SettingsSection`、`SettingsRowSection`、`DetailStats`、`DetailSectionTitle`、自适应窗口尺寸、连续曲率形状 |

原本位于应用音乐包下的可复用 toast 与内容状态 / 布局组件，现已统一改用 `com.zxhhyj.ui.basic`。在应用根节点挂载且只挂载一个 `ComposeToast.ComposeToast()` 宿主，并调用 `ComposeToast.postToast(message)` 弹出提示。错误与空内容组件接受调用方传入的本地化 `title` 与 `message`，并提供 `icon` 与 `action` 两个可组合内容槽位；它们不依赖音乐资源，也不依赖应用状态类。密钥类型的 `SettingsField` 控件需要提供本地化的 `showPasswordLabel` 与 `hidePasswordLabel`。`SheetHost` 接收调用方持有的可空条目、稳定的字符串键、无障碍用的 `closeLabel` 以及 `onDismissRequest` 回调；把该条目置为 null 即可关闭。使用 `BottomSheetProperties(skipHalfExpanded = false)` 时，高于半个视口的内容支持半展开与全展开。

## 构建与验证

```bash
./gradlew :compose:assembleAndroidMain :compose:testAndroidHostTest
./gradlew :compose:jvmTest
./gradlew :compose:compileKotlinWasmJs :compose:compileTestKotlinWasmJs
```

源码许可与第三方致谢见 [LICENSE](LICENSE)、[NOTICE](NOTICE) 与 [Kyant Shapes 许可](licenses/kyant0-shapes-LICENSE.txt)。鸿蒙使用独立的 `ohos` 构建宿主，配套对应的 CPF Kotlin / Compose fork，并复用同一份 `:tokens` 源码。
