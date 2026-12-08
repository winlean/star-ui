<script setup lang="ts">
import StarSurface from './StarSurface.vue'

withDefaults(defineProps<{
  as?: 'div' | 'section' | 'article' | 'aside'
  dividers?: boolean
}>(), {
  as: 'div'
})
</script>

<template>
  <StarSurface
    :as="as"
    rounded
    class="star-group"
    :class="{ 'star-group--dividers': dividers }"
  >
    <slot />
  </StarSurface>
</template>
