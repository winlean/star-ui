<script lang="ts">
// 只生成一次法线贴图，浏览器逐帧采样实时背景，不截图、不录制 DOM。
// Cache the displacement field, never the scene: the browser samples the live backdrop.
const profiles = [
  { suffix: '', width: 240, height: 100, radius: 50, strength: 42 },
  { suffix: '-thumb', width: 160, height: 100, radius: 50, strength: 22 },
  { suffix: '-card', width: 320, height: 192, radius: 23, strength: 38 },
]
let cache: string[] | undefined

function normalMap({ width, height, radius, suffix }: typeof profiles[number]): string {
  const canvas = document.createElement('canvas')
  canvas.width = width
  canvas.height = height
  const context = canvas.getContext('2d')
  if (!context) return ''
  const pixels = context.createImageData(width, height)
  for (let y = 0; y < height; y++) {
    for (let x = 0; x < width; x++) {
      const u = x + .5 - width / 2, v = y + .5 - height / 2
      // 胶囊/圆角矩形到圆角中心线的距离。两端沿弧线弯曲，平直部分也有少量轴向放大。
      const nx = Math.sign(u) * Math.max(0, Math.abs(u) - width / 2 + radius)
      const ny = Math.sign(v) * Math.max(0, Math.abs(v) - height / 2 + radius)
      const d = Math.hypot(nx, ny)
      const t = Math.min(1, Math.max(0, (d / radius - .24) / .76))
      const bend = 1 - Math.sqrt(1 - t * t)
      const dx = nx + u * .16 * t, dy = ny + v * .16 * t
      const length = Math.hypot(dx, dy) || 1
      const i = (y * width + x) * 4
      pixels.data[i] = 127.5 - 127.5 * bend * dx / length
      pixels.data[i + 1] = 127.5 - 127.5 * bend * dy / length
      // Blue masks a second, folded sample near the bevel. Keep the centre and the button profile clear.
      if (suffix) pixels.data[i + 2] = 150 * t * t
      pixels.data[i + 3] = 255
    }
  }
  context.putImageData(pixels, 0, 0)
  return canvas.toDataURL()
}
</script>

<script setup lang="ts">
import { onMounted, shallowRef } from 'vue'

defineProps<{ id: string }>()
const maps = shallowRef<string[]>([])
onMounted(() => {
  if (typeof document !== 'undefined') maps.value = cache ??= profiles.map(normalMap)
})
</script>

<template>
  <svg width="0" height="0" aria-hidden="true" style="position:absolute;pointer-events:none">
    <filter v-for="(profile, i) in profiles" :id="id + profile.suffix" :key="profile.suffix" x="0" y="0" width="100%" height="100%" color-interpolation-filters="sRGB">
      <feImage :href="maps[i]" preserveAspectRatio="none" result="lens" />
      <feDisplacementMap in="SourceGraphic" in2="lens" xChannelSelector="R" yChannelSelector="G" :scale="maps[i] ? profile.strength : 0" result="face" />
      <template v-if="profile.suffix && maps[i]">
        <feDisplacementMap in="SourceGraphic" in2="lens" xChannelSelector="R" yChannelSelector="G" :scale="profile.strength * 2" result="reflection" />
        <feColorMatrix in="lens" values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 1 0 0" result="rim" />
        <feComposite in="reflection" in2="rim" operator="in" />
        <feComposite in2="face" operator="over" />
      </template>
      <!-- Chromium 位移采样采用最近邻。半像素混合抑制细线锯齿，控件文字不参与滤镜。 -->
      <feGaussianBlur stdDeviation="0.55" />
    </filter>
  </svg>
</template>
