[English](README_EN.md)

# star-ui

Star 的设计令牌与多端实现：`:tokens` 定义一次颜色、间距、圆角、字级与响应式断点，派生出 **Compose Multiplatform**（Android / JVM / wasmJs / OpenHarmony）与 **Vue 3**（`@star/ui`）两套组件库，原生支持经典 / 液态玻璃材质切换、连续曲率圆角（基于 [Kyant0/Shapes](https://github.com/Kyant0/Shapes)）与统一自适应布局。

## 示例

通过 `StarTheme` 的 `material` 选项统一切换主题材质（`Classic` / `LiquidGlass`）：

```kotlin
// Compose Multiplatform
StarTheme(
    colorScheme = starLightColorScheme(),
    material = if (glass) StarMaterial.LiquidGlass else StarMaterial.Classic,
) {
    Column {
        AppSearchTextField(query, { query = it }, placeholder = "Search")
        AppButton(onClick = {}, text = { Text("Continue") }, enabled = query.isNotBlank())
    }
}
```

```vue
<!-- Vue 3 (@star/ui) -->
<script setup lang="ts">
import { StarTheme, StarButton, StarShapes, vStarShape } from '@star/ui'
import '@star/ui/tokens.css'
import '@star/ui/style.css'
</script>

<template>
  <StarTheme :material="glass ? 'liquid-glass' : 'classic'">
    <StarButton variant="primary">下载</StarButton>
    <div v-star-shape="StarShapes.card">连续曲率卡片</div>
  </StarTheme>
</template>
```

## 接入

### Compose（Android / JVM / wasmJs / OpenHarmony）

快照版本从 https://winlean.github.io/maven-repo 获取，正式版本见 [Releases](https://github.com/winlean/star-ui/releases)：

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
// build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.zxhhyj:star-ui-compose:0.1.0-SNAPSHOT")
        }
    }
}
```

`star-ui-compose` 会传递引入 `star-ui-tokens`；OpenHarmony `ohosArm64` 使用 `com.zxhhyj:star-ui-compose-ohos`。

### Web（`@star/ui`）

要求 Vue `3.5.40+`（浏览器内核下限见 [web/package.json](web/package.json) 中的 `browserslist`：Chrome / Edge `143`、Firefox `146`、Safari `26.4`）。在 `.npmrc` 添加源后安装：

```ini
@star:registry=https://npm.cnb.cool/zxhhyj.com/npm/-/packages/
```

```bash
pnpm add @star/ui
```

`@star/ui` 同时导出 `@star/ui/style.css`、`@star/ui/tokens.css`、`@star/ui/adaptive.css`、`@star/ui/tokens.tailwind.css` 与 `@star/ui/tokens`（完整清单见 [web/package.json](web/package.json)）。

## 更多文档与示例

- Compose 组件、液态玻璃（`StarGlassBackdrop` / 液桥）与自适应布局指南：[compose/README.md](compose/README.md)
- Compose 全组件交互陈列源码：[ComponentGallery.kt](compose/src/commonTest/kotlin/com/zxhhyj/ui/examples/ComponentGallery.kt) / [BrowserGallery.kt](compose/src/wasmJsTest/kotlin/com/zxhhyj/ui/examples/BrowserGallery.kt)

## 许可证

基于 [MIT License](LICENSE) 开源。
