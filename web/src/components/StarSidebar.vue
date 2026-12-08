<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  collapsed?: boolean
  label?: string
}>(), {
  collapsed: false,
  label: '主导航'
})

const classes = computed(() => ['star-sidebar', props.collapsed ? 'star-sidebar--rail' : ''])
</script>

<template>
  <aside :class="classes">
    <div v-if="$slots.header" class="star-sidebar__header">
      <slot name="header" />
    </div>
    <div class="star-sidebar__divider" />
    <nav class="star-sidebar__section" :aria-label="label">
      <slot />
    </nav>
    <div v-if="$slots.footer" class="star-sidebar__footer">
      <div class="star-sidebar__divider" />
      <slot name="footer" />
    </div>
  </aside>
</template>
