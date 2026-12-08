<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  as?: 'span' | 'p' | 'div' | 'small' | 'strong' | 'label' | 'h1' | 'h2' | 'h3' | 'h4' | 'h5' | 'h6'
  variant?: 'inherit' | 'body' | 'body-medium' | 'body-small' | 'caption' | 'paragraph' | 'micro' | 'label' | 'label-strong' | 'navigation-title' | 'section-title' | 'detail-title' | 'empty-title' | 'empty-title-strong' | 'page-title-compact' | 'page-title' | 'display' | 'hero' | 'brand' | 'navigation-rail-label'
  tone?: 'inherit' | 'default' | 'muted' | 'disabled' | 'primary' | 'error'
  maxLines?: number
  noWrap?: boolean
}>(), {
  as: 'span',
  variant: 'inherit',
  tone: 'inherit'
})

const style = computed(() => ({
  '--star-text-size': props.variant !== 'inherit' ? `var(--star-text-${props.variant}-size)` : undefined,
  '--star-text-weight': props.variant !== 'inherit' ? `var(--star-text-${props.variant}-weight)` : undefined,
  '--star-text-leading': props.variant === 'paragraph' ? 'var(--star-text-paragraph-line-height)' : undefined,
  '--star-text-lines': props.maxLines && props.maxLines > 1 && !props.noWrap ? Math.floor(props.maxLines) : undefined
}))
</script>

<template>
  <component
    :is="as"
    class="star-text"
    :class="[
      `star-text--${tone}`,
      { 'star-text--nowrap': noWrap || maxLines === 1, 'star-text--clamp': maxLines && maxLines > 1 && !noWrap }
    ]"
    :style="style"
  >
    <slot />
  </component>
</template>
