<script setup lang="ts">
import { computed } from 'vue'
import ButtonField from '../ButtonField.vue'
import { useGlassButton } from '../button-field'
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

const { element, members, onPress } = useGlassButton(() => props.disabled || props.variant === 'text')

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
    ref="element"
    :href="disabled ? undefined : href"
    :class="classes"
    v-star-shape="StarShapes.button"
    :aria-disabled="disabled || undefined"
    :role="disabled ? 'link' : undefined"
    :tabindex="disabled ? -1 : undefined"
    @pointerdown="onPress"
    @click="onClick"
  >
    <ButtonField v-if="members" :members="members" />
    <slot />
  </a>
  <button
    v-else
    ref="element"
    :type="type"
    :class="classes"
    v-star-shape="StarShapes.button"
    :disabled="disabled"
    @pointerdown="onPress"
    @click="onClick"
  >
    <ButtonField v-if="members" :members="members" />
    <slot />
  </button>
</template>
