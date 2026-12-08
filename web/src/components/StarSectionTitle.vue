<script setup lang="ts">
withDefaults(defineProps<{
  as?: 'div' | 'p' | 'h2' | 'h3' | 'h4' | 'h5' | 'h6'
  variant?: 'subtitle' | 'section'
}>(), {
  as: 'h2',
  variant: 'subtitle'
})
</script>

<template>
  <component :is="as" class="star-section-title" :class="`star-section-title--${variant}`">
    <slot />
  </component>
</template>
