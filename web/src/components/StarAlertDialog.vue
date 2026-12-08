<script setup lang="ts">
import { useId } from 'vue'
import StarDialog from './StarDialog.vue'
import StarButton from './StarButton.vue'

const props = withDefaults(defineProps<{
  title?: string
  message?: string
  confirmLabel?: string
  cancelLabel?: string
  confirmDisabled?: boolean
  cancelDisabled?: boolean
  showCancel?: boolean
  danger?: boolean
  closeOnConfirm?: boolean
  dismissOnBackdrop?: boolean
  dismissOnEscape?: boolean
}>(), {
  confirmLabel: 'Confirm',
  cancelLabel: 'Cancel',
  showCancel: true,
  closeOnConfirm: true,
  dismissOnBackdrop: true,
  dismissOnEscape: true
})

const model = defineModel<boolean>({ default: false })
const emit = defineEmits<{
  confirm: []
  cancel: []
  dismiss: [reason: 'escape' | 'backdrop']
  close: [returnValue: string]
}>()
const id = useId()

function confirm() {
  if (props.confirmDisabled) return
  emit('confirm')
  if (props.closeOnConfirm) model.value = false
}

function cancel() {
  if (props.cancelDisabled) return
  emit('cancel')
  model.value = false
}
</script>

<template>
  <StarDialog
    v-model="model"
    :title="title"
    role="alertdialog"
    :aria-describedby="$attrs['aria-describedby'] || (message && !$slots.default ? `${id}-message` : undefined)"
    :dismiss-on-backdrop="dismissOnBackdrop"
    :dismiss-on-escape="dismissOnEscape"
    @dismiss="emit('dismiss', $event)"
    @close="emit('close', $event)"
  >
    <template v-if="$slots.title" #title="scope"><slot name="title" v-bind="scope" /></template>
    <template v-if="$slots.default || message" #default="scope">
      <slot v-bind="scope"><p :id="`${id}-message`" class="star-alert-dialog__message">{{ message }}</p></slot>
    </template>
    <template v-if="showCancel" #negative>
      <slot name="cancel" :cancel="cancel" :disabled="cancelDisabled">
        <StarButton variant="quiet" :disabled="cancelDisabled" :autofocus="danger && !cancelDisabled" @click="cancel">{{ cancelLabel }}</StarButton>
      </slot>
    </template>
    <template #positive>
      <slot name="confirm" :confirm="confirm" :disabled="confirmDisabled">
        <StarButton :variant="danger ? 'danger' : 'primary'" :disabled="confirmDisabled" @click="confirm">{{ confirmLabel }}</StarButton>
      </slot>
    </template>
  </StarDialog>
</template>
