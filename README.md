# star-ui

Star 的设计令牌与多端实现：`tokens` 定义一次颜色、尺寸、形状与字级，Compose（Android / JVM / wasmJs）与 Web（`@star/ui`）都从它派生。

## 平台支持

| 平台 | 状态 |
| --- | --- |
| Android（Compose） | 支持 |
| JVM（Compose Desktop） | 支持 |
| wasmJs | 支持 |
| Web（`@star/ui`） | 支持 |
| Web（陈列站） | 支持 |
| OpenHarmony arm64 | 部分支持 |

## 导入

### 模块与坐标

| 模块 | Gradle 路径 | 用途 |
|---|---|---|
| `tokens/` | `:tokens` | 平台中立的设计令牌：颜色、间距、尺寸、圆角、字级、断点、阴影、透明度；另提供 `:tokens:exportWeb` 导出 Web 产物 |
| `compose/` | `:compose` | Compose Multiplatform 通用组件与主题，保留 `com.zxhhyj.ui.*` 包名 |
| `web/` | — | npm 包 `@star/ui`：令牌产物 + Vue 组件 |
| `site/` | — | 组件与令牌陈列站，不对外发布 |

### Gradle（Maven 坐标）

`tokens` 与 `compose` 发布到静态 Maven 仓库，消费方无需把本仓库放进自己的 Gradle 构建：

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven("https://winlean.github.io/maven-repo")
        mavenCentral()
    }
}
```

```kotlin
// build.gradle.kts：按实际版本替换 <version>
commonMain.dependencies {
    implementation("com.zxhhyj:star-ui-compose:<version>")
}
```

可用坐标（Kotlin Multiplatform，含 Android / JVM / wasmJs 变体，均带 `star-ui-` 前缀）：

| 坐标 | 用途 |
|---|---|
| `com.zxhhyj:star-ui-compose` | Compose Multiplatform 通用组件与主题，保留 `com.zxhhyj.ui.*` 包名 |
| `com.zxhhyj:star-ui-tokens` | 平台中立的设计令牌；`compose` 会以 `api` 传递它 |

只用到 `StarTheme` 等组件时通常只需要 `star-ui-compose`。正式版来自 `v<version>` 标签（例如 `v1.0.0`），开发快照为 `0.1.0-SNAPSHOT`，可在 [winlean/maven-repo](https://winlean.github.io/maven-repo) 与 [releases 页面](https://github.com/winlean/star-ui/releases)查看已发布版本。OpenHarmony `ohosArm64` 变体以 `-ohos` 后缀一并发布（如 `star-ui-compose-ohos`）。

仓库内开发也可继续使用 project 依赖：`include(":tokens", ":compose")`，依赖写法为 `implementation(project(":compose"))`；`compose` 已经以 `api(project(":tokens"))` 传递令牌。把本仓库作为同级目录或 git submodule 引入时，路径按实际位置调整，`:tokens`、`:compose` 需要落在同一个 Gradle 构建中。

### Gradle（发布）

- `main` 的 push / pull request 会运行 `:tokens:jvmTest :compose:jvmTest :compose:testAndroidHostTest`。
- 推送 `v<version>` 标签（版本号需为 `X.Y.Z` 或 `-alpha01` / `-beta01` / `-rc01` 这类后缀）由 CNB 流水线发布；已存在的版本会被拒绝，不覆盖已发布制品。
- 本地发布演练可用 `./gradlew -PreleaseVersion=0.0.1 -PstagingRepository=build/staging stageReleaseArtifacts` 写到本地目录；GitHub Actions 会将其合入 `https://winlean.github.io/maven-repo`。

### npm（`@star/ui`）

`@star/ui` 发布到 CNB npm 制品库，版本与 Maven 制品一致，取自 `v<version>` 标签（当前 `1.0.0`）。制品可公开读取，消费方在项目的 `.npmrc` 中只需配置源地址：

```ini
@star:registry=https://npm.cnb.cool/zxhhyj.com/npm/-/packages/
```

然后安装：

```bash
pnpm add @star/ui
```

只有发布（`npm publish`）或以后把制品库改为私有时才需要 `CNB_TOKEN` 鉴权；下载安装不需要。

`v<version>` 标签流水线会依次发布 Maven 制品和 `@star/ui@<version>`；已存在的版本会被拒绝，不覆盖。

仓库内开发或未发布时，用本地目录链接（`vue` 是 peer 依赖，需要调用方自己安装）：

```bash
pnpm add file:../star-ui/web
```

`web/package.json` 的 `exports` 入口：

| 入口 | 内容 |
|---|---|
| `@star/ui` | Vue 组件，以及 `StarShapes`、`starShapePath`、`vStarShape`、`useStarAdaptiveLayout` 等具名导出 |
| `@star/ui/style.css` | 组件样式入口 |
| `@star/ui/tokens.css` | `:root` 与 `[data-theme="dark"]` 令牌变量，手写 CSS 直接用 |
| `@star/ui/adaptive.css` | 响应式档位变量、媒体查询与局部尺寸覆盖 |
| `@star/ui/tokens.tailwind.css` | Tailwind v4 `@theme` 块，带 `bg-star-primary` 一类工具类 |
| `@star/ui/tokens` | 类型化常量与 `starVar` 引用映射（TypeScript 源码） |
| `@star/ui/tokens.json` | 扁平的 `变量名 → 值` 映射 |
| `@star/ui/shape-license.txt` | Kyant0/Shapes 许可原文 |

除 `style.css` 与 `shape-license.txt` 外，其余入口都指向 `web/src/generated/` 下的生成文件（在 `.gitignore` 里，**不入库**；发布出去的包里会包含发布时生成的文件）：在仓库内安装或构建前要先跑一次 `./gradlew :tokens:exportWeb`，否则 CSS / TS 入口是空的。

### Web 组件

`web/src/components/` 下 43 个 Vue 组件全部从 `@star/ui` 导出：

- 基础：`StarText`、`StarIcon`、`StarButton`（primary / tonal / quiet / danger / text）、`StarIconButton`、`StarChip`、`StarBadge`、`StarSurface`、`StarCard`、`StarDivider`、`StarGroup`、`StarSectionTitle`、`StarImage`、`StarTheme`
- 列表与设置：`StarItem`、`StarSwitchItem`、`StarCheckboxItem`、`StarSliderItem`、`StarStats`、`StarVirtualList`
- 表单与选择：`StarTextField`、`StarSearchField`、`StarPasswordField`、`StarSwitch`、`StarCheckbox`、`StarSlider`、`StarTabs`、`StarChoiceRow`
- 导航与布局：`StarSidebar`、`StarNavItem`、`StarBottomNav`、`StarTopBar`、`StarScaffold`、`StarAdaptiveScaffold`、`StarAdaptiveGrid`、`StarScrollArea`、`StarSlidingPanel`
- 弹层与反馈：`StarDialog`、`StarAlertDialog`、`StarBottomSheet`、`StarToast`、`StarProgress`、`StarSpinner`、`StarContentState`

样式只引用令牌变量（`var(--star-*)`），不依赖 Tailwind；Tailwind 只用在陈列站的布局上。

## 快速开始

### 生成 web 令牌

```bash
./gradlew :tokens:exportWeb
```

产物写入 `web/src/generated/`（不入库）：

| 文件 | 用途 |
|---|---|
| `tokens.css` | `:root` + `[data-theme="dark"]` 变量 |
| `adaptive.css` | 同一份布局档位生成的响应式变量与媒体查询 |
| `tokens.tailwind.css` | Tailwind v4 `@theme` 块 |
| `tokens.ts` | 类型化常量与 `starVar` 引用映射 |
| `tokens.json` | 扁平 `变量名 → 值` 映射 |

### Compose 最小示例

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

颜色、几何、字体排印、高度与透明度默认取自 `:tokens`，调用方仍可覆盖 Compose 的配色方案、字体排印与基础卡片圆角。组件与包名清单见 [Compose 模块](compose/README.md)。

### Web 用法

**最低支持版本**：Vue 3.5.40（3.x）；Chrome、Edge 和 Android System WebView 143，Firefox 146，Safari、iOS / iPadOS 和 WKWebView 26.4。以浏览器内核为准，不是 Android 系统或 iOS 上第三方浏览器的应用版本。组件库与示例站点的 JS / CSS 构建目标共用 [Browserslist 配置](web/package.json)，下限按 [CSS `@scope` 跨引擎兼容情况](https://web-platform-dx.github.io/web-features-explorer/features/scope/) 选取。

对照 Compose 的液态玻璃效果，优先用 Chromium 143+。Firefox 和 WebKit 使用相同的布局、磨砂、按钮液桥与拖动交互，不依赖它们尚不能稳定绘制的 SVG 背景位移（[WebKit](https://bugs.webkit.org/show_bug.cgi?id=245510)、[Firefox](https://bugzilla.mozilla.org/show_bug.cgi?id=1961378)）。已识别的低版本或缺少关键特性的浏览器会尽量以经典样式运行，但不在支持范围内。

```bash
./gradlew :tokens:exportWeb
pnpm install
pnpm --filter @star/ui build
```

```vue
<script setup lang="ts">
import { StarButton } from '@star/ui'
import '@star/ui/tokens.css'
import '@star/ui/style.css'
</script>

<template>
  <StarButton variant="primary">下载</StarButton>
</template>
```

`web` 与 `site` 是 pnpm workspace 的两个包，`site` 通过 `workspace:*` 链接到 `web`，改完组件重新 `pnpm --filter @star/ui build` 就能在陈列站里看到，不用重装依赖。

### 主题材质：经典 / 液态玻璃

材质是 `StarTheme` 的独立选项。把它绑定到设置页的开关即可，不需要重建配色、字体或形状。根主题默认经典，子主题不指定材质时继承；可显式切回经典。卡片、导航、表单、选择控件、进度指示器和浮层都跟随这个开关。无需给每个组件单独套一层玻璃。

```kotlin
StarTheme(material = if (glass) StarMaterial.LiquidGlass else StarMaterial.Classic) {
    AppContent()
}
```

```vue
<StarTheme :material="glass ? 'liquid-glass' : 'classic'">
  <AppContent />
</StarTheme>
```

- Compose：用 `StarTheme.material` 读取当前值。`AppScaffold` 的标准顶栏会模糊滚动到下方的内容。让圆角卡片、按钮等折射指定的背景时，使用 [StarGlassBackdrop](compose/README.md#液态玻璃) 将背景和控件分层。
- Vue：从 `@star/ui` 导入 `StarTheme` 和 `useStarMaterial()` 读取实际材质。挂载后，`useStarGlassSupport()` 返回的响应式值表示可用效果：`refractive`（含实时折射）、`frosted`（磨砂）或 `classic`（仅经典）。开启强制颜色或减少透明度会暂停玻璃，取消后恢复原选择。陈列站地址加 `?glass#material` 可直接体验按压和拖动。

想看无底色的清玻璃，Compose 使用 `ButtonDefaults.clearButtonColors(tint = 0f)`，Vue 使用 `<StarButton variant="quiet" style="--star-glass-button-tint: 0">`。调大 0–1 之间的 `tint` 可增强文字与复杂背景的对比。滑块和开关按下时会放大轨道，分段控件可按住选中项横拖，松手时提交选择。

**相邻按钮**：把启用的普通胶囊按钮放在同一主题下的同一个 `Row` 或 DOM 父元素中，建议间距 10 dp / px。按住其中一个朝邻居拉动，实际边缘间距不足 6 时相向鼓起，小于约 3 时形成液桥。各自仍有独立的焦点和点击动作。清玻璃的弧边会映出周围背景和邻近按钮的颜色；在演示中点击两侧换色，或开启“同色”再把间距调到 0 看连续轮廓。文字按钮、禁用按钮不参与。Vue 的磨砂和折射模式共用液桥，超过 12 个按钮或覆盖区域超过 22 万平方像素时退回独立镜片。

视觉参考 [Liquid Glass](https://liquidglass.onemorethink.dev/docs)。两端使用共享 `StarGlass` 令牌，不需要引入 React。

### 形状

`tokens.StarShapes` 同时定义命名半径和曲线类型；Compose 的 `StarTheme.shapes` 与 Web 的 `StarShapes` 使用相同预设。Web 把 [Kyant0/Shapes](https://github.com/Kyant0/Shapes) 的原始连续曲率算法移植为 TypeScript，不是用普通 `border-radius` 顶替连续曲率；圆形胶囊仍用圆弧。

Vue 基础组件已内置形状，自定义组件可直接用指令或路径 API：

```vue
<script setup lang="ts">
import { StarShapes, vStarShape } from '@star/ui'
</script>

<template>
  <div v-star-shape="StarShapes.card">卡片形状</div>
  <div v-star-shape="StarShapes.uneven({ topStart: 16, topEnd: 16, bottomEnd: 0, bottomStart: 0 })">面板形状</div>
</template>
```

`StarShapes.path(width, height, shape, direction)` 生成 SVG 轮廓，`vStarShape` 依据真实元素尺寸更新路径；浏览器不支持所需裁剪能力时回退到普通圆角。指令用 `--star-shape-border-color` 设轮廓色，`--star-shape-background` 与 `--star-shape-shadow` 支持不裁剪内容的绘制模式（`{ shape, clipContent: false }`）。

### 字体

Star UI 不打包、不加载、也不指定字体。`:tokens` 只定义字级（大小、字重、行高）；Compose 的 `starTextStyles(fontFamily)` 允许应用层注入 `FontFamily`，Web 由应用在自己的 CSS 中设置 `font-family`。字体文件、加载策略与许可均由应用层负责。

### 自适应布局

`tokens/` 的 `StarAdaptiveLayouts` 是 Compose 与 Vue 自适应外壳的唯一规则来源。判档用外壳实际可用宽度（Compose 的 dp、浏览器的 CSS px），不用设备类型或物理像素；外壳内部的档位共享，不会因侧栏占位再次切换。

| 宽度 | 导航 | 页边距 | 顶栏 |
|---|---|---:|---:|
| `<600` | 底部导航 | 16 | 56 |
| `600 ≤ width < 960` | 84 宽图标侧栏 | 24 | 64 |
| `≥960` | 248 宽完整侧栏 | 32 | 64 |

页面最大内容宽度、标题字号、网格最小列宽与间距同样来自该档位配置。Compose 使用 `StarAdaptiveScaffold` 与 `StarNavigationEntry`；Vue 使用 `StarAdaptiveScaffold` 与 `useStarAdaptiveLayout()`，也可以直接从 `@star/ui/tokens` 导入 `resolveStarAdaptiveLayout(width)` 与 `starAdaptiveLayouts`。改完 Kotlin 令牌后跑一次 `./gradlew :tokens:exportWeb` 并重建 Web 库，不需要手改 Vue 断点或 Compose 尺寸。

### 设计约束

- `tokens` 模块不允许依赖 Compose，否则 web 侧会连带拖进 skiko。
- 颜色和尺寸只在 `tokens` 里定义一次，compose 与 web 从它派生，不手抄。
- 派生色（`selectedContainer`、`disabledContainer`、`focusRing` 等）必须在 `tokens` 里算平，因为 web 侧跑不了 Kotlin。
- alpha 用浮点保存而不是 8 位整数，否则 `0.08` 会变成 `0.078`，两端颜色不再逐位相同。
- 形状令牌共享半径和曲线类型；Compose 与 Vue 都用 Kyant0/Shapes 的连续曲率数学模型，圆形胶囊用圆弧。
- 组件样式不用 Tailwind 的 `@apply`，否则 `@star/ui` 会把 Tailwind 变成硬依赖。

## 构建与测试

```bash
./gradlew :tokens:jvmTest :compose:jvmTest
./gradlew :tokens:exportWeb
pnpm install
pnpm --filter @star/ui test
pnpm --filter @star/ui-site typecheck
pnpm --filter @star/ui-site build
pnpm --filter @star/ui-site test
```

本地预览陈列站：

```bash
pnpm --filter @star/ui-site dev --port 5173 --strictPort
```

陈列站展示令牌（语义色、字级、间距、圆角）与全部组件的交互示例。`@star/ui` 的测试覆盖全部组件的导出、服务端渲染与目录，以及构建产物的令牌引用。

## 许可证

本项目基于 [MIT 许可证](LICENSE)。
