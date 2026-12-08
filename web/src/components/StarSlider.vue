<script setup lang="ts">
import { computed, onBeforeUnmount, ref, useAttrs, useId, watch } from 'vue'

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

function stopTracking() {
  pointerWindow?.removeEventListener('pointerup', endDrag, true)
  pointerWindow?.removeEventListener('pointercancel', cancelDrag, true)
  pointerWindow = null
  pointerId = undefined
}

function startDrag(event: PointerEvent) {
  if (props.disabled || event.button !== 0 || pointerId !== undefined) return
  pointerId = event.pointerId
  pointerWindow = input.value?.ownerDocument.defaultView ?? null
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
  <div class="star-slider" :class="[$attrs.class, { 'star-slider--disabled': disabled }]" :style="$attrs.style">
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
    <span v-if="hint" :id="`${inputId}-hint`" class="star-slider__hint">{{ hint }}</span>
  </div>
</template>
