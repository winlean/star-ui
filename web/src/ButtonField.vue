<script setup lang="ts">
import { ref, useId, watchPostEffect } from 'vue'
import { paintField, type Drop, type Ink } from './glass-field'
import { useStarGlassSupport } from './glass-support'

const props = defineProps<{ members: HTMLElement[] }>()
const support = useStarGlassSupport()
const id = `star-field-${useId()}`
const canvas = ref<HTMLCanvasElement>()
const image = ref<SVGFEImageElement>()

watchPostEffect(cleanup => {
  const buttons = props.members
  const first = buttons[0], parent = first.parentElement
  const face = canvas.value, lens = image.value
  if (!parent || !face || support.value === 'classic') return
  const view = first.ownerDocument.defaultView!
  const pixels = face.getContext('2d')
  const context = lens ? first.ownerDocument.createElement('canvas').getContext('2d') : null
  const sample = first.ownerDocument.createElement('canvas').getContext('2d', { willReadFrequently: true })
  if (!pixels || !sample || (lens && !context)) return
  const reduced = view.matchMedia('(prefers-reduced-motion: reduce)')
  const colors = new Map<HTMLElement, { key: string; from: Ink; to: Ink; current: Ink; start: number }>()
  const controller = new AbortController()
  let frame = 0
  let previous: { drops: Drop[]; w: number; h: number; scale: number } | undefined
  let front: ImageData | undefined, field: ImageData | undefined
  const request = () => { frame ||= view.requestAnimationFrame(draw) }
  const reset = () => {
    for (const b of buttons) b.removeAttribute('data-star-drop')
    face.hidden = true
    front = field = undefined
  }
  function readInk(el: HTMLElement, style: CSSStyleDeclaration, time: number): Ink {
    const value = style.getPropertyValue('--star-drop-ink').trim()
    const opacity = Number(style.getPropertyValue('--star-drop-alpha') || 1)
    const key = value + '/' + opacity
    let state = colors.get(el)
    if (state?.key !== key) {
      sample!.clearRect(0, 0, 1, 1)
      sample!.fillStyle = value
      sample!.fillRect(0, 0, 1, 1)
      const [r, g, b, a] = sample!.getImageData(0, 0, 1, 1).data
      const to: Ink = [r, g, b, a / 255 * Math.min(1, Math.max(0, opacity))]
      state = { key, from: state?.current ?? to, to, current: to, start: time }
      colors.set(el, state)
    }
    if (state.from !== state.to && !reduced.matches && time - state.start < 550) {
      const w = .5 - .5 * Math.cos(Math.PI * (time - state.start) / 550)
      const color = (i: number) => state!.from[i] + (state!.to[i] - state!.from[i]) * w
      state.current = [color(0), color(1), color(2), color(3)]
      request()
    } else state.current = state.to
    return state.current
  }
  function draw(time: number) {
    frame = 0
    if (!first.isConnected || buttons.length > 12) return reset()
    const rects = buttons.map(b => b.getBoundingClientRect())
    const anchor = rects[0]
    const styles = buttons.map(b => view.getComputedStyle(b))
    if (!styles[0].getPropertyValue('--star-drop-ink') || !anchor.width || !anchor.height) return reset()
    // Bound the allocation even in a virtual list or when siblings wrap far apart.
    let { left, top, right, bottom } = anchor
    for (const r of rects) {
      left = Math.min(left, r.left); top = Math.min(top, r.top)
      right = Math.max(right, r.right); bottom = Math.max(bottom, r.bottom)
    }
    left = Math.floor(left) - 22; top = Math.floor(top) - 22
    const w = Math.ceil(right) + 22 - left, h = Math.ceil(bottom) + 22 - top
    if (w * h > 220000) return reset()
    const nearby = buttons.some((b, i) => b.matches('.star-button--quiet, .star-icon-button') ||
      rects.some((r, j) => i !== j && Math.max(r.left - rects[i].right, rects[i].left - r.right,
        r.top - rects[i].bottom, rects[i].top - r.bottom) < 35))
    if (!nearby) return reset()
    const drops: Drop[] = rects.map((rect, i) => {
      const x = rect.left - left, y = rect.top - top
      const held = buttons[i].hasAttribute('data-star-held')
      const light = held ? styles[i].getPropertyValue('--star-light-at').trim().split(' ').map(parseFloat) : undefined
      return { x: x + rect.width / 2, y: y + rect.height / 2, w: rect.width / 2, h: rect.height / 2,
        ink: readInk(buttons[i], styles[i], time), held,
        lightX: x + (light?.[0] || 0), lightY: y + (light?.[1] || 0) }
    }).filter(a => a.w > 0 && a.h > 0)
    const scale = Math.min(2, view.devicePixelRatio, Math.max(1, Math.sqrt(90000 / (w * h))))
    const sx = first.offsetWidth / anchor.width, sy = first.offsetHeight / anchor.height
    // Undo the anchor's transform. Coordinates above include the actual in-flight CSS springs.
    const offsetX = (left - anchor.left) * sx - first.clientLeft
    const offsetY = (top - anchor.top) * sy - first.clientTop
    face!.style.left = `${offsetX}px`
    face!.style.top = `${offsetY}px`
    face!.style.transform = `scale(${sx},${sy})`
    // Alpha affects the reflected rim; RGB and pointer light only affect the front.
    const last = previous
    const show = !last || face!.hidden
    let geometry = !last || w !== last.w || h !== last.h || scale !== last.scale || drops.length !== last.drops.length
    let recolor = false
    if (last && !geometry) {
      for (let i = 0; i < drops.length; i++) {
        const d = drops[i], p = last.drops[i]
        if (d.x !== p.x || d.y !== p.y || d.w !== p.w || d.h !== p.h || d.ink[3] !== p.ink[3]) {
          geometry = true
          break
        }
        recolor ||= d.held !== p.held || d.lightX !== p.lightX || d.lightY !== p.lightY ||
          d.ink[0] !== p.ink[0] || d.ink[1] !== p.ink[1] || d.ink[2] !== p.ink[2]
      }
    }
    if (show || geometry || recolor) {
      previous = { drops, w, h, scale }
      const width = Math.round(w * scale), height = Math.round(h * scale)
      if (width !== face!.width || height !== face!.height || !face!.style.width) {
        face!.width = width
        face!.height = height
        face!.style.width = `${w}px`
        face!.style.height = `${h}px`
      }
      // Frosted buttons share the same painted face, without allocating a displacement map.
      if (!front || front.width !== width || front.height !== height) front = pixels!.createImageData(width, height)
      if (context && geometry && (!field || field.width !== width || field.height !== height)) {
        field = context.createImageData(width, height)
      }
      paintField(drops, front, geometry ? field : undefined, scale, 56)
      pixels!.putImageData(front, 0, 0)
      // Colour and pointer light can animate without invalidating the SVG displacement image.
      if (lens && context && field && geometry) {
        const map = context.canvas
        if (map.width !== width) map.width = width
        if (map.height !== height) map.height = height
        context.putImageData(field, 0, 0)
        lens.setAttribute('href', map.toDataURL())
      }
      if (show) {
        for (const el of buttons) el.setAttribute('data-star-drop', '')
        face!.hidden = false
      }
    }
    if (!frame && buttons.some(b => b.getAnimations().some(a => a.playState === 'running'))) request()
    // Reuse buffers during an animation, but don't pin two extra full canvases per idle group.
    if (!frame) front = field = undefined
  }
  const resize = new view.ResizeObserver(request)
  const mutations = new view.MutationObserver(request)
  for (const el of [parent, ...buttons]) {
    resize.observe(el)
    mutations.observe(el, { childList: el === parent, attributes: true, attributeFilter: ['style', 'class', 'dir', 'data-theme', 'data-star-held'] })
  }
  const theme = first.closest('[data-star-material]')
  if (theme && theme !== parent) mutations.observe(theme, { attributes: true })
  for (const type of ['transitionrun', 'transitionend', 'transitioncancel', 'animationstart', 'animationend']) {
    parent.addEventListener(type, request, { signal: controller.signal })
  }
  request()
  cleanup(() => {
    view.cancelAnimationFrame(frame)
    controller.abort()
    resize.disconnect()
    mutations.disconnect()
    reset()
  })
})
</script>

<template>
  <canvas ref="canvas" hidden aria-hidden="true" class="star-drop-layer" :style="{ backdropFilter: support === 'refractive' ? `url(#${id})` : undefined }" />
  <svg v-if="support === 'refractive'" width="0" height="0" style="position:absolute;pointer-events:none" aria-hidden="true">
    <filter :id="id" x="0" y="0" width="100%" height="100%" color-interpolation-filters="sRGB">
      <feImage ref="image" preserveAspectRatio="none" result="geometry" />
      <feDisplacementMap in="SourceGraphic" in2="geometry" xChannelSelector="R" yChannelSelector="G" scale="56" />
      <feGaussianBlur stdDeviation=".55" result="inside" />
      <feGaussianBlur in="SourceGraphic" stdDeviation="4" />
      <feDisplacementMap in2="geometry" xChannelSelector="R" yChannelSelector="G" scale="-90" result="outside" />
      <feColorMatrix in="geometry" values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 1 0 0" result="rim" />
      <feComposite in="outside" in2="rim" operator="in" />
      <feComposite in2="inside" operator="over" />
      <feComposite in2="geometry" operator="in" />
    </filter>
  </svg>
</template>
