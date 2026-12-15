<script setup lang="ts">
import { computed, onBeforeUnmount, ref, useAttrs, useId, watch } from 'vue'
import { useStarMaterial } from '../theme'

defineOptions({ inheritAttrs: false })

const props = withDefaults(defineProps<{
  id?: string
  min?: number
  max?: number
  step?: number | 'any'
  label?: string
  hint?: string
  valueLabel?: string
  showValue?: boolean
  disabled?: boolean
  continuous?: boolean
}>(), {
  min: 0,
  max: 1
})

const model = defineModel<number>({ default: 0 })
const emit = defineEmits<{
  change: [value: number]
  'drag-start': [value: number]
  'drag-end': [value: number]
  'drag-cancel': [value: number]
}>()

const attrs = useAttrs()
const material = useStarMaterial()
const glass = computed(() => material.value === 'liquid-glass')
const uid = useId()
const inputId = computed(() => props.id ?? uid)
const input = ref<HTMLInputElement>()
const span = computed(() => Math.max(props.max - props.min, 0))
const stepValue = computed(() => props.step ?? (span.value > 0 ? span.value / 100 : 1))
const value = computed(() => {
  const number = Number.isFinite(model.value) ? model.value : props.min
  const clamped = Math.min(props.max, Math.max(props.min, number))
  if (stepValue.value === 'any' || stepValue.value <= 0) return clamped
  const snapped = Number((props.min + Math.round((clamped - props.min) / stepValue.value) * stepValue.value).toPrecision(15))
  return snapped > props.max ? Number((snapped - stepValue.value).toPrecision(15)) : snapped
})
const percent = computed(() => span.value > 0 ? (value.value - props.min) / span.value * 100 : 0)

function inputAttrs() {
  return Object.fromEntries(Object.entries(attrs).filter(([key]) => key !== 'class' && key !== 'style'))
}

function describedBy() {
  return [attrs['aria-describedby'], props.hint ? `${inputId.value}-hint` : undefined].filter(Boolean).join(' ') || undefined
}

function update(event: Event) {
  if (!props.disabled) model.value = (event.target as HTMLInputElement).valueAsNumber
}

function change(event: Event) {
  if (props.disabled) return
  const next = (event.target as HTMLInputElement).valueAsNumber
  model.value = next
  emit('change', next)
}

let pointerId: number | undefined
let pointerWindow: Window | null = null
const held = ref(false)
const dragging = ref(false)
const speed = ref(0)
let startX = 0
let sampleX = 0
let sampleTime = 0
let settle: number | undefined

// 只采样速度，位置和值交给原生控件。 / Sample speed only; the native range owns position and value.
function trackSpeed(event: PointerEvent) {
  if (event.pointerId !== pointerId) return
  if (Math.abs(event.clientX - startX) >= 3) dragging.value = true
  speed.value = Math.min(1, Math.abs(event.clientX - sampleX) / Math.max(8, event.timeStamp - sampleTime))
  sampleX = event.clientX
  sampleTime = event.timeStamp
  pointerWindow?.clearTimeout(settle)
  settle = pointerWindow?.setTimeout(() => { speed.value = 0 }, 65)
}

function onWindowBlur() {
  cancelDrag()
}

function stopTracking() {
  pointerWindow?.removeEventListener('pointermove', trackSpeed, true)
  pointerWindow?.removeEventListener('pointerup', endDrag, true)
  pointerWindow?.removeEventListener('pointercancel', cancelDrag, true)
  pointerWindow?.removeEventListener('blur', onWindowBlur)
  if (settle !== undefined) pointerWindow?.clearTimeout(settle)
  settle = undefined
  held.value = false
  dragging.value = false
  speed.value = 0
  pointerWindow = null
  pointerId = undefined
}

function startDrag(event: PointerEvent) {
  if (props.disabled || event.button !== 0 || pointerId !== undefined) return
  pointerId = event.pointerId
  pointerWindow = input.value?.ownerDocument?.defaultView ?? null
  if (glass.value) {
    held.value = true
    startX = sampleX = event.clientX
    sampleTime = event.timeStamp
    pointerWindow?.addEventListener('blur', onWindowBlur)
    if (pointerWindow?.matchMedia?.('(prefers-reduced-motion: no-preference)').matches) {
      pointerWindow.addEventListener('pointermove', trackSpeed, true)
    }
  }
  pointerWindow?.addEventListener('pointerup', endDrag, true)
  pointerWindow?.addEventListener('pointercancel', cancelDrag, true)
  emit('drag-start', value.value)
}

function endDrag(event: PointerEvent) {
  if (event.pointerId !== pointerId) return
  stopTracking()
  emit('drag-end', input.value?.valueAsNumber ?? value.value)
}

function cancelDrag(event?: PointerEvent) {
  if (pointerId === undefined || (event && event.pointerId !== pointerId)) return
  stopTracking()
  emit('drag-cancel', input.value?.valueAsNumber ?? value.value)
}

watch(() => props.disabled, disabled => { if (disabled) cancelDrag() })
onBeforeUnmount(stopTracking)
</script>

<template>
  <div
    class="star-slider"
    :class="[$attrs.class, { 'star-slider--disabled': disabled, 'star-slider--glass': glass, 'star-slider--continuous': continuous }]"
    :data-dragging="dragging || undefined"
    :style="[$attrs.style, glass && { '--star-slider-progress': percent / 100 }]"
  >
    <div v-if="label || $slots.label || valueLabel !== undefined || showValue || $slots.value" class="star-slider__heading">
      <label v-if="label || $slots.label" class="star-slider__label" :for="inputId"><slot name="label">{{ label }}</slot></label>
      <span v-if="valueLabel !== undefined || showValue || $slots.value" class="star-slider__value">
        <slot name="value" :value="value">{{ valueLabel ?? value }}</slot>
      </span>
    </div>
    <input
      :id="inputId"
      ref="input"
      v-bind="inputAttrs()"
      type="range"
      class="star-slider__input"
      :style="{ '--star-slider-fraction': `${percent}%` }"
      :min="min"
      :max="max"
      :step="stepValue"
      :value="value"
      :disabled="disabled"
      :aria-valuetext="typeof $attrs['aria-valuetext'] === 'string' ? $attrs['aria-valuetext'] : valueLabel"
      :aria-describedby="describedBy()"
      @input="update"
      @change="change"
      @pointerdown="startDrag"
    >
    <span
      v-if="glass && !disabled"
      class="star-slider__thumb"
      aria-hidden="true"
      :data-held="held || undefined"
      :style="{ '--star-slider-speed': speed }"
    />
    <span v-if="hint" :id="`${inputId}-hint`" class="star-slider__hint">{{ hint }}</span>
  </div>
</template>
