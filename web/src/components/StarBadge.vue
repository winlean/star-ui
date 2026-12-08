<script setup lang="ts">
import { computed } from 'vue'
import type { StarBadgeTone } from '../types'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

const props = withDefaults(defineProps<{
  tone?: StarBadgeTone
}>(), {
  tone: 'neutral'
})

const classes = computed(() => [
  'star-badge',
  props.tone !== 'neutral' ? `star-badge--${props.tone}` : ''
])
</script>

<template>
  <span :class="classes" v-star-shape="StarShapes.segment"><slot /></span>
</template>
