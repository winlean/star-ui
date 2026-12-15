<script setup lang="ts">
import { ref, watch } from 'vue'
import { useStarMaterial } from '../theme'

const props = withDefaults(defineProps<{
  label?: string
  disabled?: boolean
  compact?: boolean
}>(), {
  disabled: false
})

const model = defineModel<boolean>({ default: false })
const material = useStarMaterial()
const track = ref<HTMLElement>()
const progress = ref<number>()
const crossing = ref(false)
let drag: { id: number; start: number; travel: number; from: number; x: number; time: number; velocity: number } | undefined
let suppressClick = false

// 快速点按和键盘切换也要在移动时展开。 / Keep the lens open during a tap or keyboard toggle.
watch(model, (_, __, onCleanup) => {
  if (material.value !== 'liquid-glass' || props.disabled) return
  if (!track.value?.ownerDocument?.defaultView?.matchMedia?.('(prefers-reduced-motion: no-preference)').matches) return
  crossing.value = true
  const timer = setTimeout(() => { crossing.value = false }, 165)
  onCleanup(() => {
    clearTimeout(timer)
    crossing.value = false
  })
})

function startDrag(event: PointerEvent) {
  if (drag || !event.isPrimary || event.button !== 0) return
  suppressClick = false
  const rail = track.value
  if (!rail || props.disabled || material.value !== 'liquid-glass' || !rail.contains(event.target as Node)) return
  const style = getComputedStyle(rail)
  if (!style.getPropertyValue('--star-switch-draggable')) return
  // The thumb center starts one half track height from each end, even while the lens is open.
  const travel = rail.offsetWidth - rail.offsetHeight
  if (travel <= 0) return
  rail.setPointerCapture(event.pointerId)
  drag = { id: event.pointerId, start: event.clientX, travel: style.direction === 'rtl' ? -travel : travel,
    from: Number(model.value), x: event.clientX, time: event.timeStamp, velocity: 0 }
}

function moveDrag(event: PointerEvent) {
  if (!drag || event.pointerId !== drag.id) return
  const delta = event.clientX - drag.start
  if (progress.value === undefined && Math.abs(delta) < 3) return
  if (event.clientX !== drag.x) {
    drag.velocity = (event.clientX - drag.x) * Math.sign(drag.travel) * 1000 / Math.max(8, event.timeStamp - drag.time)
    drag.x = event.clientX
    drag.time = event.timeStamp
  }
  progress.value = Math.min(1, Math.max(0, drag.from + delta / drag.travel))
}

function cancelDrag(event?: PointerEvent) {
  if (!drag || (event && event.pointerId !== drag.id)) return
  if (track.value?.hasPointerCapture(drag.id)) track.value.releasePointerCapture(drag.id)
  drag = undefined
  progress.value = undefined
}

function endDrag(event: PointerEvent) {
  if (!drag || event.pointerId !== drag.id) return
  moveDrag(event)
  if (progress.value !== undefined && !props.disabled) {
    // CompactAppSwitch has a short throw: use fling direction and a wider hysteresis band.
    const speed = event.timeStamp - drag.time < 80 ? drag.velocity : 0
    const next = !props.compact ? progress.value >= .5
      : Math.abs(speed) > 125 ? speed > 0 : drag.from ? progress.value > .3 : progress.value >= .7
    if (next !== model.value) model.value = next
    suppressClick = true
  }
  cancelDrag()
}

function toggle(event: MouseEvent) {
  // 拖动松手后浏览器仍会派发 click。 / A completed drag also generates a native click.
  if (!props.disabled && (!suppressClick || !event.detail)) model.value = !model.value
  suppressClick = false
}

watch([material, () => props.disabled, () => props.compact], () => cancelDrag())
</script>

<template>
  <button
    type="button"
    class="star-switch"
    :class="{ 'star-switch--compact': compact }"
    role="switch"
    :aria-checked="model"
    :disabled="disabled"
    :data-crossing="crossing || undefined"
    :data-dragging="progress !== undefined ? true : undefined"
    @pointerdown="startDrag"
    @pointermove="moveDrag"
    @pointerup="endDrag"
    @pointercancel="cancelDrag"
    @lostpointercapture="cancelDrag"
    @click="toggle"
  >
    <span ref="track" class="star-switch__track" :style="progress !== undefined ? { '--star-switch-progress': progress } : undefined">
      <span class="star-switch__thumb" />
    </span>
    <span v-if="label">{{ label }}</span>
  </button>
</template>
