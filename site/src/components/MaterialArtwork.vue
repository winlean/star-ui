<script setup lang="ts">
import { onActivated, onBeforeUnmount, onDeactivated, onMounted, ref, watch } from 'vue'
import { useStarColorScheme } from '@star/ui'

const props = defineProps<{ scene: string; playing: boolean; position: number }>()
const colors = useStarColorScheme()
const artwork = ref<HTMLCanvasElement>()
let resize: ResizeObserver, motion: MediaQueryList
let intersection: IntersectionObserver | undefined
let frame = 0, phase = 0, last = 0, active = true, visible = true
let gradient: CanvasGradient | undefined
const spectrum = ['#21c9d2', '#4379ff', '#9355ff', '#ff597a', '#ffc658']

// Gradients are stationary; only the paths move when the background plays.
function brush(ctx: CanvasRenderingContext2D, w: number, h: number) {
  if (props.scene === 'grid') {
    const ink = colors.value.onSurface
    const fade = ctx.createRadialGradient(w / 2, h / 2, 0, w / 2, h / 2, Math.max(w, h) * .54)
    fade.addColorStop(0, ink)
    fade.addColorStop(.5, ink)
    fade.addColorStop(1, 'transparent')
    return fade
  }
  const linear = ctx.createLinearGradient(0, 0, w, h)
  spectrum.forEach((color, i) => linear.addColorStop(i / 4, color))
  return linear
}

// MaterialExample moves the artwork, not the controls, and keeps the spectrum endpoints pinned.
function paint(time: number) {
  frame = 0
  const canvas = artwork.value!
  const ctx = canvas.getContext('2d')
  const w = canvas.clientWidth, h = canvas.clientHeight, scale = devicePixelRatio
  if (!ctx || !w || !h || !visible || !active) return
  const width = Math.round(w * scale), height = Math.round(h * scale)
  if (canvas.width !== width || canvas.height !== height) {
    canvas.width = width
    canvas.height = height
    gradient = undefined
  }
  if (props.playing && !motion.matches) {
    if (last) phase += Math.min(100, time - last) / 1000
    last = time
    request()
  } else last = 0

  const x = w / 2, y = h / 2, dx = (props.position / 100 - .5) * w * .8 + Math.sin(phase) * 64
  ctx.setTransform(scale, 0, 0, scale, 0, 0)
  ctx.clearRect(0, 0, w, h)
  gradient ??= brush(ctx, w, h)
  ctx.strokeStyle = gradient
  ctx.globalAlpha = 1
  if (props.scene === 'grid') {
    ctx.globalAlpha = .17
    ctx.lineWidth = 1
    for (let i = -12; i <= 12; i++) {
      const u = x + i * 36 + dx % 36, v = y + (i + .32) * 36
      if ((u < -1 || u > w + 1) && (v < -1 || v > h + 1)) continue
      ctx.beginPath(); ctx.moveTo(u, 0); ctx.lineTo(u, h); ctx.moveTo(0, v); ctx.lineTo(w, v); ctx.stroke()
    }
    return
  }
  if (props.scene === 'vinyl') {
    ctx.globalAlpha = colors.value.isDark ? .76 : .86
    for (let i = 0; i < 26; i++) {
      ctx.lineWidth = i >= 9 && i <= 14 ? 5 : 2.5
      ctx.beginPath(); ctx.arc(x + dx - 61, y + 102, 46 + i * 7, 0, Math.PI * 2); ctx.stroke()
    }
  } else {
    ctx.lineWidth = 2
    for (let i = -9; i <= 9; i++) {
      const v = y + i * 6
      ctx.beginPath(); ctx.moveTo(0, v)
      ctx.bezierCurveTo(x + dx, v - h * .85, x + dx, v + h * .85, w, v)
      ctx.stroke()
    }
  }
}
function request() { if (active && visible && artwork.value) frame ||= requestAnimationFrame(paint) }
function stop() { cancelAnimationFrame(frame); frame = last = 0 }
function invalidate() { gradient = undefined; request() }
watch([() => props.scene, colors], invalidate)
watch([() => props.playing, () => props.position], request)
onMounted(() => {
  resize = new ResizeObserver(invalidate)
  resize.observe(artwork.value!)
  if (typeof IntersectionObserver !== 'undefined') {
    intersection = new IntersectionObserver(entries => {
      visible = entries[entries.length - 1].isIntersecting
      if (visible) request()
      else stop()
    })
    intersection.observe(artwork.value!)
  }
  motion = matchMedia('(prefers-reduced-motion: reduce)')
  motion.addEventListener('change', request)
  request()
})
onActivated(() => { active = true; request() })
onDeactivated(() => { active = false; stop() })
onBeforeUnmount(() => {
  active = false
  stop()
  intersection?.disconnect()
  resize.disconnect()
  motion.removeEventListener('change', request)
})
</script>

<template>
  <canvas ref="artwork" aria-hidden="true" class="absolute inset-0 h-full w-full pointer-events-none" />
</template>
