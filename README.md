[English](README_EN.md)

# star-ui

Star 的设计令牌与多端实现。

| 模块 | 内容 | 消费方 |
|---|---|---|
| `tokens/` | 平台中立的设计令牌：颜色、间距、尺寸、圆角、字级、断点、阴影、透明度 | Kotlin 各端直连，web 经导出 |
| `compose/` | 从 Star Music 提取的 Compose Multiplatform 通用组件与主题 | Android、JVM、wasmJs（鸿蒙需匹配的 fork 工具链） |
| `web/` | npm 包 `@star/ui`：令牌产物 + Vue 组件 | official-website、Music Web |
| `site/` | 组件与令牌陈列站（Vite + Vue） | 本地预览 |

## 生成 web 令牌

```bash
./gradlew :tokens:exportWeb
```

产物写入 `web/src/generated/`（不入库）：

| 文件 | 用途 |
|---|---|
| `tokens.css` | `:root` + `[data-theme="dark"]` 变量，手写 CSS 直接用 |
| `fonts.css`、`fonts/` | 共享 HarmonyOS Sans SC 可变字体、原始字体许可、Web `@font-face` 声明 |
| `adaptive.css` | 从同一份布局档位生成的响应式变量、媒体查询以及局部尺寸档位覆盖 |
| `tokens.tailwind.css` | Tailwind v4 `@theme` 块，带 `bg-star-primary` 一类工具类 |
| `tokens.ts` | 类型化常量与 `starVar` 引用映射 |
| `tokens.json` | 扁平的 `变量名 → 值` 映射，给工具和文档用 |

## 组件

Compose 模块保留 Star Music 原有的 `com.zxhhyj.ui.basic`、`com.zxhhyj.ui.basic.item`、`com.zxhhyj.ui.theme` 与资源包名，详见 [Compose 模块](compose/README.md)。其中播放器、音乐数据和封面资源等业务逻辑不属于 UI 库。

`web/src/components/` 下共 39 个 Vue 通用组件，统一从 `@star/ui` 导出，样式入口为 `@star/ui/style.css`：

- 基础：`StarText`、`StarIcon`、`StarButton`（primary / tonal / quiet / danger / text）、`StarIconButton`、`StarChip`、`StarBadge`、`StarSurface`、`StarCard`、`StarDivider`、`StarGroup`、`StarSectionTitle`
- 列表与设置：`StarItem`、`StarSwitchItem`、`StarCheckboxItem`、`StarSliderItem`、`StarStats`
- 表单与选择：`StarTextField`、`StarSearchField`、`StarPasswordField`、`StarSwitch`、`StarCheckbox`、`StarSlider`、`StarTabs`、`StarChoiceRow`
- 导航与布局：`StarSidebar`、`StarNavItem`、`StarBottomNav`、`StarTopBar`、`StarScaffold`、`StarAdaptiveScaffold`、`StarScrollArea`、`StarSlidingPanel`
- 弹层与反馈：`StarDialog`、`StarAlertDialog`、`StarBottomSheet`、`StarToast`、`StarProgress`、`StarSpinner`、`StarContentState`

`web` 与 `site` 是 pnpm workspace 的两个包，`site` 通过 `workspace:*` 链接到 `web`，
所以改完组件重新 `pnpm --filter @star/ui build` 就能在陈列站里看到，不用重装依赖。

样式只引用令牌变量（`var(--star-*)`），**不依赖 Tailwind**——Tailwind 只用在陈列站的布局上。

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

## 统一形状

`tokens.StarShapes` 同时定义命名半径和曲线类型；Compose 的 `StarTheme.shapes` 与 Web 的 `StarShapes` 使用相同预设。Web 将 [Kyant0/Shapes](https://github.com/Kyant0/Shapes) 的原始连续曲率算法移植为 TypeScript，而不是将普通 `border-radius` 作为连续曲率的替代。圆形胶囊仍使用圆弧。

Vue 基础组件已内置形状；自定义组件可直接使用指令或路径 API：

```vue
<script setup lang="ts">
import { StarShapes, vStarShape } from '@star/ui'
</script>

<template>
  <div v-star-shape="StarShapes.card">卡片形状</div>
  <div v-star-shape="StarShapes.uneven({ topStart: 16, topEnd: 16, bottomEnd: 0, bottomStart: 0 })">面板形状</div>
</template>
```

`StarShapes.path(width, height, shape, direction)` 可生成 SVG 轮廓，`vStarShape` 依据真实元素尺寸更新路径；传统浏览器不支持所需裁剪能力时保留普通圆角。指令使用 CSS 变量 `--star-shape-border-color` 设置轮廓色，`--star-shape-background` 和 `--star-shape-shadow` 支持不裁剪内容的绘制模式（`{ shape, clipContent: false }`）。

Kyant0/Shapes 的 Apache-2.0 许可保留在 [Web 形状许可证](web/src/kyant0-shapes-LICENSE.txt) 和 Compose 模块中。

## 统一字体

Star UI 默认采用 HarmonyOS Sans SC（鸿蒙黑体），采用 OpenHarmony 官方未修改的 2.040 可变字体（`wght` 轴 40–900）。同一原始 TTF 存放在 Compose 的 `commonMain/composeResources/font/`，Web 导出任务按字节复制它，并生成 `@font-face`、`--star-font-family` 和 Tailwind `--font-sans`。`@star/ui/style.css` 已引入字体；仅使用 Tailwind 令牌的网页需额外引入 `@star/ui/fonts.css`。

字体原始文件约 20.6 MB，gzip -9 约 14.9 MB。浏览器使用 `font-display: swap`、按实际使用加载，代码和字体分别缓存。为了遵守字体许可，当前不进行字体裁剪、格式转换或重新打包字体本身。

本软件使用 HarmonyOS Sans 字体。Copyright 2021 Huawei Device Co., Ltd. 字体采用独立的 [HarmonyOS Sans Fonts License Agreement](compose/src/commonMain/composeResources/files/harmonyos_sans_license.txt)，不适用 Star UI 的 MIT 许可。字体来源：[OpenHarmony 官方资源](https://gitee.com/openharmony/global_system_resources/raw/master/fonts/HarmonyOS_Sans_SC.ttf)。嵌入该字体的软件须显著声明字体使用并保留完整许可及版权声明；Web 可通过 `@star/ui/font-license.txt` 引用许可证。

## 多平台自适应布局

`tokens/` 的 `StarAdaptiveLayouts` 是 Compose 与 Vue 自适应外壳的唯一规则来源。判档使用外壳实际可用宽度（Compose 的 dp、浏览器的 CSS px），而非设备类型或物理像素。外壳内部共享同一个档位，不会因侧栏占用空间再次切换。

| 宽度 | 导航 | 页边距 | 顶栏 |
|---|---|---:|---:|
| `<600` | 底部导航 | 16 | 56 |
| `600 ≤ width < 960` | 84 宽图标侧栏 | 24 | 64 |
| `≥960` | 248 宽完整侧栏 | 32 | 64 |

页面最大内容宽度、标题字号、网格最小列宽与间距均由同一档位配置提供。原有 Material 窗口尺寸类仍保留独立的兼容语义，不用于 Star 自适应导航判档。

Compose 使用 `StarAdaptiveScaffold` 与 `StarNavigationEntry`；Vue 使用 `StarAdaptiveScaffold` 与 `useStarAdaptiveLayout()`。调用方只需要提供导航数据、当前选择和页面内容：

```vue
<script setup lang="ts">
import { ref } from 'vue'
import { StarAdaptiveScaffold, StarTopBar } from '@star/ui'
import '@star/ui/tokens.css'
import '@star/ui/style.css'
const selected = ref<string | number>('home')
const items = [{ id: 'home', label: '首页' }, { id: 'settings', label: '设置' }]
</script>

<template>
  <StarAdaptiveScaffold v-model="selected" :items="items" style="height: 100dvh">
    <template #icon="{ item }">{{ item.label[0] }}</template>
    <template #topBar><StarTopBar :title="items.find(item => item.id === selected)?.label" /></template>
    <template #default="{ layout }">
      当前档位：{{ layout.widthClass }}
    </template>
  </StarAdaptiveScaffold>
</template>
```

直接使用规则可从 `@star/ui/tokens` 导入 `resolveStarAdaptiveLayout(width)` 和 `starAdaptiveLayouts`；响应式 CSS 变量通过 `@star/ui/style.css` 引入的生成样式提供。修改 Kotlin 令牌后运行 `:tokens:exportWeb` 并重建 Web 库，无需手改 Vue 断点或 Compose 布局尺寸。

## 陈列站

在仓库根目录执行：

```bash
pnpm --filter @star/ui-site dev --port 5173 --strictPort
```

展示令牌（语义色、字级、间距、圆角）及全部组件的交互示例，包含导航、设置、页面骨架、对话框、数据状态和可拖动面板。

```bash
pnpm --filter @star/ui test
pnpm --filter @star/ui-site typecheck
pnpm --filter @star/ui-site build
pnpm --filter @star/ui-site test
```

测试核对全部组件的导出与服务端渲染、目录以及构建产物的令牌引用。

## 设计约束

- `tokens` 模块**不允许依赖 Compose**。一旦引入，web 侧连带被拖进 skiko（8.6 MB）。
- 颜色和尺寸只在 `tokens` 里定义一次，compose 与 web 都从它派生，不手抄。
- 派生色（`selectedContainer`、`disabledContainer`、`focusRing` 等）必须在 `tokens` 里算平——web 侧跑不了 Kotlin。
- alpha 用浮点保存而不是 8 位整数，否则 `0.08` 会变成 `0.078`，两端颜色就不再逐位相同。
- 形状令牌共享半径和曲线类型；Compose 与 Vue 均使用 Kyant0/Shapes 的连续曲率数学模型，圆形胶囊用圆弧。
- 组件样式不用 Tailwind 的 `@apply`，否则 `@star/ui` 会把 Tailwind 变成硬依赖。
