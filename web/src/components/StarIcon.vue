<script setup lang="ts">
withDefaults(defineProps<{
  size?: 'sm' | 'md' | 'default' | 'lg'
  label?: string
  tone?: 'inherit' | 'default' | 'muted' | 'disabled' | 'primary' | 'error'
}>(), {
  size: 'default',
  tone: 'inherit'
})
</script>

<template>
  <span
    class="star-icon"
    :class="[`star-icon--size-${size}`, `star-icon--${tone}`]"
    :role="label ? 'img' : undefined"
    :aria-label="label || undefined"
    :aria-hidden="label ? undefined : true"
  >
    <slot />
  </span>
</template>
