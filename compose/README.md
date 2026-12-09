[English](README_EN.md)

# Star UI · Compose Multiplatform

`:compose` 是 Android、JVM 与 wasmJs 共用的 Compose 库。它保留 Star Music 原有的导入路径（`com.zxhhyj.ui.basic`、`com.zxhhyj.ui.basic.item`、`com.zxhhyj.ui.theme`、`com.zxhhyj.ui.resources` 与 `com.kyant.shapes`），不需要引入 Material 库或音乐业务的应用模块。

在包含该模块的 Gradle 构建中：

```kotlin
commonMain.dependencies {
    implementation(project(":compose"))
}
```

用 `StarTheme` 包裹界面内容。颜色、几何、字体排印、高度与透明度默认取自 `:tokens`；调用方仍可像以前一样配置 Compose 的配色方案、字体排印与基础卡片圆角。默认字体排印使用随包分发的、未经修改的 HarmonyOS Sans SC 可变字体，字重取自共享令牌；显式传入的自定义字体族会覆盖这一默认。本软件使用 HarmonyOS Sans SC。Copyright 2021 Huawei Device Co., Ltd. [字体许可协议](src/commonMain/composeResources/files/harmonyos_sans_license.txt) 随资源一同分发，下游应用必须保留该协议并显著声明字体的使用。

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

## Wasm 启动字体

对于使用 Star UI 默认字体排印的浏览器可执行程序，应把启动字体放进初始 webpack 入口包，而不是等首帧渲染之后再作为 Compose 资源加载。在消费方可执行模块的 `build.gradle.kts` 中（`kotlin` 配置之后），用 Star UI Compose 模块的项目路径应用共享打包脚本：

```kotlin
extra["starUiStartupFontProjectPath"] = ":compose"
apply(from = project(":compose").file("wasm-startup-font.gradle"))
```

在 Wasm 入口处，创建 Compose viewport 之前调用 `com.zxhhyj.ui.theme.installStarUiStartupFont()`。入口包中包含完整的、未经修改的 HarmonyOS Sans SC 字体；安装过程会在渲染前为共享字重创建阻塞式字体面。生产分发产物会省略重复的独立字体资源，但保留其许可。首次下载体积必然更大，但渲染器无需为该启动字体排印退回到不完整的 Skia 默认字体。原生目标继续使用随包分发的 Compose 资源字体。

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

[`ComponentGallery.kt`](src/commonTest/kotlin/com/zxhhyj/ui/examples/ComponentGallery.kt) 是一个公共源码的交互式陈列页，随测试源码集一同编译（不打包进 UI 库）。把它复制到应用的 `commonMain`，在现有的 Compose 宿主中调用 `ComponentGallery()` 即可。它演示了浅色 / 深色主题与自定义强调色、选中 / 禁用状态、可编辑字段、重试操作、对话框、两种滑块样式、分组条目、滚动条、脚手架以及可拖动面板。它不需要音乐数据或音乐资源。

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

源码许可与第三方致谢见 [LICENSE](LICENSE)、[NOTICE](NOTICE) 与 [Kyant Shapes 许可](licenses/kyant0-shapes-LICENSE.txt)。鸿蒙使用独立的 `ohos` 构建宿主，配套对应的 CPF Kotlin / Compose fork，并复用同一份 `:tokens` 源码。Wasm 启动字体打包仅应用于浏览器可执行程序。
