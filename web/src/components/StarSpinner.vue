<script setup lang="ts">
import { computed } from 'vue'
import { useProgressJump } from '../progress-motion'

const props = withDefaults(defineProps<{
  value?: number
  label?: string
  size?: 'sm' | 'md'
}>(), {
  label: 'Loading',
  size: 'md'
})

const percent = computed(() => props.value === undefined ? undefined : Math.min(100, Math.max(0, props.value)))
const jump = useProgressJump(() => percent.value)
</script>

<template>
  <span
    class="star-spinner"
    :class="[`star-spinner--${size}`, { 'star-spinner--indeterminate': percent === undefined, 'star-spinner--jump': jump }]"
    role="progressbar"
    :aria-label="label"
    :aria-valuenow="percent"
    aria-valuemin="0"
    aria-valuemax="100"
  >
    <svg viewBox="0 0 40 40" aria-hidden="true">
      <circle cx="20" cy="20" r="18" pathLength="100" :stroke-dasharray="`${percent ?? 75} 100`" transform="rotate(-90 20 20)" />
    </svg>
  </span>
</template>
