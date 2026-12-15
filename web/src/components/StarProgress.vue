<script setup lang="ts">
import { computed } from 'vue'
import { useProgressJump } from '../progress-motion'

const props = withDefaults(defineProps<{
  value?: number
  label?: string
  indeterminate?: boolean
}>(), {
  value: 0,
  label: 'Progress'
})

const percent = computed(() => Math.min(100, Math.max(0, props.value)))
const jump = useProgressJump(() => props.indeterminate ? undefined : percent.value)
</script>

<template>
  <div
    class="star-progress"
    :class="{ 'star-progress--indeterminate': indeterminate, 'star-progress--jump': jump }"
    role="progressbar"
    :aria-valuenow="indeterminate ? undefined : percent"
    aria-valuemin="0"
    aria-valuemax="100"
    :aria-label="label"
  >
    <div class="star-progress__value" :style="indeterminate ? undefined : { width: `${percent}%` }" />
  </div>
</template>
