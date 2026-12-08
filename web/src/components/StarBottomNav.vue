<script setup lang="ts">
withDefaults(defineProps<{
  label?: string
}>(), {
  label: '主导航'
})
</script>

<template>
  <nav class="star-bottom-nav" :aria-label="label">
    <slot />
  </nav>
</template>
