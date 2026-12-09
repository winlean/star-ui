[中文](README.md)

# star-ui

Design tokens and multi-platform implementations for Star.

| Module | Contents | Consumer |
|---|---|---|
| `tokens/` | Platform-neutral design tokens: color, spacing, sizing, corner radii, type scale, breakpoints, shadows, opacity | Consumed directly by every Kotlin target; exported for web |
| `compose/` | Shared Compose Multiplatform components and theme extracted from Star Music | Android, JVM, wasmJs (HarmonyOS needs a matching fork toolchain) |
| `web/` | npm package `@star/ui`: generated token artifacts + Vue components | official-website, Music Web |
| `site/` | Component and token showcase site (Vite + Vue) | Local preview |

## Generating the web tokens

```bash
./gradlew :tokens:exportWeb
```

The output goes to `web/src/generated/` (not committed):

| File | Purpose |
|---|---|
| `tokens.css` | `:root` + `[data-theme="dark"]` variables, ready for hand-written CSS |
| `fonts.css`, `fonts/` | The shared HarmonyOS Sans SC variable font, its original license and the web `@font-face` declarations |
| `adaptive.css` | Responsive variables, media queries and local size-class overrides generated from the same layout scale |
| `tokens.tailwind.css` | Tailwind v4 `@theme` block with utilities such as `bg-star-primary` |
| `tokens.ts` | Typed constants and the `starVar` reference map |
| `tokens.json` | Flat `variable name → value` map for tools and documentation |

## Components

The Compose module keeps Star Music's original `com.zxhhyj.ui.basic`, `com.zxhhyj.ui.basic.item`, `com.zxhhyj.ui.theme` and resource package names; see [Compose module](compose/README_EN.md) for details. Business logic such as the player, music data and cover artwork is not part of the UI library.

`web/src/components/` holds 39 shared Vue components, all exported from `@star/ui`, with `@star/ui/style.css` as the style entry point:

- Basics: `StarText`, `StarIcon`, `StarButton` (primary / tonal / quiet / danger / text), `StarIconButton`, `StarChip`, `StarBadge`, `StarSurface`, `StarCard`, `StarDivider`, `StarGroup`, `StarSectionTitle`
- Lists and settings: `StarItem`, `StarSwitchItem`, `StarCheckboxItem`, `StarSliderItem`, `StarStats`
- Forms and selection: `StarTextField`, `StarSearchField`, `StarPasswordField`, `StarSwitch`, `StarCheckbox`, `StarSlider`, `StarTabs`, `StarChoiceRow`
- Navigation and layout: `StarSidebar`, `StarNavItem`, `StarBottomNav`, `StarTopBar`, `StarScaffold`, `StarAdaptiveScaffold`, `StarScrollArea`, `StarSlidingPanel`
- Overlays and feedback: `StarDialog`, `StarAlertDialog`, `StarBottomSheet`, `StarToast`, `StarProgress`, `StarSpinner`, `StarContentState`

`web` and `site` are two packages of the pnpm workspace, and `site` links to `web` through `workspace:*`, so after changing a component a `pnpm --filter @star/ui build` is enough to see it in the showcase site, with no dependency reinstall.

Styles only reference token variables (`var(--star-*)`) and **do not depend on Tailwind**; Tailwind is used solely for the layout of the showcase site.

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

## Unified shapes

`tokens.StarShapes` defines both the named radii and the curve types; `StarTheme.shapes` in Compose and `StarShapes` on web use the same presets. The web side ports the original continuous-curvature algorithm of [Kyant0/Shapes](https://github.com/Kyant0/Shapes) to TypeScript instead of substituting plain `border-radius` for continuous curvature. Round pills still use circular arcs.

The Vue base components already carry their shapes; custom components can use the directive or the path API directly:

```vue
<script setup lang="ts">
import { StarShapes, vStarShape } from '@star/ui'
</script>

<template>
  <div v-star-shape="StarShapes.card">卡片形状</div>
  <div v-star-shape="StarShapes.uneven({ topStart: 16, topEnd: 16, bottomEnd: 0, bottomStart: 0 })">面板形状</div>
</template>
```

`StarShapes.path(width, height, shape, direction)` generates SVG outlines, and `vStarShape` updates the path from the real element size; browsers without the required clipping support fall back to plain rounded corners. The directive uses the CSS variable `--star-shape-border-color` for the outline color, while `--star-shape-background` and `--star-shape-shadow` support a painting mode that does not clip the content (`{ shape, clipContent: false }`).

The Apache-2.0 license of Kyant0/Shapes is retained in the [web shapes license](web/src/kyant0-shapes-LICENSE.txt) and in the Compose module.

## Unified typography

Star UI defaults to HarmonyOS Sans SC, using the unmodified 2.040 variable font shipped by OpenHarmony (the `wght` axis spans 40–900). The same original TTF lives in the Compose `commonMain/composeResources/font/` directory, and the web export task copies it byte for byte and generates the `@font-face` rules, `--star-font-family` and Tailwind's `--font-sans`. `@star/ui/style.css` already pulls the font in; pages that only use the Tailwind tokens must import `@star/ui/fonts.css` as well.

The original font file is about 20.6 MB, or about 14.9 MB with gzip -9. Browsers use `font-display: swap` and load it on actual use, with code and font cached separately. To honour the font license, the font itself is currently not subset, converted or repackaged.

This software uses the HarmonyOS Sans font. Copyright 2021 Huawei Device Co., Ltd. The font is covered by the separate [HarmonyOS Sans Fonts License Agreement](compose/src/commonMain/composeResources/files/harmonyos_sans_license.txt) and is not subject to Star UI's MIT license. Font source: [OpenHarmony official resources](https://gitee.com/openharmony/global_system_resources/raw/master/fonts/HarmonyOS_Sans_SC.ttf). Software that embeds the font must clearly declare that use and retain the full license and copyright notice; on web the license is available through `@star/ui/font-license.txt`.

## Adaptive multi-platform layout

`StarAdaptiveLayouts` in `tokens/` is the single source of rules for the Compose and Vue adaptive shells. Classification uses the width actually available to the shell (dp in Compose, CSS px in the browser), not the device type or physical pixels. Everything inside a shell shares one size class, so a sidebar taking up space never triggers a second switch.

| Width | Navigation | Page margin | Top bar |
|---|---|---:|---:|
| `<600` | Bottom navigation | 16 | 56 |
| `600 ≤ width < 960` | 84-wide icon sidebar | 24 | 64 |
| `≥960` | 248-wide full sidebar | 32 | 64 |

The maximum content width, the title font size, the minimum grid column width and the gutters all come from the same size-class configuration. The original Material window size classes keep their own compatibility semantics and are not used to classify Star adaptive navigation.

Compose uses `StarAdaptiveScaffold` and `StarNavigationEntry`; Vue uses `StarAdaptiveScaffold` and `useStarAdaptiveLayout()`. Callers only provide the navigation data, the current selection and the page content:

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

To use the rules directly, import `resolveStarAdaptiveLayout(width)` and `starAdaptiveLayouts` from `@star/ui/tokens`; the responsive CSS variables come from the generated styles imported by `@star/ui/style.css`. After changing the Kotlin tokens, run `:tokens:exportWeb` and rebuild the web library, with no need to edit Vue breakpoints or Compose layout sizes by hand.

## Showcase site

Run from the repository root:

```bash
pnpm --filter @star/ui-site dev --port 5173 --strictPort
```

It shows the tokens (semantic colors, type scale, spacing, corner radii) and interactive examples of every component, covering navigation, settings, page skeletons, dialogs, data states and a draggable panel.

```bash
pnpm --filter @star/ui test
pnpm --filter @star/ui-site typecheck
pnpm --filter @star/ui-site build
pnpm --filter @star/ui-site test
```

The tests verify the exports and server-side rendering of every component, the catalog, and the token references of the build output.

## Design constraints

- The `tokens` module **must not depend on Compose**. Doing so would drag skiko (8.6 MB) into the web side.
- Colors and sizes are defined once in `tokens`, and both compose and web derive from it instead of copying values by hand.
- Derived colors (`selectedContainer`, `disabledContainer`, `focusRing` and so on) must be computed in `tokens`, because the web side cannot run Kotlin.
- Alpha is stored as a float rather than an 8-bit integer; otherwise `0.08` would become `0.078` and the colors on the two sides would no longer be bit-for-bit identical.
- Shape tokens share radii and curve types; both Compose and Vue use the continuous-curvature math of Kyant0/Shapes, with circular arcs for round pills.
- Component styles avoid Tailwind's `@apply`, otherwise `@star/ui` would turn Tailwind into a hard dependency.
