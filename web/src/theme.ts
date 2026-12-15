import { computed, inject, onBeforeUnmount, onMounted, provide, ref, useId } from 'vue'
import type { ComputedRef, InjectionKey } from 'vue'
import { starTokens, starVar } from './generated/tokens'
import { useStarGlassSupport } from './glass-support'

export type StarColorInput = string | {
  readonly red: number
  readonly green: number
  readonly blue: number
  readonly alpha?: number
}

export interface StarBaseColors {
  readonly primary: StarColorInput
  readonly onSurface: StarColorInput
  readonly onSurfaceVariant: StarColorInput
  readonly background: StarColorInput
  readonly surface: StarColorInput
  readonly outline: StarColorInput
  readonly onSurfaceDisabled: StarColorInput
}

export type StarColorRole = keyof typeof starTokens.color
export type StarColorScheme = Readonly<Record<StarColorRole, string>> & { readonly isDark: boolean }
export type StarThemeMode = 'light' | 'dark' | 'system'
export type StarMaterial = 'classic' | 'liquid-glass'

type Color = { red: number; green: number; blue: number; alpha: number }
type ResolvedMode = Exclude<StarThemeMode, 'system'>

const { palette, opacity } = starTokens
const f = Math.fround

function colorOf(red: number, green: number, blue: number, alpha = 1): Color {
  if (![red, green, blue].every(channel => Number.isInteger(channel) && channel >= 0 && channel <= 255) ||
      !Number.isFinite(alpha) || alpha < 0 || alpha > 1) {
    throw new RangeError('Star colors require 8-bit RGB channels and an alpha between 0 and 1')
  }
  return { red, green, blue, alpha: f(alpha) }
}

function parseColor(input: StarColorInput): Color {
  if (typeof input !== 'string') return colorOf(input.red, input.green, input.blue, input.alpha)

  const text = input.trim().toLowerCase()
  const hex = /^#([0-9a-f]{3}|[0-9a-f]{4}|[0-9a-f]{6}|[0-9a-f]{8})$/.exec(text)?.[1]
  if (hex) {
    const digits = hex.length <= 4 ? [...hex].map(digit => digit + digit).join('') : hex
    const channel = (offset: number) => Number.parseInt(digits.slice(offset, offset + 2), 16)
    return colorOf(channel(0), channel(2), channel(4), digits.length === 8 ? channel(6) / 255 : 1)
  }

  const rgb = /^rgba?\(\s*(\d+)\s+(\d+)\s+(\d+)(?:\s*\/\s*(\d+(?:\.\d+)?|\.\d+))?\s*\)$/.exec(text) ??
    /^rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)(?:\s*,\s*(\d+(?:\.\d+)?|\.\d+))?\s*\)$/.exec(text)
  if (rgb) return colorOf(Number(rgb[1]), Number(rgb[2]), Number(rgb[3]), rgb[4] === undefined ? 1 : Number(rgb[4]))
  throw new TypeError('Star colors must use concrete sRGB hex, numeric rgb()/rgba(), or RGB channels')
}

function withAlpha(color: Color, alpha: number): Color {
  return { ...color, alpha: f(alpha) }
}

// Kotlin StarColor computes intermediate values using Float, not Double.
function compositeOver(foreground: Color, background: Color): Color {
  const contribution = f(background.alpha * f(1 - foreground.alpha))
  const alpha = f(foreground.alpha + contribution)
  if (alpha === 0) return colorOf(0, 0, 0, 0)
  const blend = (front: number, behind: number) =>
    Math.min(255, Math.max(0, Math.round(f(f(f(front * foreground.alpha) + f(behind * contribution)) / alpha))))
  return colorOf(blend(foreground.red, background.red), blend(foreground.green, background.green), blend(foreground.blue, background.blue), alpha)
}

function luminance(color: Color): number {
  function linearize(channel: number) {
    const srgb = f(channel / 255)
    return srgb <= f(0.04045) ? f(srgb / f(12.92)) : f(Math.pow(f(f(srgb + f(0.055)) / f(1.055)), f(2.4)))
  }
  return f(f(f(f(0.2126) * linearize(color.red)) + f(f(0.7152) * linearize(color.green))) + f(f(0.0722) * linearize(color.blue)))
}

function contrastingContent(color: Color): string {
  const offset = f(luminance(color) + f(0.05))
  return f(f(1.05) / offset) >= f(offset / f(0.05)) ? palette.white : palette.black
}

function css(color: Color): string {
  const { red, green, blue, alpha } = color
  if (alpha >= 1) return '#' + [red, green, blue].map(channel => channel.toString(16).padStart(2, '0')).join('')
  return `rgb(${red} ${green} ${blue} / ${Math.round(f(alpha * 1000)) / 1000})`
}

export function createStarColorScheme(colors: StarBaseColors): StarColorScheme {
  const primary = parseColor(colors.primary)
  const onSurface = parseColor(colors.onSurface)
  const background = parseColor(colors.background)
  const surface = parseColor(colors.surface)
  const isDark = luminance(background) < 0.5
  const error = parseColor(isDark ? palette.errorDark : palette.errorLight)
  const black = parseColor(palette.black)

  return {
    primary: css(primary),
    onPrimary: contrastingContent(primary),
    primaryContainer: css(withAlpha(primary, opacity.subtle)),
    selectedContainer: css(withAlpha(primary, opacity.selected)),
    focusRing: css(withAlpha(primary, opacity.focus)),
    background: css(background),
    onBackground: css(onSurface),
    surface: css(surface),
    surfaceContainer: css(background),
    outline: css(parseColor(colors.outline)),
    onSurface: css(onSurface),
    onSurfaceVariant: css(parseColor(colors.onSurfaceVariant)),
    onSurfaceDisabled: css(parseColor(colors.onSurfaceDisabled)),
    disabledContainer: css(compositeOver(withAlpha(onSurface, opacity.selected), surface)),
    error: css(error),
    errorContainer: css(withAlpha(error, opacity.subtle)),
    onError: contrastingContent(error),
    scrim: css(withAlpha(black, opacity.scrim)),
    toastContainer: css(withAlpha(black, opacity.toast)),
    onToast: palette.white,
    onArtwork: palette.white,
    onArtworkSecondary: starTokens.color.onArtworkSecondary,
    isDark
  }
}

function baseColors(mode: ResolvedMode, primary: StarColorInput = palette.brand): StarBaseColors {
  const dark = mode === 'dark'
  return {
    primary,
    onSurface: dark ? palette.white : palette.black,
    onSurfaceVariant: palette.secondaryText,
    background: dark ? palette.darkBackground : palette.lightBackground,
    surface: dark ? palette.darkSurface : palette.lightSurface,
    outline: dark ? palette.darkOutline : palette.lightOutline,
    onSurfaceDisabled: palette.disabled
  }
}

export function starLightColorScheme(primary?: StarColorInput): StarColorScheme {
  return createStarColorScheme(baseColors('light', primary))
}

export function starDarkColorScheme(primary?: StarColorInput): StarColorScheme {
  return createStarColorScheme(baseColors('dark', primary))
}

export function starColorSchemeStyle(scheme: StarColorScheme): Record<`--star-color-${string}`, string> & { colorScheme: ResolvedMode } {
  const style: Record<`--star-color-${string}`, string> & { colorScheme: ResolvedMode } = {
    colorScheme: scheme.isDark ? 'dark' : 'light'
  }
  for (const role of Object.keys(starTokens.color) as StarColorRole[]) {
    const variable = starVar.color[role].slice(4, -1) as `--star-color-${string}`
    style[variable] = scheme[role]
  }
  return style
}

function useThemePreferences() {
  const system = ref<ResolvedMode>('light')
  const documentMode = ref<ResolvedMode>()
  let query: MediaQueryList | undefined
  let observer: MutationObserver | undefined

  function readSystem() {
    system.value = query?.matches ? 'dark' : 'light'
  }
  function readDocument() {
    const mode = document.documentElement.getAttribute('data-theme')
    documentMode.value = mode === 'dark' || mode === 'light' ? mode : undefined
  }

  onMounted(() => {
    if (typeof window === 'undefined') return
    query = window.matchMedia?.('(prefers-color-scheme: dark)')
    query?.addEventListener('change', readSystem)
    readSystem()
    readDocument()
    if (typeof MutationObserver !== 'undefined') {
      observer = new MutationObserver(readDocument)
      observer.observe(document.documentElement, { attributes: true, attributeFilter: ['data-theme'] })
    }
  })
  onBeforeUnmount(() => {
    query?.removeEventListener('change', readSystem)
    observer?.disconnect()
  })

  return { system, documentMode }
}

interface ThemeContext {
  base: ComputedRef<StarBaseColors>
  scheme: ComputedRef<StarColorScheme>
  material: ComputedRef<StarMaterial>
  lensId: string
  lenses: ComputedRef<Record<string, string> | undefined>
  style: ComputedRef<ReturnType<typeof starColorSchemeStyle> | undefined>
  preferences: ReturnType<typeof useThemePreferences>
}

const themeKey: InjectionKey<ThemeContext> = Symbol('star-ui.theme')

export function provideStarTheme(
  colors: () => Partial<StarBaseColors> | undefined,
  mode: () => StarThemeMode | undefined,
  requestedMaterial: () => StarMaterial | undefined
): ThemeContext {
  const parent = inject(themeKey, undefined)
  const preferences = parent?.preferences ?? useThemePreferences()
  const support = useStarGlassSupport()
  const material = computed(() => support.value === 'classic' ? 'classic' : requestedMaterial() ?? parent?.material.value ?? 'classic')
  // A teleported surface cannot inherit the CSS URLs from its theme's DOM subtree.
  // Share the nearest set of filters, including through colour-only providers.
  const lensId = `star-glass-${useId()}`
  const lenses = computed(() => {
    if (material.value !== 'liquid-glass' || support.value !== 'refractive') return undefined
    if (requestedMaterial() === undefined) return parent?.lenses.value
    return {
      '--star-glass-lens': `url(#${lensId})`,
      '--star-glass-thumb-filter': `url(#${lensId}-thumb)`,
      '--star-glass-card-filter': `url(#${lensId}-card)`
    }
  })
  const base = computed(() => {
    const requested = mode()
    const inherited = requested === undefined && parent ? parent.base.value : baseColors(
      requested === 'system' ? preferences.system.value : requested ?? preferences.documentMode.value ?? preferences.system.value
    )
    const overrides = colors()
    return {
      primary: overrides?.primary ?? inherited.primary,
      onSurface: overrides?.onSurface ?? inherited.onSurface,
      onSurfaceVariant: overrides?.onSurfaceVariant ?? inherited.onSurfaceVariant,
      background: overrides?.background ?? inherited.background,
      surface: overrides?.surface ?? inherited.surface,
      outline: overrides?.outline ?? inherited.outline,
      onSurfaceDisabled: overrides?.onSurfaceDisabled ?? inherited.onSurfaceDisabled
    }
  })
  const scheme = computed(() => createStarColorScheme(base.value))
  const style = computed(() => colors() !== undefined || mode() !== undefined || parent?.style.value !== undefined
    ? starColorSchemeStyle(scheme.value) : undefined)
  const context = { base, scheme, material, style, preferences, lensId, lenses }
  provide(themeKey, context)
  return context
}

export function useStarColorScheme(): ComputedRef<StarColorScheme> {
  const context = inject(themeKey, undefined)
  if (context) return context.scheme
  const preferences = useThemePreferences()
  return computed(() => createStarColorScheme(baseColors(preferences.documentMode.value ?? preferences.system.value)))
}

export function useStarMaterial(): ComputedRef<StarMaterial> {
  return inject(themeKey, undefined)?.material ?? computed(() => 'classic')
}

export function useScopedStarThemeStyle() {
  const context = inject(themeKey, undefined)
  return context && computed(() => context.lenses.value
    ? { ...context.style.value, ...context.lenses.value }
    : context.style.value)
}
