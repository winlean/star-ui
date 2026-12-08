<script setup lang="ts">
import { computed } from 'vue'
import type { StarButtonSize, StarButtonVariant } from '../types'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

const props = withDefaults(defineProps<{
  variant?: StarButtonVariant
  size?: StarButtonSize
  disabled?: boolean
  block?: boolean
  type?: 'button' | 'submit' | 'reset'
  href?: string
}>(), {
  variant: 'primary',
  size: 'md',
  type: 'button'
})

const emit = defineEmits<{
  click: [event: MouseEvent]
}>()

const classes = computed(() => [
  'star-button',
  `star-button--${props.variant}`,
  props.size !== 'md' ? `star-button--${props.size}` : '',
  props.block ? 'star-button--block' : ''
])

function onClick(event: MouseEvent) {
  if (props.disabled) event.preventDefault()
  else emit('click', event)
}
</script>

<template>
  <a
    v-if="href"
    :href="disabled ? undefined : href"
    :class="classes"
    v-star-shape="StarShapes.button"
    :aria-disabled="disabled || undefined"
    :role="disabled ? 'link' : undefined"
    :tabindex="disabled ? -1 : undefined"
    @click="onClick"
  >
    <slot />
  </a>
  <button
    v-else
    :type="type"
    :class="classes"
    v-star-shape="StarShapes.button"
    :disabled="disabled"
    @click="onClick"
  >
    <slot />
  </button>
</template>
