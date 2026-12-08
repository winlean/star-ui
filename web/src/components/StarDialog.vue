<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, useId, watch } from 'vue'
import { StarShapes, type StarShape } from '../shapes'
import { vStarShape } from '../shape-directive'

type DismissReason = 'escape' | 'backdrop'

const props = withDefaults(defineProps<{
  title?: string
  dismissOnBackdrop?: boolean
  dismissOnEscape?: boolean
  role?: 'dialog' | 'alertdialog'
  shape?: StarShape
}>(), {
  dismissOnBackdrop: true,
  dismissOnEscape: true,
  role: 'dialog'
})

const model = defineModel<boolean>({ default: false })
const emit = defineEmits<{
  dismiss: [reason: DismissReason]
  close: [returnValue: string]
}>()
const id = useId()
const dialog = ref<HTMLDialogElement>()
let opener: HTMLElement | null = null
let backdropPressed = false

function close() {
  model.value = false
}

function dismiss(reason: DismissReason) {
  emit('dismiss', reason)
  close()
}

function syncDialog() {
  const element = dialog.value
  if (!element?.isConnected) return
  if (model.value && !element.open) {
    opener = element.ownerDocument.activeElement as HTMLElement | null
    element.returnValue = ''
    element.showModal()
  } else if (!model.value && element.open) {
    element.close()
  }
}

function restoreFocus() {
  const element = dialog.value
  const active = element?.ownerDocument.activeElement
  if (element && opener?.isConnected && (!active || active === element.ownerDocument.body || element.contains(active))) {
    opener.focus()
  }
  opener = null
}

function onClose() {
  const element = dialog.value
  if (!element || element.open) return
  if (model.value) close()
  restoreFocus()
  emit('close', element.returnValue)
}

function onCancel(event: Event) {
  event.preventDefault()
  if (props.dismissOnEscape) dismiss('escape')
}

function outside(event: MouseEvent) {
  const element = dialog.value
  if (!element || event.target !== element) return false
  const rect = element.getBoundingClientRect()
  return event.clientX < rect.left || event.clientX >= rect.right || event.clientY < rect.top || event.clientY >= rect.bottom
}

function onPointerdown(event: PointerEvent) {
  backdropPressed = outside(event)
}

function onBackdropClick(event: MouseEvent) {
  const fromBackdrop = backdropPressed
  backdropPressed = false
  if (props.dismissOnBackdrop && fromBackdrop && outside(event)) dismiss('backdrop')
}

onMounted(syncDialog)
watch(model, syncDialog, { flush: 'post' })
onBeforeUnmount(() => {
  if (dialog.value?.open) dialog.value.close()
  restoreFocus()
})
</script>

<template>
  <dialog
    ref="dialog"
    class="star-dialog"
    :class="{ 'star-dialog--alert': role === 'alertdialog' }"
    :role="role"
    :aria-label="typeof $attrs['aria-label'] === 'string' ? $attrs['aria-label'] : (!title && !$slots.title && !$attrs['aria-labelledby'] ? (role === 'alertdialog' ? 'Alert' : 'Dialog') : undefined)"
    :aria-labelledby="typeof $attrs['aria-labelledby'] === 'string' ? $attrs['aria-labelledby'] : (!$attrs['aria-label'] && (title || $slots.title) ? `${id}-title` : undefined)"
    aria-modal="true"
    @cancel="onCancel"
    @close="onClose"
    @pointerdown="onPointerdown"
    @pointercancel="backdropPressed = false"
    @click="onBackdropClick"
  >
    <div class="star-dialog__surface" v-star-shape="shape ?? StarShapes.card">
      <slot name="header" :close="close" />
      <h2 v-if="title || $slots.title" :id="`${id}-title`" class="star-dialog__title"><slot name="title" :close="close">{{ title }}</slot></h2>
      <div v-if="$slots.default" class="star-dialog__body"><slot :close="close" /></div>
      <div v-if="$slots.actions || $slots.neutral || $slots.negative || $slots.positive" class="star-dialog__actions">
        <slot name="actions" :close="close">
          <div v-if="$slots.neutral" class="star-dialog__neutral"><slot name="neutral" :close="close" /></div>
          <slot name="negative" :close="close" />
          <slot name="positive" :close="close" />
        </slot>
      </div>
    </div>
  </dialog>
</template>
