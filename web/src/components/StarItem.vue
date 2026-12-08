<script setup lang="ts">
import { computed, onBeforeUnmount, useAttrs, watch } from 'vue'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

const props = withDefaults(defineProps<{
  title: string
  subtitle?: string
  interactive?: boolean
  selected?: boolean
  disabled?: boolean
  arrow?: boolean
  longPress?: boolean
}>(), {
  interactive: false,
  selected: undefined,
  longPress: false
})

defineOptions({ inheritAttrs: false })

const emit = defineEmits<{
  click: [event: MouseEvent]
  longpress: [event: PointerEvent | KeyboardEvent]
}>()

const attrs = useAttrs()
const interactiveRow = computed(() => props.interactive || props.longPress)
const classes = computed(() => [
  'star-item',
  interactiveRow.value ? 'star-item--interactive' : '',
  props.selected ? 'star-item--selected' : '',
  props.disabled ? 'star-item--disabled' : '',
  props.longPress ? 'star-item--long-press' : ''
])
const rowShape = { shape: StarShapes.navigationItem, clipContent: false }

function isMainAttribute(key: string) {
  return key.startsWith('aria-') || key === 'tabindex' || key === 'tabIndex' || key === 'autofocus'
}

function rootAttrs() {
  return Object.fromEntries(Object.entries(attrs).filter(([key]) => !interactiveRow.value || !isMainAttribute(key)))
}

function mainAttrs() {
  return interactiveRow.value ? Object.fromEntries(Object.entries(attrs).filter(([key]) => isMainAttribute(key))) : {}
}

function isTrailingAction(event: Event) {
  const target = event.target as Element | null
  const trailing = target?.closest?.('.star-item__trailing')
  const action = target?.closest?.('button, a[href], input, select, textarea, label, summary, [contenteditable=true], [tabindex], [role=button], [role=link], [role=checkbox], [role=switch], [role=radio], [role=menuitem], [role=slider]')
  return !!trailing && !!action && trailing.contains(action)
}

const longPressDelay = 500
const longPressMovement = 8
let press: { event: PointerEvent; timer: ReturnType<typeof setTimeout> } | undefined
let suppressPointerClick = false

function clearPress() {
  clearTimeout(press?.timer)
  press = undefined
}

function onPointerDown(event: PointerEvent) {
  if (!event.isPrimary || event.button !== 0 || isTrailingAction(event)) return
  clearPress()
  suppressPointerClick = false
  if (!props.longPress || props.disabled) return
  press = {
    event,
    timer: setTimeout(() => {
      suppressPointerClick = true
      emit('longpress', event)
    }, longPressDelay)
  }
}

function onPointerMove(event: PointerEvent) {
  if (!press || press.event.pointerId !== event.pointerId) return
  if (Math.hypot(press.event.clientX - event.clientX, press.event.clientY - event.clientY) > longPressMovement) {
    suppressPointerClick = true
    clearPress()
  }
}

function endPress(event: PointerEvent) {
  if (press?.event.pointerId === event.pointerId) clearPress()
}

function cancelPress(event: PointerEvent) {
  if (press?.event.pointerId !== event.pointerId) return
  suppressPointerClick = true
  clearPress()
}

function onClick(event: MouseEvent) {
  if (props.disabled || isTrailingAction(event)) return
  if (event.detail !== 0 && suppressPointerClick) {
    suppressPointerClick = false
    event.preventDefault()
    return
  }
  emit('click', event)
}

function onKeyDown(event: KeyboardEvent) {
  if (!props.longPress || props.disabled || event.repeat) return
  if (event.key === 'ContextMenu' || (event.shiftKey && event.key === 'F10')) {
    event.preventDefault()
    emit('longpress', event)
  }
}

function onContextMenu(event: MouseEvent) {
  if (props.longPress && !props.disabled && (press || suppressPointerClick) && !isTrailingAction(event)) event.preventDefault()
}

watch(() => props.disabled || !props.longPress, disabled => { if (disabled) clearPress() })
onBeforeUnmount(clearPress)
</script>

<template>
  <div
    v-bind="rootAttrs()"
    :class="classes"
    v-star-shape="rowShape"
    :aria-disabled="disabled || undefined"
    @click="onClick"
    @pointerdown="onPointerDown"
    @pointermove="onPointerMove"
    @pointerup="endPress"
    @pointercancel="cancelPress"
    @pointerleave="cancelPress"
    @contextmenu="onContextMenu"
  >
    <component
      :is="interactiveRow ? 'button' : 'div'"
      v-bind="mainAttrs()"
      class="star-item__main"
      :type="interactiveRow ? 'button' : undefined"
      :disabled="interactiveRow ? disabled : undefined"
      :aria-pressed="interactiveRow ? (attrs['aria-pressed'] ?? selected) : undefined"
      @keydown="onKeyDown"
    >
      <span v-if="$slots.icon" class="star-item__icon" :aria-hidden="interactiveRow || undefined">
        <slot name="icon" />
      </span>
      <span v-else-if="$slots.leading" class="star-item__leading" v-star-shape="StarShapes.iconBadge" :aria-hidden="interactiveRow || undefined">
        <slot name="leading" />
      </span>
      <span class="star-item__body">
        <span class="star-item__title"><slot name="title">{{ title }}</slot></span>
        <span v-if="subtitle || $slots.subtitle" class="star-item__subtitle">
          <slot name="subtitle">{{ subtitle }}</slot>
        </span>
      </span>
    </component>
    <span v-if="$slots.trailing" class="star-item__trailing" :inert="disabled || undefined">
      <slot name="trailing" />
    </span>
    <span v-if="arrow" class="star-item__arrow" aria-hidden="true">›</span>
  </div>
</template>
