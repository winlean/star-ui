import type { ObjectDirective } from 'vue'
import { StarShapes, type StarShape } from './shapes'

export type StarShapeBinding = StarShape | Readonly<{ shape: StarShape; clipContent?: boolean }> | false | null | undefined

type BrowserWindow = Window & typeof globalThis

type SharedObserver = {
  observer: ResizeObserver
  targets: Set<HTMLElement>
  geometries: Map<string, Geometry>
}

type Geometry = {
  key: string
  path: string
  pathRtl: string
  mask: string
  maskRtl: string
}

type ShapeState = {
  shape: StarShape
  clipContent: boolean
  view: BrowserWindow
  observer?: SharedObserver
  width: number
  height: number
  geometry?: Geometry
}

type BoxStyle = Pick<CSSStyleDeclaration,
  'direction' | 'writingMode' | 'borderTopWidth' | 'borderRightWidth' | 'borderBottomWidth' | 'borderLeftWidth' |
  'paddingTop' | 'paddingRight' | 'paddingBottom' | 'paddingLeft'>

const states = new WeakMap<HTMLElement, ShapeState>()
const observers = new WeakMap<BrowserWindow, SharedObserver>()
const fallbackAttribute = 'data-star-shape-fallback'
const activeAttribute = 'data-star-shape'
const directionAttribute = 'data-star-shape-direction'
const radiusProperties = [
  '--star-shape-radius-top-start',
  '--star-shape-radius-top-end',
  '--star-shape-radius-bottom-end',
  '--star-shape-radius-bottom-start'
] as const
const pathProperties = [
  '--star-shape-path-ltr', '--star-shape-path-rtl',
  '--star-shape-mask-ltr', '--star-shape-mask-rtl',
  '--star-shape-native-border-top', '--star-shape-native-border-right',
  '--star-shape-native-border-bottom', '--star-shape-native-border-left'
] as const

function corners(shape: StarShape): readonly number[] {
  const radius = shape.radius
  return typeof radius === 'number'
    ? [radius, radius, radius, radius]
    : [radius.topStart, radius.topEnd, radius.bottomEnd, radius.bottomStart]
}

function fallbackRadius(radius: number): string {
  return `${radius === Infinity ? 100000000 : Number.isFinite(radius) ? Math.max(0, radius) : 0}px`
}

function fallbackStyle(shape: StarShape): Record<string, string> {
  const radii = corners(shape)
  return Object.fromEntries(radiusProperties.map((property, index) => [property, fallbackRadius(radii[index])]))
}

function resolveBinding(binding: StarShapeBinding): { shape: StarShape; clipContent: boolean } | undefined {
  if (!binding) return undefined
  return 'shape' in binding
    ? { shape: binding.shape, clipContent: binding.clipContent !== false }
    : { shape: binding, clipContent: true }
}

function canUseNativeShape(shape: StarShape): boolean {
  const radii = corners(shape)
  return radii.every(radius => radius === 0) ||
    (shape.style === 'circular' && radii.every(radius => radius === radii[0]))
}

function setAttribute(el: HTMLElement, name: string, value: string): void {
  if (el.getAttribute(name) !== value) el.setAttribute(name, value)
}

function setStyle(el: HTMLElement, name: string, value: string): void {
  if (el.style.getPropertyValue(name) !== value) el.style.setProperty(name, value)
}

function setFallback(el: HTMLElement, shape: StarShape): void {
  setAttribute(el, fallbackAttribute, '')
  for (const [name, value] of Object.entries(fallbackStyle(shape))) setStyle(el, name, value)
}

function clearActive(el: HTMLElement): void {
  el.removeAttribute(activeAttribute)
  el.removeAttribute(directionAttribute)
  for (const property of pathProperties) el.style.removeProperty(property)
}

function disconnect(el: HTMLElement, state: ShapeState): void {
  const shared = state.observer
  if (!shared) return
  shared.observer.unobserve(el)
  shared.targets.delete(el)
  if (shared.targets.size === 0) {
    shared.observer.disconnect()
    observers.delete(state.view)
  }
  state.observer = undefined
}

function dispose(el: HTMLElement): void {
  const state = states.get(el)
  if (state) {
    disconnect(el, state)
    states.delete(el)
  }
  if (!el.style || typeof el.removeAttribute !== 'function') return
  clearActive(el)
  el.removeAttribute(fallbackAttribute)
  for (const property of radiusProperties) el.style.removeProperty(property)
}

function strokeMask(width: number, height: number, path: string): string {
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}" preserveAspectRatio="none"><defs><clipPath id="shape"><path d="${path}"/></clipPath></defs><path d="${path}" fill="none" stroke="white" stroke-width="2" clip-path="url(#shape)"/></svg>`
  return `url("data:image/svg+xml,${encodeURIComponent(svg)}")`
}

function geometryFor(state: ShapeState): Geometry {
  const { width, height, shape } = state
  const radii = corners(shape)
  const key = `${width},${height},${shape.style},${radii.join(',')}`
  if (state.geometry?.key === key) return state.geometry
  // Equal-sized controls and reopened dialogs can share Béziers and encoded SVGs.
  // Keep only a bounded set for live targets, never element styles or screen positions.
  const cache = state.observer!.geometries
  const cached = cache.get(key)
  if (cached) return cached
  const d = StarShapes.path(width, height, shape, 'ltr')
  const path = `path("${d}")`
  const mask = strokeMask(width, height, d)
  const mirrored = radii[0] !== radii[1] || radii[2] !== radii[3]
  const rtl = mirrored ? StarShapes.path(width, height, shape, 'rtl') : d
  const geometry = {
    key,
    path,
    mask,
    pathRtl: mirrored ? `path("${rtl}")` : 'var(--star-shape-path-ltr)',
    maskRtl: mirrored ? strokeMask(width, height, rtl) : 'var(--star-shape-mask-ltr)'
  }
  if (cache.size >= 64) cache.delete(cache.keys().next().value!)
  cache.set(key, geometry)
  return geometry
}

function syncDirection(el: HTMLElement, style: BoxStyle): void {
  const rtl = style.direction === 'rtl'
  // :dir() also follows later changes to ancestor dir attributes without a DOM observer.
  if (typeof el.matches === 'function') {
    try {
      if (el.matches(':dir(rtl)') === rtl) {
        el.removeAttribute(directionAttribute)
        return
      }
    } catch {
      // Older engines need the measured CSS direction.
    }
  }
  setAttribute(el, directionAttribute, rtl ? 'rtl' : 'ltr')
}

function syncGeometry(el: HTMLElement, state: ShapeState, style: BoxStyle): void {
  if (!(state.width > 0 && state.height > 0 && Number.isFinite(state.width) && Number.isFinite(state.height))) {
    clearActive(el)
    state.geometry = undefined
    return
  }
  const geometry = state.geometry = geometryFor(state)
  setStyle(el, pathProperties[0], geometry.path)
  setStyle(el, pathProperties[1], geometry.pathRtl)
  setStyle(el, pathProperties[2], geometry.mask)
  setStyle(el, pathProperties[3], geometry.maskRtl)
  setStyle(el, pathProperties[4], style.borderTopWidth)
  setStyle(el, pathProperties[5], style.borderRightWidth)
  setStyle(el, pathProperties[6], style.borderBottomWidth)
  setStyle(el, pathProperties[7], style.borderLeftWidth)
  syncDirection(el, style)
  setAttribute(el, activeAttribute, state.clipContent ? 'clip' : 'paint')
}

function readBoxStyle(view: BrowserWindow, target: HTMLElement): BoxStyle {
  const { direction, writingMode, borderTopWidth, borderRightWidth, borderBottomWidth, borderLeftWidth,
    paddingTop, paddingRight, paddingBottom, paddingLeft } = view.getComputedStyle(target)
  return { direction, writingMode, borderTopWidth, borderRightWidth, borderBottomWidth, borderLeftWidth,
    paddingTop, paddingRight, paddingBottom, paddingLeft }
}

function measuredSize(entry: ResizeObserverEntry, style: BoxStyle): [number, number] {
  const boxes = entry.borderBoxSize as readonly ResizeObserverSize[] | ResizeObserverSize | undefined
  const box = boxes && ('inlineSize' in boxes ? boxes : boxes[0])
  if (box) {
    const vertical = /^(vertical|sideways)/.test(style.writingMode)
    return vertical ? [box.blockSize, box.inlineSize] : [box.inlineSize, box.blockSize]
  }
  const px = (value: string) => Number.parseFloat(value) || 0
  return [
    entry.contentRect.width + px(style.paddingLeft) + px(style.paddingRight) + px(style.borderLeftWidth) + px(style.borderRightWidth),
    entry.contentRect.height + px(style.paddingTop) + px(style.paddingBottom) + px(style.borderTopWidth) + px(style.borderBottomWidth)
  ]
}

function startObserving(el: HTMLElement, state: ShapeState): void {
  if (state.observer) return
  const { view } = state
  let shared = observers.get(view)
  if (!shared) {
    const targets = new Set<HTMLElement>()
    const observer = new view.ResizeObserver(entries => {
      const measured: { target: HTMLElement; current: ShapeState; style: BoxStyle }[] = []
      for (const entry of entries) {
        const target = entry.target as HTMLElement
        const current = states.get(target)
        if (!current || current.observer?.observer !== observer || !targets.has(target)) continue
        const style = readBoxStyle(view, target)
        ;[current.width, current.height] = measuredSize(entry, style)
        measured.push({ target, current, style })
      }
      for (const { target, current, style } of measured) syncGeometry(target, current, style)
    })
    shared = { observer, targets, geometries: new Map() }
    observers.set(view, shared)
  }
  shared.targets.add(el)
  state.observer = shared
  shared.observer.observe(el, { box: 'border-box' })
}

function canEnhance(view: BrowserWindow): boolean {
  if (observers.has(view)) return true
  return typeof view.ResizeObserver === 'function' && (!view.CSS || (
    view.CSS.supports('clip-path', 'path("M0 0H1V1Z")') &&
    (view.CSS.supports('mask-image', 'url("data:image/svg+xml,%3Csvg/%3E")') ||
      view.CSS.supports('-webkit-mask-image', 'url("data:image/svg+xml,%3Csvg/%3E")'))
  ))
}

function sync(el: HTMLElement, binding: StarShapeBinding): void {
  const view = el.ownerDocument?.defaultView
  if (!view || !el.style || typeof el.setAttribute !== 'function' || typeof el.style.setProperty !== 'function') return
  const resolved = resolveBinding(binding)
  if (!resolved) {
    dispose(el)
    return
  }
  setFallback(el, resolved.shape)
  if (canUseNativeShape(resolved.shape) || !canEnhance(view)) {
    const previous = states.get(el)
    if (previous) {
      disconnect(el, previous)
      states.delete(el)
      clearActive(el)
    }
    return
  }
  let state = states.get(el)
  if (!state || state.view !== view) {
    if (state) disconnect(el, state)
    state = { view, ...resolved, width: 0, height: 0 }
    states.set(el, state)
  } else {
    state.shape = resolved.shape
    state.clipContent = resolved.clipContent
  }
  startObserving(el, state)
  if (state.width > 0 && state.height > 0) syncGeometry(el, state, view.getComputedStyle(el))
}

export const vStarShape: ObjectDirective<HTMLElement, StarShapeBinding> = {
  deep: true,
  mounted(el, binding) { sync(el, binding.value) },
  updated(el, binding) { sync(el, binding.value) },
  unmounted(el) { dispose(el) },
  getSSRProps(binding) {
    const resolved = resolveBinding(binding.value)
    return resolved ? { [fallbackAttribute]: '', style: fallbackStyle(resolved.shape) } : {}
  }
}
