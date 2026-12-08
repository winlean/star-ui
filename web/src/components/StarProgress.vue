<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  value?: number
  label?: string
  indeterminate?: boolean
}>(), {
  value: 0,
  label: 'Progress'
})

const percent = computed(() => Math.min(100, Math.max(0, props.value)))
</script>

<template>
  <div
    class="star-progress"
    :class="{ 'star-progress--indeterminate': indeterminate }"
    role="progressbar"
    :aria-valuenow="indeterminate ? undefined : percent"
    aria-valuemin="0"
    aria-valuemax="100"
    :aria-label="label"
  >
    <div class="star-progress__value" :style="indeterminate ? undefined : { width: `${percent}%` }" />
  </div>
</template>
