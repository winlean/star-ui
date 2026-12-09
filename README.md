# star-ui

Star 的设计令牌与多端实现：`tokens` 定义一次颜色、尺寸、形状与字级，Compose（Android / JVM / wasmJs）与 Web（`@star/ui`）都从它派生。

## 平台支持

| 平台 | 状态 | 说明 |
|---|---|---|
| Android（Compose） | 支持 | `:compose` 声明 android 目标，`minSdk` 与 `compileSdk` 见 `gradle/libs.versions.toml`；Compose 矢量资源随库打包 |
| JVM（Compose Desktop） | 支持 | `:compose` 的 `jvm()` 目标；测试通过 `compose.desktop.currentOs` 运行，见 `compose/build.gradle.kts` |
| wasmJs | 支持 | `:tokens` 与 `:compose` 均声明 `wasmJs { browser() }` |
| Web（`@star/ui` npm 包） | 支持 | Vue 组件与生成的令牌 CSS / TS；入口见下方 exports 表，未发布到 registry 时用 `file:` 链接 |
| Web（陈列站 `site`） | 支持 | Vite + Vue 站点，本地 `pnpm --filter @star/ui-site dev` |
| OpenHarmony arm64 | 部分支持 | `ohos/` 是独立构建，使用 CPF fork 的 Kotlin / Compose 版本编译 `tokens` 与 `compose`；主 Gradle 构建不含该目标，版本映射见 `ohos/settings.gradle.kts` |

## 导入

### 模块与坐标

| 模块 | Gradle 路径 | 用途 |
|---|---|---|
| `tokens/` | `:tokens` | 平台中立的设计令牌：颜色、间距、尺寸、圆角、字级、断点、阴影、透明度；另提供 `:tokens:exportWeb` 导出 Web 产物 |
| `compose/` | `:compose` | Compose Multiplatform 通用组件与主题，保留 `com.zxhhyj.ui.*` 包名 |
| `web/` | — | npm 包 `@star/ui`：令牌产物 + Vue 组件 |
| `site/` | — | 组件与令牌陈列站，不对外发布 |

### Gradle（project 依赖）

本仓库没有 `maven-publish` 配置，**尚未发布任何 Maven 制品**，因此不存在 Maven 坐标和版本号；仓库内以 project 依赖方式引入：

```kotlin
// settings.gradle.kts
include(":tokens", ":compose")
```

```kotlin
// compose 或应用模块的 build.gradle.kts
commonMain.dependencies {
    api(project(":tokens"))
    implementation(project(":compose"))
}
```

`compose` 已经以 `api(project(":tokens"))` 传递令牌，只用到 `StarTheme` 等组件时通常只需要 `project(":compose")`。把本仓库放在自己的构建里（例如作为 git submodule 或同级目录）时，路径按实际位置调整；`:tokens`、`:compose` 需要落在同一个 Gradle 构建中。

### npm（`@star/ui`）

发布到注册表后直接安装：

```bash
pnpm add @star/ui
```

仓库内开发或未发布时，用本地目录链接（`vue` 是 peer 依赖，需要调用方自己安装）：

```bash
pnpm add file:../star-ui/web
```

`web/package.json` 的 `exports` 入口：

| 入口 | 内容 |
|---|---|
| `@star/ui` | Vue 组件，以及 `StarShapes`、`starShapePath`、`vStarShape`、`useStarAdaptiveLayout` 等具名导出 |
| `@star/ui/style.css` | 组件样式入口，已引入字体 |
| `@star/ui/tokens.css` | `:root` 与 `[data-theme="dark"]` 令牌变量，手写 CSS 直接用 |
| `@star/ui/fonts.css` | HarmonyOS Sans SC 的 `@font-face` 与 `--star-font-family` |
| `@star/ui/adaptive.css` | 响应式档位变量、媒体查询与局部尺寸覆盖 |
| `@star/ui/tokens.tailwind.css` | Tailwind v4 `@theme` 块，带 `bg-star-primary` 一类工具类 |
| `@star/ui/tokens` | 类型化常量与 `starVar` 引用映射（TypeScript 源码） |
| `@star/ui/tokens.json` | 扁平的 `变量名 → 值` 映射 |
| `@star/ui/font-license.txt`、`@star/ui/shape-license.txt` | 字体许可、Kyant0/Shapes 许可原文 |

除 `style.css` 与 `shape-license.txt` 外，其余入口都指向 `web/src/generated/` 下的生成文件（在 `.gitignore` 里，**不入库**）：先跑一次 `./gradlew :tokens:exportWeb` 再安装或构建，否则 CSS / TS 入口是空的。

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
| `fonts.css`、`fonts/` | 共享 HarmonyOS Sans SC 可变字体、原始许可、`@font-face` 声明 |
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

默认字体是 HarmonyOS Sans SC（鸿蒙黑体），采用 OpenHarmony 官方未修改的 2.040 可变字体（`wght` 轴 40–900）。同一原始 TTF 存放在 Compose 的 `commonMain/composeResources/font/`，Web 导出任务按字节复制它并生成 `@font-face`、`--star-font-family` 和 Tailwind `--font-sans`。`@star/ui/style.css` 已引入字体；只用 Tailwind 令牌的页面还需引入 `@star/ui/fonts.css`。

原始字体约 20.6 MB，gzip -9 后约 14.9 MB；浏览器使用 `font-display: swap`、按实际使用加载。为遵守字体许可，当前不做裁剪、格式转换或重新打包。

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

| 第三方组件 | 许可 | 位置 |
|---|---|---|
| HarmonyOS Sans SC 2.040 可变字体（Copyright 2021 Huawei Device Co., Ltd.） | HarmonyOS Sans Fonts License Agreement，不适用本项目的 MIT 许可 | [字体许可原文](compose/src/commonMain/composeResources/files/harmonyos_sans_license.txt)，Web 侧经 `@star/ui/font-license.txt` 提供 |
| Kyant0/Shapes 连续曲率算法 | Apache-2.0 | [Web 形状许可](web/src/kyant0-shapes-LICENSE.txt) 与 Compose 模块内 |

嵌入该字体的软件必须显著声明字体使用并保留完整许可与版权声明；为遵守许可，字体文件不做裁剪、转换或重新打包。

## 仓库与发布

- 仓库：https://cnb.cool/zxhhyj.com/star-ui
- 制品：https://maven.cnb.cool/zxhhyj.com/maven/-/packages/ （仓库当前没有 `maven-publish` 配置，尚未发布）
- 问题反馈：https://cnb.cool/zxhhyj.com/star-ui/-/issues
