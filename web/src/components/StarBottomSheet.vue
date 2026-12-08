<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import StarDialog from './StarDialog.vue'
import { StarShapes } from '../shapes'
import { starTokens } from '../generated/tokens'

const { radius, style } = starTokens.shape.input
const sheetShape = StarShapes.uneven({ topStart: radius, topEnd: radius, bottomEnd: 0, bottomStart: 0 }, style)

type Position = 'half' | 'expanded'
type DismissReason = 'escape' | 'backdrop' | 'drag' | 'handle'

const props = withDefaults(defineProps<{
  title?: string
  allowHalf?: boolean
  dismissOnDrag?: boolean
  dismissOnBackdrop?: boolean
  dismissOnEscape?: boolean
  expandLabel?: string
  collapseLabel?: string
  closeLabel?: string
}>(), {
  allowHalf: false,
  dismissOnDrag: true,
  dismissOnBackdrop: true,
  dismissOnEscape: true,
  expandLabel: 'Expand sheet',
  collapseLabel: 'Collapse sheet',
  closeLabel: 'Close sheet'
})

const model = defineModel<boolean>({ default: false })
const requestedPosition = defineModel<Position>('position', { default: 'half' })
const emit = defineEmits<{
  dismiss: [reason: DismissReason]
  close: [returnValue: string]
}>()
const dialog = ref<InstanceType<typeof StarDialog>>()
const hasHalfAnchor = ref(true)
const canHalf = computed(() => props.allowHalf && hasHalfAnchor.value)
const position = computed<Position>(() => canHalf.value ? requestedPosition.value : 'expanded')
const offset = ref(0)
const dragHeight = ref<number>()
const dragging = ref(false)

function element(): HTMLDialogElement | undefined {
  return dialog.value?.$el as HTMLDialogElement | undefined
}

function close() {
  model.value = false
}

function dismiss(reason: DismissReason) {
  emit('dismiss', reason)
  close()
}

function expand() {
  if (canHalf.value) requestedPosition.value = 'expanded'
}

function collapse() {
  if (canHalf.value) requestedPosition.value = 'half'
}

function stepDown(reason: 'handle' | 'drag') {
  if (canHalf.value && position.value === 'expanded') collapse()
  else if (props.dismissOnDrag) dismiss(reason)
}

function measureHalf() {
  const root = element()
  if (!props.allowHalf || !root?.open || dragging.value) return
  const body = root.querySelector<HTMLElement>('.star-dialog__body')
  const naturalHeight = root.offsetHeight + (body ? Math.max(0, body.scrollHeight - body.clientHeight) : 0)
  const viewportHeight = root.ownerDocument.defaultView?.innerHeight ?? 0
  if (viewportHeight > 0) hasHalfAnchor.value = naturalHeight > viewportHeight / 2
}

let observer: ResizeObserver | undefined
let observedWindow: Window | null = null

function stopObserving() {
  observer?.disconnect()
  observer = undefined
  observedWindow?.removeEventListener('resize', measureHalf)
  observedWindow = null
}

async function observeSheet() {
  await nextTick()
  stopObserving()
  const root = element()
  if (!model.value || !props.allowHalf || !root?.open) return
  measureHalf()
  observedWindow = root.ownerDocument.defaultView
  observedWindow?.addEventListener('resize', measureHalf)
  if (typeof ResizeObserver !== 'undefined') {
    observer = new ResizeObserver(measureHalf)
    observer.observe(root)
    const body = root.querySelector<HTMLElement>('.star-dialog__body')
    if (body) {
      observer.observe(body)
      for (const child of body.children) observer.observe(child)
    }
  }
}

interface Gesture {
  pointerId: number
  startY: number
  startTime: number
  height: number
  halfHeight: number
  startPosition: Position
  halfAvailable: boolean
  slop: number
  threshold: number
  velocity: number
}

let gesture: Gesture | undefined
let ignoreClick = false

function startDrag(event: PointerEvent) {
  const root = element()
  if (!root || event.button !== 0 || !event.isPrimary || gesture) return
  measureHalf()
  if (!props.dismissOnDrag && !canHalf.value) return
  const view = root.ownerDocument.defaultView
  if (!view) return
  const styles = view.getComputedStyle(root)
  const height = root.offsetHeight
  const token = (name: string, fallback: number) => Number.parseFloat(styles.getPropertyValue(name)) || fallback
  gesture = {
    pointerId: event.pointerId,
    startY: event.clientY,
    startTime: event.timeStamp,
    height,
    halfHeight: view.innerHeight / 2,
    startPosition: position.value,
    halfAvailable: canHalf.value,
    slop: token('--star-space-xs', 4),
    threshold: Math.min(height * token('--star-layout-panel-dismiss-fraction', 0.25), token('--star-size-toolbar-compact', 56)),
    velocity: token('--star-layout-panel-dismiss-velocity', 600)
  }
  ignoreClick = false
  const handle = event.currentTarget as HTMLButtonElement
  handle.setPointerCapture(event.pointerId)
}

function moveDrag(event: PointerEvent) {
  if (!gesture || gesture.pointerId !== event.pointerId) return
  const delta = event.clientY - gesture.startY
  if (!dragging.value && Math.abs(delta) < gesture.slop) return
  dragging.value = true
  if (delta > 0) {
    dragHeight.value = undefined
    offset.value = props.dismissOnDrag || (gesture.halfAvailable && gesture.startPosition === 'expanded') ? Math.min(delta, gesture.height) : 0
  } else {
    offset.value = 0
    dragHeight.value = gesture.halfAvailable && gesture.startPosition === 'half' ? gesture.height - delta : undefined
  }
}

function resetDrag() {
  gesture = undefined
  offset.value = 0
  dragHeight.value = undefined
  dragging.value = false
}

function endDrag(event: PointerEvent) {
  const current = gesture
  if (!current || current.pointerId !== event.pointerId) return
  const delta = event.clientY - current.startY
  const speed = Math.abs(delta) / Math.max(1, event.timeStamp - current.startTime) * 1000
  const moved = dragging.value || Math.abs(delta) >= current.slop
  const passed = Math.abs(delta) >= current.threshold || (moved && speed >= current.velocity)
  resetDrag()
  ignoreClick = moved
  if (!moved || !passed) return
  if (delta < 0 && current.halfAvailable && current.startPosition === 'half') {
    expand()
  } else if (delta > 0) {
    if (current.halfAvailable && current.startPosition === 'expanded') {
      const collapseDistance = Math.max(0, current.height - current.halfHeight)
      if (props.dismissOnDrag && delta >= collapseDistance + current.threshold) dismiss('drag')
      else collapse()
    } else if (props.dismissOnDrag) {
      dismiss('drag')
    }
  }
}

function cancelDrag(event: PointerEvent) {
  if (gesture?.pointerId !== event.pointerId) return
  ignoreClick = dragging.value
  resetDrag()
}

function activateHandle(event: MouseEvent) {
  if (ignoreClick && event.detail !== 0) {
    ignoreClick = false
    return
  }
  ignoreClick = false
  measureHalf()
  if (canHalf.value && position.value === 'half') expand()
  else stepDown('handle')
}

onMounted(() => { if (model.value) void observeSheet() })
watch(model, open => {
  if (open) void observeSheet()
  else {
    stopObserving()
    resetDrag()
    hasHalfAnchor.value = true
  }
}, { flush: 'post' })
watch(() => props.allowHalf, enabled => {
  resetDrag()
  if (enabled && model.value) void observeSheet()
  else stopObserving()
})
onBeforeUnmount(stopObserving)
</script>

<template>
  <StarDialog
    ref="dialog"
    v-model="model"
    class="star-bottom-sheet"
    :class="[`star-bottom-sheet--${position}`, { 'star-bottom-sheet--dragging': dragging }]"
    :style="{ '--star-bottom-sheet-offset': `${offset}px`, '--star-bottom-sheet-drag-height': dragHeight === undefined ? undefined : `${dragHeight}px` }"
    :title="title"
    :shape="sheetShape"
    :dismiss-on-backdrop="dismissOnBackdrop"
    :dismiss-on-escape="dismissOnEscape"
    @dismiss="emit('dismiss', $event)"
    @close="emit('close', $event)"
  >
    <template #header>
      <button
        v-if="canHalf || dismissOnDrag"
        class="star-bottom-sheet__handle"
        type="button"
        :aria-label="canHalf ? position === 'half' ? expandLabel : collapseLabel : closeLabel"
        :aria-expanded="canHalf ? position === 'expanded' : undefined"
        @pointerdown="startDrag"
        @pointermove="moveDrag"
        @pointerup="endDrag"
        @pointercancel="cancelDrag"
        @lostpointercapture="cancelDrag"
        @click="activateHandle"
        @keydown.up.prevent="expand"
        @keydown.down.prevent="stepDown('handle')"
      ><span aria-hidden="true" /></button>
      <div v-else class="star-bottom-sheet__handle star-bottom-sheet__handle--static" aria-hidden="true"><span /></div>
    </template>
    <template v-if="$slots.title" #title><slot name="title" :close="close" :position="position" :expand="expand" :collapse="collapse" /></template>
    <template v-if="$slots.default" #default><slot :close="close" :position="position" :expand="expand" :collapse="collapse" /></template>
    <template v-if="$slots.actions" #actions><slot name="actions" :close="close" :position="position" :expand="expand" :collapse="collapse" /></template>
  </StarDialog>
</template>
