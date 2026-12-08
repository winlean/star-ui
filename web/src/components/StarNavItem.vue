<script setup lang="ts">
import { computed } from 'vue'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

const props = withDefaults(defineProps<{
  label: string
  variant?: 'sidebar' | 'rail' | 'bottom'
  selected?: boolean
  href?: string
  disabled?: boolean
}>(), {
  variant: 'sidebar',
  selected: false
})

const emit = defineEmits<{
  click: [event: MouseEvent]
}>()

const classes = computed(() => [
  'star-nav-item',
  props.variant !== 'sidebar' ? `star-nav-item--${props.variant}` : '',
  props.selected ? 'star-nav-item--selected' : ''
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
    v-star-shape="variant === 'rail' ? StarShapes.navigationRailItem : StarShapes.navigationItem"
    :aria-current="selected ? 'page' : undefined"
    :aria-disabled="disabled || undefined"
    :role="disabled ? 'link' : undefined"
    :tabindex="disabled ? -1 : undefined"
    @click="onClick"
  >
    <slot name="icon" />
    <span>{{ label }}</span>
  </a>
  <button
    v-else
    type="button"
    :class="classes"
    v-star-shape="variant === 'rail' ? StarShapes.navigationRailItem : StarShapes.navigationItem"
    :aria-current="selected ? 'page' : undefined"
    :disabled="disabled"
    @click="onClick"
  >
    <slot name="icon" />
    <span>{{ label }}</span>
  </button>
</template>
