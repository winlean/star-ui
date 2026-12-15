<script setup lang="ts">
import { ref } from 'vue'
import { StarDivider, StarProgress, StarSlider, StarSpinner } from '@star/ui'

const percent = ref(40), committed = ref(40)
</script>

<template>
  <div class="indicators">
    <span>Position · {{ Math.round(percent) }}%</span>
    <StarSlider v-model="percent" :max="100" step="any" aria-label="Position" />
    <span>Continuous slider</span>
    <StarSlider v-model="percent" :max="100" step="any" aria-label="Continuous slider" continuous
      @drag-end="committed = $event" @drag-cancel="percent = committed" />
    <StarDivider />
    <div><StarSpinner :value="percent" /><StarProgress :value="percent" /></div>
    <div><StarSpinner /><StarProgress indeterminate /></div>
  </div>
</template>

<style scoped>
.indicators { display: grid; gap: var(--star-space-lg); line-height: 19px; }
.indicators > div:has(.star-spinner) { display: flex; align-items: center; gap: var(--star-space-lg); }
.indicators .star-progress { flex: 1; }
</style>
