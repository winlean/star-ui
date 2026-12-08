<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  inset?: boolean
  startIndent?: string | number
  color?: string
  thickness?: string | number
}>()

const style = computed(() => ({
  '--star-divider-start': props.startIndent == null
    ? undefined
    : typeof props.startIndent === 'number' ? `${props.startIndent}px` : props.startIndent,
  '--star-divider-color': props.color,
  '--star-divider-thickness': typeof props.thickness === 'number' ? `${props.thickness}px` : props.thickness
}))
</script>

<template>
  <hr class="star-divider" :class="{ 'star-divider--inset': inset }" :style="style" />
</template>
