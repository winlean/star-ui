<script setup lang="ts">
import { computed, nextTick, ref, useId, watch } from 'vue'
import { starTokens } from '../generated/tokens'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

const { radius, style } = starTokens.shape.input
const panelShape = StarShapes.uneven({ topStart: radius, topEnd: radius, bottomEnd: 0, bottomStart: 0 }, style)

const props = withDefaults(defineProps<{
  label: string
  collapsedHeight?: number
  gesturesEnabled?: boolean
  collapseOnOverscroll?: boolean
}>(), {
  collapsedHeight: starTokens.size.toolbar,
  gesturesEnabled: true,
  collapseOnOverscroll: false
})

type PanelSlotProps = { expanded: boolean; toggle(): void; expand(): void; collapse(): void }
defineSlots<{
  default?(props: PanelSlotProps): unknown
  collapsed?(props: PanelSlotProps): unknown
  handle?(props: PanelSlotProps): unknown
  panel?(props: PanelSlotProps): unknown
}>()

const expanded = defineModel<boolean>({ default: false })
const slotProps = computed<PanelSlotProps>(() => ({
  expanded: expanded.value,
  toggle: () => { expanded.value = !expanded.value },
  expand: () => { expanded.value = true },
  collapse: () => { expanded.value = false }
}))
const id = useId()
const content = ref<HTMLElement>()
const panel = ref<HTMLElement>()
const header = ref<HTMLElement>()
const collapsed = ref<HTMLElement>()
const toggle = ref<HTMLButtonElement>()
const body = ref<HTMLElement>()
const dragOffset = ref<number | null>(null)
let drag: { pointerId: number; startY: number; lastY: number; lastTime: number; velocity: number; travel: number; initiallyExpanded: boolean } | null = null
let suppressClick = false
let touch: { id: number; x: number; y: number } | null = null
let overscrollDistance = 0
let lastWheelTime: number | null = null

function panelTravel() {
  return Math.max(0, (panel.value?.clientHeight ?? 0) - (header.value?.offsetHeight ?? 0))
}

function pointerDown(event: PointerEvent) {
  suppressClick = false
  if (!panel.value || !toggle.value || !event.isPrimary || event.button !== 0 || drag) return
  const travel = panelTravel()
  if (travel === 0) return
  drag = {
    pointerId: event.pointerId, startY: event.clientY, lastY: event.clientY,
    lastTime: event.timeStamp, velocity: 0, travel, initiallyExpanded: expanded.value
  }
  toggle.value.setPointerCapture(event.pointerId)
}

function pointerMove(event: PointerEvent) {
  if (drag?.pointerId !== event.pointerId) return
  const distance = event.clientY - drag.startY
  const elapsed = event.timeStamp - drag.lastTime
  if (elapsed > 0) drag.velocity = (event.clientY - drag.lastY) * 1000 / elapsed
  drag.lastY = event.clientY
  drag.lastTime = event.timeStamp
  if (Math.abs(distance) > 5) suppressClick = true
  if (suppressClick) {
    const from = drag.initiallyExpanded ? 0 : drag.travel
    dragOffset.value = Math.max(0, Math.min(drag.travel, from + distance))
  }
}

function finish(event: PointerEvent, cancelled = false) {
  if (drag?.pointerId !== event.pointerId) return
  if (!cancelled && suppressClick) {
    const distance = (event.clientY - drag.startY) * (drag.initiallyExpanded ? 1 : -1)
    const velocity = event.timeStamp - drag.lastTime > 100 ? 0 : drag.velocity * (drag.initiallyExpanded ? 1 : -1)
    if (distance > 0 && (distance >= drag.travel * starTokens.layout.panelDismissFraction || velocity >= starTokens.layout.panelDismissVelocity)) {
      expanded.value = !drag.initiallyExpanded
    }
  }
  drag = null
  dragOffset.value = null
}

function onClick(event: MouseEvent) {
  if (!suppressClick || event.detail === 0) expanded.value = !expanded.value
  suppressClick = false
}

function ignoresOverscroll(target: EventTarget | null) {
  return !!(target as Element | null)?.closest('button, a[href], input, select, textarea, summary, [contenteditable]:not([contenteditable="false"]), [role="button"], [role="link"], [role="slider"], [role="switch"], [role="checkbox"], [role="radio"], [role="tab"], [role="combobox"], [role="spinbutton"], [role="menuitem"], [role="option"], [data-star-panel-no-drag]')
}

function canScrollUp(target: EventTarget | null) {
  const view = body.value?.ownerDocument.defaultView
  for (let node = target as Element | null; node; node = node.parentElement) {
    if (node.scrollTop > 0 && /^(auto|scroll|overlay)$/.test(view?.getComputedStyle(node).overflowY ?? '')) return true
    if (node === body.value) break
  }
  return false
}

function pullDown(distance: number) {
  const travel = panelTravel()
  if (travel <= 0) return
  overscrollDistance += distance
  if (overscrollDistance >= travel * starTokens.layout.panelDismissFraction) {
    overscrollDistance = 0
    expanded.value = false
  }
}

function onWheel(event: WheelEvent) {
  if (event.defaultPrevented || event.ctrlKey || ignoresOverscroll(event.target) || event.deltaY >= 0 || Math.abs(event.deltaX) > Math.abs(event.deltaY) || canScrollUp(event.target)) {
    overscrollDistance = 0
    return
  }
  if (lastWheelTime === null || event.timeStamp - lastWheelTime > 150) overscrollDistance = 0
  lastWheelTime = event.timeStamp
  const multiplier = event.deltaMode === 1 ? 16 : event.deltaMode === 2 ? body.value!.clientHeight : 1
  if (event.cancelable) event.preventDefault()
  pullDown(-event.deltaY * multiplier)
}

function onTouchStart(event: TouchEvent) {
  touch = null
  overscrollDistance = 0
  lastWheelTime = null
  if (event.defaultPrevented || event.touches.length !== 1 || ignoresOverscroll(event.target)) return
  const point = event.touches[0]
  touch = { id: point.identifier, x: point.clientX, y: point.clientY }
}

function onTouchMove(event: TouchEvent) {
  if (!touch || event.defaultPrevented || event.touches.length !== 1) {
    onTouchEnd()
    return
  }
  const point = event.touches[0]
  if (point.identifier !== touch.id) return
  const dx = point.clientX - touch.x
  const dy = point.clientY - touch.y
  touch.x = point.clientX
  touch.y = point.clientY
  if (dy <= 0 || Math.abs(dx) > dy || canScrollUp(event.target)) {
    overscrollDistance = 0
    return
  }
  if (event.cancelable) event.preventDefault()
  pullDown(dy)
}

function onTouchEnd() {
  touch = null
  overscrollDistance = 0
}

const overscrollEnabled = computed(() => props.collapseOnOverscroll && props.gesturesEnabled && expanded.value)
const overscrollListeners = computed(() => overscrollEnabled.value ? {
  wheel: onWheel,
  touchstart: onTouchStart,
  touchmove: onTouchMove,
  touchend: onTouchEnd,
  touchcancel: onTouchEnd
} : {})

watch(overscrollEnabled, () => {
  onTouchEnd()
  lastWheelTime = null
})

watch(expanded, async (value) => {
  const document = panel.value?.ownerDocument
  const active = document?.activeElement
  const isHidden = active && (value ? content.value?.contains(active) || collapsed.value?.contains(active) : body.value?.contains(active))
  if (!isHidden) return
  if (toggle.value) {
    toggle.value.focus()
    return
  }
  await nextTick()
  if (expanded.value === value && document && (document.activeElement === document.body || document.activeElement === active)) {
    (value ? body.value : content.value)?.focus()
  }
})
</script>

<template>
  <div class="star-sliding-panel" :style="{ '--star-panel-collapsed-height': `${collapsedHeight}px` }">
    <div ref="content" class="star-sliding-panel__content" tabindex="-1" :inert="expanded">
      <slot v-bind="slotProps" />
    </div>
    <div ref="panel" class="star-sliding-panel__panel" v-star-shape="{ shape: panelShape, clipContent: false }" :class="{ 'star-sliding-panel__panel--expanded': expanded, 'star-sliding-panel__panel--dragging': dragOffset !== null }" :style="dragOffset === null ? undefined : { transform: `translateY(${dragOffset}px)` }">
      <div v-if="collapsedHeight > 0" ref="header" class="star-sliding-panel__header">
        <div v-if="$slots.collapsed" ref="collapsed" class="star-sliding-panel__collapsed" :hidden="expanded" :inert="expanded">
          <slot name="collapsed" v-bind="slotProps" />
        </div>
        <button ref="toggle" type="button" class="star-sliding-panel__toggle" :class="{ 'star-sliding-panel__toggle--draggable': gesturesEnabled, 'star-sliding-panel__toggle--compact': $slots.collapsed && !expanded }" :aria-label="label" :aria-expanded="expanded" :aria-controls="id" @click="onClick" @pointerdown="gesturesEnabled && pointerDown($event)" @pointermove="pointerMove" @pointerup="finish" @pointercancel="finish($event, true)" @lostpointercapture="finish($event, true)">
          <slot name="handle" v-bind="slotProps">
            <span class="star-sliding-panel__grip" aria-hidden="true" />
            <span v-if="!$slots.collapsed || expanded" class="star-sliding-panel__label">{{ label }}</span>
            <svg class="star-sliding-panel__chevron" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="m6 15 6-6 6 6" /></svg>
          </slot>
        </button>
      </div>
      <div :id="id" ref="body" class="star-sliding-panel__body" :class="{ 'star-sliding-panel__body--overscroll': overscrollEnabled }" tabindex="-1" :inert="!expanded" v-on="overscrollListeners">
        <slot name="panel" v-bind="slotProps" />
      </div>
    </div>
  </div>
</template>
