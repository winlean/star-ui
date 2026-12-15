<script setup lang="ts">
import { vGlassSelection } from '../glass-selection'
import { useStarMaterial } from '../theme'

const material = useStarMaterial()
withDefaults(defineProps<{
  label?: string
}>(), {
  label: '主导航'
})
</script>

<template>
  <nav v-glass-selection="material === 'liquid-glass'" class="star-bottom-nav" :aria-label="label">
    <slot />
  </nav>
</template>
