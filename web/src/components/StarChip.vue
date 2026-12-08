<script setup lang="ts">
import { computed } from 'vue'
import type { StarChipVariant } from '../types'

const props = withDefaults(defineProps<{
  variant?: StarChipVariant
  selectable?: boolean
  selected?: boolean
}>(), {
  variant: 'neutral'
})

const classes = computed(() => [
  'star-chip',
  props.variant !== 'neutral' ? `star-chip--${props.variant}` : '',
  props.selectable ? 'star-chip--selectable' : '',
  props.selected ? 'star-chip--selected' : ''
])
</script>

<template>
  <button
    v-if="selectable"
    type="button"
    :class="classes"
    :aria-pressed="selected"
  >
    <slot />
  </button>
  <span v-else :class="classes">
    <slot />
  </span>
</template>
