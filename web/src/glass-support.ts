import { computed, inject, onBeforeUnmount, onMounted, provide, ref, type ComputedRef, type InjectionKey } from 'vue'
import { minimum } from './browser-targets'

export type StarGlassSupport = 'classic' | 'frosted' | 'refractive'
const key: InjectionKey<ComputedRef<StarGlassSupport>> = Symbol('star-ui.glass-support')

function meets(version: string, floor: string) {
  const [major, minor = 0] = version.split('.').map(Number)
  const [requiredMajor, requiredMinor = 0] = floor.split('.').map(Number)
  return major > requiredMajor || (major === requiredMajor && minor >= requiredMinor)
}

function renderer(view: Window & typeof globalThis): StarGlassSupport {
  const css = view.CSS
  if (!('CSSScopeRule' in view) || !view.ResizeObserver || !css?.supports('backdrop-filter', 'blur(1px)') ||
      !css.supports('color', 'color-mix(in oklab, black, white)') || !css.supports('selector(:has(*))')) return 'classic'

  // Known engine regressions cannot be detected by parsing a CSS declaration. In particular,
  // Safari 26.0–26.3 parses @scope but drops its input/textarea styles. Never use an iOS
  // browser's app version (CriOS, EdgiOS, FxiOS) or the frozen OS token as its engine version.
  const ua = view.navigator.userAgent
  const chrome = /\b(?:Chrome|HeadlessChrome|Chromium)\/(\d+)/.exec(ua)?.[1]
  const edge = /\bEdgA?\/(\d+)/.exec(ua)?.[1]
  if (chrome) {
    if (!meets(chrome, minimum.chrome) || (edge && !meets(edge, minimum.edge))) return 'classic'
    // WebKit and Gecko can accept url() yet ignore the entire filter chain. Only enable
    // the SVG displacement pass on Chromium; the canvas still paints the shared bridge.
    return view.SVGFEDisplacementMapElement && css.supports('backdrop-filter', 'url(#glass) blur(1px)')
      ? 'refractive' : 'frosted'
  }
  const firefox = /\bFirefox\/(\d+)/.exec(ua)?.[1]
  if (firefox && !meets(firefox, minimum.firefox)) return 'classic'
  const safari = /\bVersion\/(\d+(?:\.\d+)?).*\bSafari\//.exec(ua)?.[1]
  if (safari && !meets(safari, /iPhone|iPad|iPod/.test(ua) ? minimum.ios_saf : minimum.safari)) return 'classic'
  return 'frosted'
}

/** One live decision per theme tree, including nested themes and teleported surfaces. */
export function useStarGlassSupport(): ComputedRef<StarGlassSupport> {
  const inherited = inject(key, undefined)
  if (inherited) return inherited
  // Preserve the server's markup through hydration. Check browser-only APIs after mounting.
  const level = ref<StarGlassSupport>('refractive')
  const support = computed(() => level.value)
  provide(key, support)
  let stop: (() => void) | undefined
  onMounted(() => {
    if (typeof window === 'undefined') return
    const available = renderer(window)
    if (available === 'classic') { level.value = 'classic'; return }
    // A negated unknown media feature can discard a whole @media block. Only a positive
    // accessibility preference should suppress glass, including when it changes at runtime.
    const reduce = window.matchMedia('(forced-colors: active), (prefers-reduced-transparency: reduce)')
    const sync = () => { level.value = reduce.matches ? 'classic' : available }
    sync()
    reduce.addEventListener('change', sync)
    stop = () => reduce.removeEventListener('change', sync)
  })
  onBeforeUnmount(() => stop?.())
  return support
}
