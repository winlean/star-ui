<script setup lang="ts">
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

withDefaults(defineProps<{
  as?: 'div' | 'section' | 'article' | 'aside' | 'header' | 'footer' | 'main'
  tone?: 'surface' | 'background' | 'container' | 'primary' | 'transparent'
  rounded?: boolean
  bordered?: boolean
  elevation?: 'none' | 'floating' | 'raised'
}>(), {
  as: 'div',
  tone: 'surface',
  elevation: 'none'
})
</script>

<template>
  <component
    :is="as"
    class="star-surface"
    v-star-shape="rounded ? { shape: StarShapes.card, clipContent: elevation === 'none' } : false"
    :class="[
      `star-surface--${tone}`,
      `star-surface--${elevation}`,
      { 'star-surface--rounded': rounded, 'star-surface--bordered': bordered }
    ]"
  >
    <slot />
  </component>
</template>
