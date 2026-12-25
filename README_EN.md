[中文](README.md)

### star-ui

![language-kotlin](https://img.shields.io/badge/language-kotlin-orange.svg)
![language-typescript](https://img.shields.io/badge/language-typescript-orange.svg)
[![license-MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

### Introduction

`star-ui` holds the design tokens and the multi-platform implementations for Star. Colors, spacing, radii, type scale and breakpoints are defined once in `tokens/`, and both the Compose components in `compose/` and the Vue components in `web/` derive from the same artifacts, so shapes and adaptive layouts stay aligned on both sides. Star UI does not bundle, load or choose fonts; font files, loading and licensing belong to the consuming application.

### Minimum web versions

Vue 3.5.40 (3.x); Chrome, Edge and Android System WebView 143, Firefox 146, Safari, iOS / iPadOS and WKWebView 26.4. These are engine requirements, not the Android OS or a third-party iOS browser's app version. The JS and CSS builds of both packages share the [Browserslist floors](web/package.json), based on [interoperable `@scope` support](https://web-platform-dx.github.io/web-features-explorer/features/scope/).

Use Chromium 143+ for the closest match to Compose. Firefox and WebKit keep the same layout, frost, button bridges and gestures without relying on inconsistent SVG backdrop displacement ([WebKit](https://bugs.webkit.org/show_bug.cgi?id=245510), [Firefox](https://bugzilla.mozilla.org/show_bug.cgi?id=1961378)). Recognised older engines and browsers missing key features fall back to classic on a best-effort basis.

### Classic / Liquid Glass

Material is independent of colors, typography and shapes. Bind it to a setting on your existing theme. The root defaults to classic; nested themes inherit it unless explicitly overridden.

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

Cards, navigation, forms, selection controls, progress indicators and overlays follow the same switch. Read the effective material via `StarTheme.material` in Compose or `useStarMaterial()` in Vue. In Compose, standard scaffold toolbars blur the scrolling body; use [StarGlassBackdrop](compose/README_EN.md#liquid-glass) for rounded controls over artwork. After mounting, `useStarGlassSupport()` exposes the available renderer as a reactive value: `refractive`, `frosted` or `classic`. Forced colors and reduced transparency temporarily override the selection with classic styling. Both implementations share `StarGlass` tokens and take inspiration from [Liquid Glass](https://liquidglass.onemorethink.dev/docs) without requiring React.

Open the gallery at `?glass#material` and try dragging the selected segment or holding the slider. For an untinted play button use `ButtonDefaults.clearButtonColors(tint = 0f)` in Compose or `<StarButton variant="quiet" style="--star-glass-button-tint: 0">` in Vue. Increase the tint towards 1 for better contrast over busy backgrounds.

Place enabled capsule buttons under the same theme and the same `Row` or DOM parent, about 10 dp / px apart. Pull one toward another: the facing edges bulge below 6, joining below roughly 3, without merging their input or focus. Clear glass reflects nearby buttons and the background at its rim. Try the side buttons to recolour the reflection, or enable Match and reduce the gap to zero. Disabled and text buttons stay separate. Both frosted and refractive Vue controls share a bridge, reverting to individual lenses above 12 siblings or 220,000 square CSS pixels.

### Documentation

[Portal](docs/README_EN.md).

### Contributing

`Issues` and `PR` are welcome. Every issue is motivation, every pull request is support.
