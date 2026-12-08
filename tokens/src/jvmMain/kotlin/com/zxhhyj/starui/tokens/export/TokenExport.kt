package com.zxhhyj.starui.tokens.export

import com.zxhhyj.starui.tokens.StarAdaptiveLayout
import com.zxhhyj.starui.tokens.StarAdaptiveLayouts
import com.zxhhyj.starui.tokens.StarBreakpoints
import com.zxhhyj.starui.tokens.StarColor
import com.zxhhyj.starui.tokens.StarColorScheme
import com.zxhhyj.starui.tokens.StarElevation
import com.zxhhyj.starui.tokens.StarLayout
import com.zxhhyj.starui.tokens.StarOpacity
import com.zxhhyj.starui.tokens.StarPalette
import com.zxhhyj.starui.tokens.StarShapes
import com.zxhhyj.starui.tokens.StarSizes
import com.zxhhyj.starui.tokens.StarSpacing
import com.zxhhyj.starui.tokens.StarTextStyle
import com.zxhhyj.starui.tokens.StarTypography
import com.zxhhyj.starui.tokens.starDarkColorScheme
import com.zxhhyj.starui.tokens.starLightColorScheme
import java.io.File

private const val GENERATED_NOTE = "由 ./gradlew :tokens:exportWeb 生成，不要手改。"
private val fontStack = "'${StarTypography.fontFamily}', 'HarmonyOS Sans', system-ui, sans-serif"

fun main(args: Array<String>) {
    val outputDir = File(args.firstOrNull() ?: error("用法：exportWeb <输出目录> <共享资源目录>"))
    val resourcesDir = File(args.getOrNull(1) ?: error("缺少共享资源目录"))
    outputDir.mkdirs()
    val fontDir = outputDir.resolve("fonts").apply { mkdirs() }
    StarTypography.fontFaces.forEach { face ->
        resourcesDir.resolve("font/${face.fileName}").copyTo(fontDir.resolve(face.fileName), overwrite = true)
    }
    resourcesDir.resolve("files/harmonyos_sans_license.txt").copyTo(fontDir.resolve("LICENSE.txt"), overwrite = true)

    val light = starLightColorScheme()
    val dark = starDarkColorScheme()

    writeText(outputDir, "tokens.css", renderCss(light, dark))
    writeText(outputDir, "fonts.css", renderFontCss())
    writeText(outputDir, "adaptive.css", renderAdaptiveCss())
    writeText(outputDir, "tokens.tailwind.css", renderTailwindTheme(light, dark))
    writeText(outputDir, "tokens.ts", renderTypeScript(light, dark))
    writeText(outputDir, "tokens.json", renderJson(light, dark))

    println("design tokens → ${outputDir.absolutePath}")
    printSummary(light, dark)
}

private fun printSummary(light: StarColorScheme, dark: StarColorScheme) {
    println("  --star-color-primary  light=${light.primary.css}  dark=${dark.primary.css}")
    println("  --star-color-on-primary  light=${light.onPrimary.css}  dark=${dark.onPrimary.css}")
    println("  --star-color-selected-container  light=${light.selectedContainer.css}  dark=${dark.selectedContainer.css}")
    println("  --star-color-disabled-container  light=${light.disabledContainer.css}  dark=${dark.disabledContainer.css}")
    println("  --star-space-md ${px(StarSpacing.md)}   --star-text-page-title ${px(StarTypography.pageTitle.sizeSp)}")
}

// ---------------------------------------------------------------- CSS

private fun renderCss(light: StarColorScheme, dark: StarColorScheme): String = buildString {
    appendLine("/* Star UI design tokens. $GENERATED_NOTE */")
    appendLine()
    appendBlock(":root", constantSections())
    appendLine()
    appendBlock(":root", colorSection(light))
    appendLine()
    appendLine("@media (prefers-color-scheme: dark) {")
    appendBlock("  :root:not([data-theme=\"light\"])", colorSection(dark), indent = "  ")
    appendLine("}")
    appendLine()
    appendBlock("[data-theme=\"dark\"]", colorSection(dark))
}

private fun renderFontCss(): String = buildString {
    appendLine("/* HarmonyOS Sans Fonts. $GENERATED_NOTE See fonts/LICENSE.txt. */")
    StarTypography.fontFaces.forEach { face ->
        val weight = if (face.minWeight == face.maxWeight) "${face.minWeight}" else "${face.minWeight} ${face.maxWeight}"
        appendLine("@font-face {")
        appendLine("  font-family: '${StarTypography.fontFamily}';")
        appendLine("  font-style: normal;")
        appendLine("  font-weight: $weight;")
        appendLine("  font-display: swap;")
        appendLine("  src: url('./fonts/${face.fileName}') format('truetype');")
        appendLine("}")
    }
}

private fun renderAdaptiveCss(): String = buildString {
    appendLine("/* Star UI adaptive layout. $GENERATED_NOTE */")
    appendLine()
    appendBlock(":root", adaptiveSection(StarAdaptiveLayouts.compact))
    StarAdaptiveLayouts.all.drop(1).forEach { layout ->
        appendLine()
        appendLine("@media (min-width: ${px(layout.minWidth)}) {")
        appendBlock(":root", adaptiveSection(layout), indent = "  ")
        appendLine("}")
    }
    StarAdaptiveLayouts.all.forEach { layout ->
        appendLine()
        appendBlock("[data-star-width-class=\"${layout.widthClass.name.lowercase()}\"]", adaptiveSection(layout))
    }
}

private fun adaptiveSection(layout: StarAdaptiveLayout): List<Section> = listOf(
    Section("", adaptiveStyleEntries(layout).map { (name, value) -> "--star-adaptive-$name" to value }),
)

private fun adaptiveStyleEntries(layout: StarAdaptiveLayout): List<Pair<String, String>> {
    val titleStyle = StarTypography.all.entries.first { identifier(it.key) == layout.pageTitleRole }.value
    return adaptiveDimensions(layout).map { (name, value) -> name to px(value) } + listOf(
        "page-title-size" to px(titleStyle.sizeSp),
        "page-title-weight" to titleStyle.weight.toString(),
    )
}

private fun renderTailwindTheme(light: StarColorScheme, dark: StarColorScheme): String = buildString {
    appendLine("/* Star UI theme for Tailwind CSS v4. $GENERATED_NOTE */")
    appendLine("/* 在 @import \"tailwindcss\" 之后引入；深色由下面的变量覆盖接管。 */")
    appendLine()
    appendLine("@theme {")
    appendLine("  --font-sans: $fontStack;")
    colorSection(light).flatMap { it.entries }
        .forEach { (name, value) -> appendLine("  ${name.replace("--star-color-", "--color-star-")}: $value;") }
    radiusSection().forEach { (name, value) -> appendLine("  ${name.replace("--star-radius-", "--radius-star-")}: $value;") }
    spacingSection().forEach { (name, value) -> appendLine("  ${name.replace("--star-space-", "--spacing-star-")}: $value;") }
    // 控件尺寸也并进 spacing 命名空间：宽高、内边距都能直接用 w-star-badge / h-star-toolbar。
    sizeSection().forEach { (name, value) -> appendLine("  ${name.replace("--star-size-", "--spacing-star-")}: $value;") }
    typographySection().forEach { (name, value) ->
        appendLine("  ${tailwindTextVariable(name)}: $value;")
    }
    shadowSection().forEach { (name, value) -> appendLine("  $name: $value;") }
    appendLine("}")
    appendLine()
    appendBlock("[data-theme=\"dark\"]", darkColorSection())
    appendLine()
    appendLine("@media (prefers-color-scheme: dark) {")
    appendBlock("  :root:not([data-theme=\"light\"])", darkColorSection(), indent = "  ")
    appendLine("}")
}

private fun StringBuilder.appendBlock(selector: String, sections: List<Section>, indent: String = "") {
    appendLine("$indent$selector {")
    sections.forEach { section ->
        if (section.title.isNotEmpty()) appendLine("$indent  /* ${section.title} */")
        section.entries.forEach { (name, value) -> appendLine("$indent  $name: $value;") }
        if (section.title.isNotEmpty()) appendLine()
    }
    appendLine("$indent}")
}

private class Section(val title: String, val entries: List<Pair<String, String>>)

private fun constantSections(): List<Section> = listOf(
    Section("palette", paletteEntries()),
    Section("spacing", spacingSection()),
    Section("size", sizeSection()),
    Section("radius", radiusSection()),
    Section("shape styles", shapeStyleSection()),
    Section("font", listOf("--star-font-family" to fontStack)),
    Section("typography", typographySection()),
    Section("layout", layoutSection()),
    Section("breakpoint", breakpointSection()),
    Section("elevation", elevationSection()),
    Section("opacity", opacitySection()),
)

private fun paletteEntries(): List<Pair<String, String>> = listOf(
    "brand" to StarPalette.brand,
    "white" to StarPalette.white,
    "black" to StarPalette.black,
    "light-background" to StarPalette.lightBackground,
    "light-surface" to StarPalette.lightSurface,
    "light-outline" to StarPalette.lightOutline,
    "dark-background" to StarPalette.darkBackground,
    "dark-surface" to StarPalette.darkSurface,
    "dark-outline" to StarPalette.darkOutline,
    "secondary-text" to StarPalette.secondaryText,
    "disabled" to StarPalette.disabled,
    "error-light" to StarPalette.errorLight,
    "error-dark" to StarPalette.errorDark,
).map { (name, color) -> "--star-palette-$name" to color.css }

private fun colorEntries(scheme: StarColorScheme): List<Pair<String, StarColor>> = listOf(
    "primary" to scheme.primary,
    "on-primary" to scheme.onPrimary,
    "primary-container" to scheme.primaryContainer,
    "selected-container" to scheme.selectedContainer,
    "focus-ring" to scheme.focusRing,
    "background" to scheme.background,
    "on-background" to scheme.onBackground,
    "surface" to scheme.surface,
    "surface-container" to scheme.surfaceContainer,
    "outline" to scheme.outline,
    "on-surface" to scheme.onSurface,
    "on-surface-variant" to scheme.onSurfaceVariant,
    "on-surface-disabled" to scheme.onSurfaceDisabled,
    "disabled-container" to scheme.disabledContainer,
    "error" to scheme.error,
    "error-container" to scheme.errorContainer,
    "on-error" to scheme.onError,
    "scrim" to scheme.scrim,
    "toast-container" to scheme.toastContainer,
    "on-toast" to scheme.onToast,
    "on-artwork" to scheme.onArtwork,
    "on-artwork-secondary" to scheme.onArtworkSecondary,
)

private fun colorSection(scheme: StarColorScheme): List<Section> =
    listOf(Section("semantic color", colorEntries(scheme).map { (name, color) -> "--star-color-$name" to color.css }))

private fun darkColorSection(): List<Section> =
    listOf(Section("", colorEntries(starDarkColorScheme()).map { (name, color) -> "--color-star-$name" to color.css }))

private fun spacingSection(): List<Pair<String, String>> = listOf(
    "xxs" to StarSpacing.xxs,
    "xs" to StarSpacing.xs,
    "sm" to StarSpacing.sm,
    "md" to StarSpacing.md,
    "lg" to StarSpacing.lg,
    "xl" to StarSpacing.xl,
    "xxl" to StarSpacing.xxl,
    "xxxl" to StarSpacing.xxxl,
    "huge" to StarSpacing.huge,
).map { (name, value) -> "--star-space-$name" to px(value) }

private fun sizeSection(): List<Pair<String, String>> = listOf(
    "icon-small" to StarSizes.iconSmall,
    "icon" to StarSizes.icon,
    "icon-default" to StarSizes.iconDefault,
    "icon-large" to StarSizes.iconLarge,
    "back-icon" to StarSizes.backIcon,
    "action-compact" to StarSizes.actionCompact,
    "action" to StarSizes.action,
    "action-large" to StarSizes.actionLarge,
    "folder-badge" to StarSizes.folderBadge,
    "detail-badge" to StarSizes.detailBadge,
    "empty-badge" to StarSizes.emptyBadge,
    "empty-icon" to StarSizes.emptyIcon,
    "input-height" to StarSizes.inputHeight,
    "tab-min-height" to StarSizes.tabMinHeight,
    "button-min-height" to StarSizes.buttonMinHeight,
    "button-min-width" to StarSizes.buttonMinWidth,
    "icon-button" to StarSizes.iconButton,
    "progress-indicator" to StarSizes.progressIndicator,
    "progress-stroke" to StarSizes.progressStroke,
    "toolbar-compact" to StarSizes.toolbarCompact,
    "toolbar" to StarSizes.toolbar,
    "border" to StarSizes.border,
    "segment-vertical-padding" to StarSizes.segmentVerticalPadding,
    "item-vertical-padding" to StarSizes.itemVerticalPadding,
    "row-title-gap" to StarSizes.rowTitleGap,
    "row-subtitle-gap" to StarSizes.rowSubtitleGap,
    "related-gap" to StarSizes.relatedGap,
    "sidebar-item-height" to StarSizes.sidebarItemHeight,
    "sidebar-playlist-height" to StarSizes.sidebarPlaylistHeight,
    "sidebar-playlist-icon" to StarSizes.sidebarPlaylistIcon,
    "bottom-navigation-height" to StarSizes.bottomNavigationHeight,
    "rail-item-width" to StarSizes.railItemWidth,
    "rail-item-height" to StarSizes.railItemHeight,
    "brand" to StarSizes.brand,
    "navigation-icon" to StarSizes.navigationIcon,
    "rail-icon" to StarSizes.railIcon,
    "playback-control" to StarSizes.playbackControl,
    "playback-primary-control" to StarSizes.playbackPrimaryControl,
    "player-drag-handle-width" to StarSizes.playerDragHandleWidth,
    "player-drag-handle-height" to StarSizes.playerDragHandleHeight,
    "scrollbar-width" to StarSizes.scrollbarWidth,
    "scrollbar-hit-width" to StarSizes.scrollbarHitWidth,
    "scrollbar-min-thumb-height" to StarSizes.scrollbarMinThumbHeight,
    "switch-width" to StarSizes.switchWidth,
    "switch-height" to StarSizes.switchHeight,
).map { (name, value) -> "--star-size-$name" to px(value) }

private fun radiusSection(): List<Pair<String, String>> = StarShapes.presets.map { (name, shape) ->
    "--star-radius-${cssName(name)}" to px(shape.radius)
}

private fun shapeStyleSection(): List<Pair<String, String>> = StarShapes.presets.map { (name, shape) ->
    "--star-shape-${cssName(name)}-style" to shape.style.name.lowercase()
}

private fun cssName(name: String): String = name.replace(Regex("[A-Z]")) { "-${it.value.lowercase()}" }

private fun typographySection(): List<Pair<String, String>> = StarTypography.all.flatMap { (name, style) ->
    textEntries(name, style)
}

private fun textEntries(name: String, style: StarTextStyle): List<Pair<String, String>> = buildList {
    add("--star-text-$name-size" to px(style.sizeSp))
    add("--star-text-$name-weight" to style.weight.toString())
    style.lineHeight?.let { add("--star-text-$name-line-height" to number(it)) }
}

/** 阴影跟 [StarElevation] 同档，只在浮层用。 */
private fun shadowSection(): List<Pair<String, String>> = listOf(
    "--shadow-star-floating" to "0 4px 16px rgb(0 0 0 / 0.08)",
    "--shadow-star-raised" to "0 8px 32px rgb(0 0 0 / 0.10)",
)

private fun layoutSection(): List<Pair<String, String>> = listOf(
    "content-max-width" to StarLayout.contentMaxWidth,
    "gutter-compact" to StarLayout.gutterCompact,
    "gutter-medium" to StarLayout.gutterMedium,
    "gutter-expanded" to StarLayout.gutterExpanded,
    "search-max-width" to StarLayout.searchMaxWidth,
    "segments-max-width" to StarLayout.segmentsMaxWidth,
    "grid-min-compact" to StarLayout.gridMinCompact,
    "grid-min" to StarLayout.gridMin,
    "grid-gap-compact" to StarLayout.gridGapCompact,
    "grid-gap" to StarLayout.gridGap,
    "sidebar-width" to StarLayout.sidebarWidth,
    "rail-width" to StarLayout.railWidth,
    "playback-two-pane-min-width" to StarLayout.playbackTwoPaneMinWidth,
    "playback-two-pane-min-height" to StarLayout.playbackTwoPaneMinHeight,
    "panel-dismiss-velocity" to StarLayout.panelDismissVelocity,
).map { (name, value) -> "--star-layout-$name" to px(value) } +
    ("--star-layout-panel-dismiss-fraction" to number(StarLayout.panelDismissFraction))

private fun breakpointSection(): List<Pair<String, String>> = listOf(
    "medium" to StarBreakpoints.medium,
    "expanded" to StarBreakpoints.expanded,
).map { (name, value) -> "--star-breakpoint-$name" to px(value) }

private fun elevationSection(): List<Pair<String, String>> = listOf(
    "none" to StarElevation.none,
    "floating" to StarElevation.floating,
    "raised" to StarElevation.raised,
).map { (name, value) -> "--star-elevation-$name" to px(value) }

private fun opacitySection(): List<Pair<String, String>> = listOf(
    "subtle" to StarOpacity.subtle,
    "selected" to StarOpacity.selected,
    "focus" to StarOpacity.focus,
    "disabled" to StarOpacity.disabled,
    "scrim" to StarOpacity.scrim,
    "toast" to StarOpacity.toast,
).map { (name, value) -> "--star-opacity-$name" to number(value) }

private fun adaptiveDimensions(layout: StarAdaptiveLayout): List<Pair<String, Float>> = listOf(
    "min-width" to layout.minWidth,
    "navigation-width" to layout.navigationWidth,
    "navigation-height" to layout.navigationHeight,
    "gutter" to layout.gutter,
    "toolbar-height" to layout.toolbarHeight,
    "grid-min-width" to layout.gridMinWidth,
    "grid-gap" to layout.gridGap,
    "content-max-width" to layout.contentMaxWidth,
)

private fun adaptiveMetadata(layout: StarAdaptiveLayout): List<Pair<String, String>> = listOf(
    "width-class" to layout.widthClass.name.lowercase(),
    "navigation" to layout.navigation.name.lowercase(),
    "page-title-role" to layout.pageTitleRole,
)

// ---------------------------------------------------------------- TypeScript / JSON

private fun renderTypeScript(light: StarColorScheme, dark: StarColorScheme): String = buildString {
    appendLine("// Star UI design tokens. $GENERATED_NOTE")
    appendLine("// 尺寸为无量纲 dp 数值（写 CSS 时配单位或直接用 starVar）；radius 带单位，直接就是 CSS 值。")
    appendLine()
    appendLine("export const starTokens = {")
    appendLine("  fontFamily: '${StarTypography.fontFamily}',")
    appendLine("  fontFaces: [")
    StarTypography.fontFaces.forEach { face ->
        appendLine("    { fileName: '${face.fileName}', minWeight: ${face.minWeight}, maxWeight: ${face.maxWeight} },")
    }
    appendLine("  ],")
    appendLine("  palette: {")
    paletteEntries().forEach { (name, value) -> appendLine("    ${identifier(name.removePrefix("--star-palette-"))}: '$value',") }
    appendLine("  },")
    appendLine("  color: {")
    colorEntries(light).forEach { (name, color) -> appendLine("    ${identifier(name)}: '${color.css}',") }
    appendLine("  },")
    appendLine("  colorDark: {")
    colorEntries(dark).forEach { (name, color) -> appendLine("    ${identifier(name)}: '${color.css}',") }
    appendLine("  },")
    appendLine("  spacing: {")
    numericEntries(spacingSection(), "--star-space-").forEach { (name, value) -> appendLine("    $name: $value,") }
    appendLine("  },")
    appendLine("  size: {")
    numericEntries(sizeSection(), "--star-size-").forEach { (name, value) -> appendLine("    $name: $value,") }
    appendLine("  },")
    appendLine("  radius: {")
    radiusSection().forEach { (name, value) ->
        appendLine("    ${identifier(name.removePrefix("--star-radius-"))}: '$value',")
    }
    appendLine("  },")
    appendLine("  shape: {")
    StarShapes.presets.forEach { (name, shape) ->
        appendLine("    $name: { radius: ${number(shape.radius)}, style: '${shape.style.name.lowercase()}' },")
    }
    appendLine("  },")
    appendLine("  text: {")
    StarTypography.all.forEach { (name, style) ->
        val lineHeight = style.lineHeight?.let { number(it) } ?: "null"
        appendLine("    ${identifier(name)}: { size: ${number(style.sizeSp)}, weight: ${style.weight}, lineHeight: $lineHeight },")
    }
    appendLine("  },")
    appendLine("  layout: {")
    numericEntries(layoutSection(), "--star-layout-").forEach { (name, value) -> appendLine("    $name: $value,") }
    appendLine("  },")
    appendLine("  breakpoint: {")
    numericEntries(breakpointSection(), "--star-breakpoint-").forEach { (name, value) -> appendLine("    $name: $value,") }
    appendLine("  },")
    appendLine("  elevation: {")
    numericEntries(elevationSection(), "--star-elevation-").forEach { (name, value) -> appendLine("    $name: $value,") }
    appendLine("  },")
    appendLine("  opacity: {")
    numericEntries(opacitySection(), "--star-opacity-").forEach { (name, value) -> appendLine("    $name: $value,") }
    appendLine("  },")
    appendLine("} as const")
    appendLine()
    appendLine("export const starAdaptiveLayouts = {")
    StarAdaptiveLayouts.all.forEach { layout ->
        appendLine("  ${layout.widthClass.name.lowercase()}: {")
        adaptiveMetadata(layout).forEach { (name, value) -> appendLine("    ${identifier(name)}: '$value',") }
        adaptiveDimensions(layout).forEach { (name, value) -> appendLine("    ${identifier(name)}: ${number(value)},") }
        appendLine("  },")
    }
    appendLine("} as const")
    appendLine()
    appendLine("export type StarAdaptiveLayout = (typeof starAdaptiveLayouts)[keyof typeof starAdaptiveLayouts]")
    appendLine("export type StarWidthClass = StarAdaptiveLayout['widthClass']")
    appendLine("export type StarNavigationMode = StarAdaptiveLayout['navigation']")
    appendLine()
    appendLine("export function resolveStarAdaptiveLayout(width: number): StarAdaptiveLayout {")
    StarAdaptiveLayouts.all.drop(1).asReversed().forEach { layout ->
        val name = layout.widthClass.name.lowercase()
        appendLine("  if (width >= starAdaptiveLayouts.$name.minWidth) return starAdaptiveLayouts.$name")
    }
    appendLine("  return starAdaptiveLayouts.compact")
    appendLine("}")
    appendLine()
    appendLine("export const starVar = {")
    appendLine("  color: {")
    colorEntries(light).forEach { (name, _) -> appendLine("    ${identifier(name)}: 'var(--star-color-$name)',") }
    appendLine("  },")
    appendLine("  space: {")
    spacingSection().forEach { (name, _) -> appendLine("    ${identifier(name.removePrefix("--star-space-"))}: 'var($name)',") }
    appendLine("  },")
    appendLine("  size: {")
    sizeSection().forEach { (name, _) -> appendLine("    ${identifier(name.removePrefix("--star-size-"))}: 'var($name)',") }
    appendLine("  },")
    appendLine("} as const")
}

private fun numericEntries(entries: List<Pair<String, String>>, prefix: String): List<Pair<String, String>> =
    entries.map { (name, value) -> identifier(name.removePrefix(prefix)) to value.removeSuffix("px") }

private fun renderJson(light: StarColorScheme, dark: StarColorScheme): String {
    val entries = LinkedHashMap<String, String>()
    constantSections().forEach { section -> section.entries.forEach { (name, value) -> entries[name] = value } }
    StarAdaptiveLayouts.all.forEach { layout ->
        val tier = layout.widthClass.name.lowercase()
        (adaptiveMetadata(layout) + adaptiveStyleEntries(layout)).forEach { (name, value) ->
            entries["--star-adaptive-$tier-$name"] = value
        }
    }
    colorSection(light).forEach { section -> section.entries.forEach { (name, value) -> entries[name] = value } }
    colorSection(dark).forEach { section ->
        section.entries.forEach { (name, value) -> entries["$name-dark"] = value }
    }
    val body = entries.entries.joinToString(",\n") { (name, value) -> "  \"$name\": \"$value\"" }
    return "{\n$body\n}\n"
}

// ---------------------------------------------------------------- helpers

private fun writeText(directory: File, name: String, content: String) {
    File(directory, name).writeText(content)
}

/**
 * Tailwind v4 的字体级用 `--text-<name>` 命名，附属值挂在 `--text-<name>--line-height` 上，
 * 不能沿用 `-size` / `-weight` 后缀。
 */
private fun tailwindTextVariable(name: String): String = when {
    name.endsWith("-size") -> "--text-star-" + name.removePrefix("--star-text-").removeSuffix("-size")
    name.endsWith("-weight") -> "--text-star-" + name.removePrefix("--star-text-").removeSuffix("-weight") + "--font-weight"
    name.endsWith("-line-height") -> "--text-star-" + name.removePrefix("--star-text-").removeSuffix("-line-height") + "--line-height"
    else -> error("未知的字级变量名：$name")
}

private fun px(value: Float): String = "${number(value)}px"

private fun number(value: Float): String =
    if (value == value.toLong().toFloat()) value.toLong().toString() else value.toString()

/** CSS 变量名转成合法的 TS 属性名：`on-surface` → `onSurface`。 */
private fun identifier(name: String): String = buildString {
    var upperNext = false
    name.forEach { char ->
        when {
            char == '-' -> upperNext = true
            upperNext -> {
                append(char.uppercaseChar())
                upperNext = false
            }
            else -> append(char)
        }
    }
}
