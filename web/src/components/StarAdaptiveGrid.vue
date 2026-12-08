<script setup lang="ts">
import { useStarAdaptiveLayout } from '../adaptive'
import type { StarAdaptiveLayout } from '../generated/tokens'

const { layout, width } = useStarAdaptiveLayout()

defineSlots<{
  default(props: { layout: StarAdaptiveLayout; width: number }): unknown
}>()
</script>

<template>
  <div
    class="star-adaptive-grid"
    :data-star-width-class="layout.widthClass"
    :style="{
      '--star-grid-min-width': `${layout.gridMinWidth}px`,
      '--star-grid-gap': `${layout.gridGap}px`
    }"
  >
    <slot :layout="layout" :width="width" />
  </div>
</template>
