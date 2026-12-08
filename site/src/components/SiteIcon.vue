<script setup lang="ts">
withDefaults(defineProps<{
  name: string
  size?: string
  filled?: boolean
}>(), {
  size: 'var(--star-icon-size, var(--star-size-navigation-icon))',
  filled: false
})

const paths: Record<string, string> = {
  music: '<path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/>',
  folder: '<path d="M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.9a2 2 0 0 1-1.7-.9L9.6 3.9A2 2 0 0 0 7.9 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2Z"/>',
  search: '<circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/>',
  settings: '<path d="M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3"/><path d="M1 14h6M9 8h6M17 16h6"/>',
  queue: '<path d="M3 6h13M3 12h13M3 18h9"/><path d="M19 12v6"/>',
  star: '<path d="m12 3 2.8 5.7 6.2.9-4.5 4.4 1.1 6.2-5.6-2.9-5.6 2.9 1.1-6.2L3 9.6l6.2-.9Z"/>',
  'skip-back': '<path d="M19 20 9 12l10-8Z"/><path d="M5 19V5"/>',
  'skip-forward': '<path d="M5 4l10 8-10 8Z"/><path d="M19 5v14"/>',
  play: '<path d="M8 5.5v13l11-6.5Z"/>',
  pause: '<path d="M8 5h3v14H8zM13 5h3v14h-3z"/>',
  volume: '<path d="M11 5 6 9H3v6h3l5 4Z"/><path d="M16 9a4 4 0 0 1 0 6"/>'
}
</script>

<template>
  <svg
    xmlns="http://www.w3.org/2000/svg"
    viewBox="0 0 24 24"
    :style="{ width: size, height: size, flexShrink: 0 }"
    :fill="filled ? 'currentColor' : 'none'"
    :stroke="filled ? 'none' : 'currentColor'"
    stroke-width="1.8"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
    v-html="paths[name] ?? ''"
  />
</template>
