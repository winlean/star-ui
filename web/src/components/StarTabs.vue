<script setup lang="ts">
import { computed, onBeforeUnmount, ref, useId, watch } from 'vue'
import { vGlassSelection } from '../glass-selection'
import { useStarMaterial } from '../theme'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

type TabValue = string | number
type TabItem = { value: TabValue; label: string; disabled?: boolean }

const props = withDefaults(defineProps<{
  items: readonly TabItem[]
  label?: string
  disabled?: boolean
  variant?: 'pill' | 'segmented'
}>(), {
  variant: 'pill',
  label: 'Tabs'
})

const model = defineModel<TabValue>()
const emit = defineEmits<{
  change: [value: TabValue]
}>()
const id = useId()
const list = ref<HTMLElement>()
const selectedItem = computed(() => props.items.find(item => !item.disabled && item.value === model.value) ?? props.items.find(item => !item.disabled))
const material = useStarMaterial()
const lens = computed(() => material.value === 'liquid-glass' && props.variant === 'segmented' && !props.disabled && !!selectedItem.value)
const index = computed(() => props.items.findIndex(item => item === selectedItem.value))
const drag = ref<number>()
const held = ref<number>()
let hold: ReturnType<typeof setTimeout> | undefined
let pointer: number | undefined
let downX = 0
let downY = 0

function position(el: HTMLElement, clientX: number) {
  const box = el.getBoundingClientRect()
  const style = el.ownerDocument.defaultView?.getComputedStyle(el)
  const inset = parseFloat(style?.paddingInlineStart ?? '') || 0
  const x = style?.direction === 'rtl' ? box.right - clientX : clientX - box.left
  const cell = (box.width - 2 * inset) / props.items.length
  return Math.max(0, Math.min(props.items.length - 1, (x - inset) / cell - .5))
}

function press(event: PointerEvent) {
  if (!lens.value || !event.isPrimary || event.button !== 0 || !(event.target as Element).closest('[role=tab]:enabled')) return
  const el = list.value
  const view = el?.ownerDocument.defaultView
  if (!el || (view && !view.getComputedStyle(el).getPropertyValue('--star-tabs-draggable'))) return
  const pressed = Math.round(position(el, event.clientX))
  if (!props.items[pressed] || props.items[pressed].disabled) return
  pointer = event.pointerId
  downX = event.clientX
  downY = event.clientY ?? 0
  // A short tap travels from the current selection. A hold lifts the lens at
  // the pressed cell instead; it must not change the model until release.
  if (pressed === index.value) held.value = pressed
  else hold = setTimeout(() => { held.value = pressed }, 110)
}
function move(event: PointerEvent) {
  const el = list.value
  if (!el || event.pointerId !== pointer) return
  if (!event.buttons) return stop()
  if (drag.value == null) {
    const dx = Math.abs(event.clientX - downX)
    const dy = Math.abs((event.clientY ?? 0) - downY)
    if (Math.hypot(dx, dy) < 4) return
    if (dy >= dx) return stop()
    clearTimeout(hold)
    el.setPointerCapture(event.pointerId)
  }
  drag.value = position(el, event.clientX)
}
function stop(event?: PointerEvent) {
  if (event && pointer !== event.pointerId) return
  if (event?.type === 'pointerleave' && drag.value != null) return
  clearTimeout(hold)
  const next = event?.type === 'pointerup' && drag.value != null && list.value
    ? props.items[Math.round(position(list.value, event.clientX))] : undefined
  pointer = undefined
  held.value = undefined
  drag.value = undefined
  if (next) select(next)
}
function transition(event: TransitionEvent) {
  if (event.propertyName === 'left' || event.propertyName === 'right' || event.propertyName === 'inset-inline-start') {
    (event.target as HTMLElement).toggleAttribute('data-star-moving', event.type === 'transitionrun')
  }
}
watch([lens, index, () => props.items], () => stop())
onBeforeUnmount(() => clearTimeout(hold))

function tabId(index: number) {
  return `${id}-tab-${index}`
}

function panelId(index: number) {
  return `${id}-panel-${index}`
}

function select(item: TabItem) {
  if (props.disabled || item.disabled || model.value === item.value) return
  model.value = item.value
  emit('change', item.value)
}

function onKeydown(event: KeyboardEvent, index: number) {
  if (props.disabled) return
  const enabled = props.items.map((item, position) => ({ item, position })).filter(({ item }) => !item.disabled)
  const current = enabled.findIndex(entry => entry.position === index)
  if (current < 0) return
  const rtl = (event.currentTarget as HTMLElement).ownerDocument.defaultView?.getComputedStyle(event.currentTarget as HTMLElement).direction === 'rtl'
  let target: number
  switch (event.key) {
    case 'ArrowRight': target = current + (rtl ? -1 : 1); break
    case 'ArrowLeft': target = current + (rtl ? 1 : -1); break
    case 'Home': target = 0; break
    case 'End': target = enabled.length - 1; break
    default: return
  }
  event.preventDefault()
  const next = enabled[(target + enabled.length) % enabled.length]
  list.value?.querySelectorAll<HTMLButtonElement>('[role="tab"]')[next.position]?.focus()
  select(next.item)
}
</script>

<template>
  <div class="star-tabs" :class="{ 'star-tabs--segmented': variant === 'segmented' }">
    <div ref="list" class="star-tabs__list" v-star-shape="variant === 'segmented' ? StarShapes.segmentTrack : false"
      v-glass-selection="variant === 'pill' && material === 'liquid-glass'"
      role="tablist" :aria-label="label" :aria-disabled="disabled || undefined"
      :class="{ 'star-tabs__list--lens': lens, 'star-tabs__list--drag': drag != null || held != null }"
      @pointerdown="press" @pointermove="move" @pointerup="stop" @pointercancel="stop" @pointerleave="stop" @lostpointercapture.self="stop"
    >
      <button
        v-for="(item, index) in items"
        :id="tabId(index)"
        :key="item.value"
        type="button"
        class="star-tabs__tab"
        :class="{ 'star-tabs__tab--pill': variant === 'pill' }"
        v-star-shape="variant === 'segmented' ? StarShapes.segment : false"
        role="tab"
        :aria-selected="selectedItem?.value === item.value"
        :aria-controls="$slots.panel ? panelId(index) : undefined"
        :tabindex="!disabled && selectedItem?.value === item.value ? 0 : -1"
        :disabled="disabled || item.disabled"
        @click="select(item)"
        @keydown="onKeydown($event, index)"
      >
        <slot name="tab" :item="item" :selected="selectedItem?.value === item.value">
          <span v-if="variant === 'pill' && material === 'liquid-glass'" class="star-tabs__label">{{ item.label }}</span>
          <template v-else>{{ item.label }}</template>
        </slot>
      </button>
      <span v-if="lens" aria-hidden="true" class="star-tabs__lens"
        @transitionrun="transition" @transitionend="transition" @transitioncancel="transition"
        :style="{ '--star-tab-count': items.length, '--star-tab-index': drag ?? held ?? index }" />
    </div>
    <template v-if="$slots.panel">
      <div
        v-for="(item, index) in items"
        :id="panelId(index)"
        :key="item.value"
        class="star-tabs__panel"
        role="tabpanel"
        :aria-labelledby="tabId(index)"
        :hidden="selectedItem?.value !== item.value"
        tabindex="0"
      >
        <slot name="panel" :item="item" :selected="selectedItem?.value === item.value" />
      </div>
    </template>
  </div>
</template>
