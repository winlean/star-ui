<script setup lang="ts">
import { computed } from 'vue'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

const props = withDefaults(defineProps<{
  pad?: boolean
  interactive?: boolean
}>(), {
  pad: true
})

const classes = computed(() => [
  'star-card',
  props.pad ? 'star-card--pad' : '',
  props.interactive ? 'star-card--interactive' : ''
])
</script>

<template>
  <div :class="classes" v-star-shape="{ shape: StarShapes.card, clipContent: false }">
    <slot />
  </div>
</template>
