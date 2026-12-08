<script setup lang="ts">
import { computed, useAttrs, useId } from 'vue'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'
import { starTokens } from '../generated/tokens'

const boxShape = StarShapes.rounded(starTokens.spacing.xs)

defineOptions({ inheritAttrs: false })

const props = withDefaults(defineProps<{
  id?: string
  label?: string
  hint?: string
  disabled?: boolean
  variant?: 'box' | 'checkmark'
}>(), {
  variant: 'box'
})

const model = defineModel<boolean>({ default: false })
const emit = defineEmits<{
  change: [checked: boolean]
}>()
const attrs = useAttrs()
const uid = useId()
const inputId = computed(() => props.id ?? uid)

function inputAttrs() {
  return Object.fromEntries(Object.entries(attrs).filter(([key]) => key !== 'class' && key !== 'style'))
}

function describedBy() {
  return [attrs['aria-describedby'], props.hint ? `${inputId.value}-hint` : undefined].filter(Boolean).join(' ') || undefined
}

function change(event: Event) {
  emit('change', (event.target as HTMLInputElement).checked)
}
</script>

<template>
  <label
    class="star-checkbox"
    :class="[$attrs.class, `star-checkbox--${variant}`, { 'star-checkbox--disabled': disabled }]"
    :style="$attrs.style"
    :for="inputId"
  >
    <input
      :id="inputId"
      v-model="model"
      v-bind="inputAttrs()"
      class="star-checkbox__input"
      type="checkbox"
      :disabled="disabled"
      :aria-labelledby="typeof $attrs['aria-labelledby'] === 'string' ? $attrs['aria-labelledby'] : (!$attrs['aria-label'] && (label || $slots.default) ? `${inputId}-label` : undefined)"
      :aria-describedby="describedBy()"
      @change="change"
    >
    <span v-if="$slots.leading" class="star-checkbox__leading"><slot name="leading" /></span>
    <span v-if="label || $slots.default || hint" class="star-checkbox__body">
      <span v-if="label || $slots.default" :id="`${inputId}-label`" class="star-checkbox__label"><slot>{{ label }}</slot></span>
      <span v-if="hint" :id="`${inputId}-hint`" class="star-checkbox__hint">{{ hint }}</span>
    </span>
    <span class="star-checkbox__mark" v-star-shape="variant === 'box' ? boxShape : false" aria-hidden="true">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <path d="m5 12 4 4L19 6" />
      </svg>
    </span>
  </label>
</template>
