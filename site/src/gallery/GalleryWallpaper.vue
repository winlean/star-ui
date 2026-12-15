<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, useId } from 'vue'
import { useStarColorScheme } from '@star/ui'

const props = withDefaults(defineProps<{ index?: number; waves?: boolean; intensity?: number; preview?: boolean }>(), {
  index: 0, waves: true, intensity: .75
})
const palette = [
  ['#499aff', '#9e75ff', '#f979ad'], ['#10baac', '#52b2ff', '#9c82ff'], ['#ffb039', '#ff8088', '#9474ff']
]
const id = `wash-${useId()}`
const colors = useStarColorScheme()
const contrast = computed(() => props.preview ? 2.2 : props.intensity / .75)
const svg = ref<SVGSVGElement>()
const width = ref(0), height = ref(0)
let resize: ResizeObserver | undefined
onMounted(() => {
  const update = () => {
    width.value = svg.value!.clientWidth
    height.value = svg.value!.clientHeight
  }
  update()
  resize = new ResizeObserver(update)
  resize.observe(svg.value!)
})
onBeforeUnmount(() => resize?.disconnect())

// Draw in CSS pixels: stretching a square SVG would also stretch the gradient normal.
const curves = computed(() => Array.from({ length: 5 }, (_, i) => {
  const w = width.value, h = height.value, dy = h * i * .085
  return `M0 ${.36*h+dy}C${.34*w} ${.03*h+dy} ${.4*w} ${1.25*h-dy*.35} ${w} ${.18*h+dy}V${h}H0Z`
}))
</script>

<template>
  <svg ref="svg" class="gallery-wallpaper" width="100%" height="100%" aria-hidden="true" :fill="`url(#${id})`">
    <defs>
      <linearGradient :id="id" gradientUnits="userSpaceOnUse" x1="0" y1="55%" x2="100%" y2="30%">
        <stop v-for="(color, i) in palette[index]" :key="i" :offset="i/2" :stop-color="color" />
      </linearGradient>
    </defs>
    <rect width="100%" height="100%" :opacity="contrast * (colors.isDark ? .12 : .14)" />
    <g :opacity="waves ? 1 : 0" stroke="white" :stroke-opacity="colors.isDark ? .12 : .35" :fill-opacity="contrast * (colors.isDark ? .08 : .12)">
      <path v-for="(curve, i) in curves" :key="i" :d="curve" />
    </g>
  </svg>
</template>

<style scoped>
.gallery-wallpaper { position: absolute; inset: 0; pointer-events: none; background: var(--star-color-background); }
@media (prefers-reduced-motion: no-preference) {
  .gallery-wallpaper { transition: background-color 230ms cubic-bezier(.4,0,.2,1); }
  stop { transition: stop-color 380ms cubic-bezier(.4,0,.2,1); }
  g { transition: opacity 290ms cubic-bezier(.4,0,.2,1); }
}
@media (forced-colors: active), (prefers-reduced-transparency: reduce) {
  .gallery-wallpaper:not(.preview) { display: none; }
}
</style>
