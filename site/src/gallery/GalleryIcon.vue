<script setup lang="ts">
import { computed } from 'vue'
import { pages } from './pages'

const props = defineProps<{ path: string; badge?: boolean }>()
const icon = computed(() => !props.badge && props.path === 'details' ? 'list' : pages[props.path].icon)
</script>

<template>
  <span aria-hidden="true" :class="{ 'gallery-badge': badge }" :style="badge ? { '--badge': pages[path].color ?? '#d94657' } : undefined">
    <template v-if="icon === 'text'">Aa</template>
    <svg v-else width="20" height="20" viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-width="1.65" stroke-linecap="round">
      <g v-if="icon === 'controls'">
        <circle cx="7" cy="6" r="2.5" /><circle cx="13" cy="14" r="2.5" />
        <path d="M2 6h2.5m5 0H18M2 14h8.5m5 0H18" />
      </g>
      <g v-else-if="icon === 'list'">
        <path d="M7 4h11M7 10h11M7 16h11" />
        <path stroke-width="2" d="M3 4h0M3 10h0M3 16h0" />
      </g>
      <g v-else-if="icon === 'lock'">
        <rect x="3" y="8" width="14" height="10" rx="2" /><path d="M6 8a4 6 0 0 1 8 0M10 12v2" />
      </g>
      <g v-else-if="icon === 'progress'" stroke-width="2">
        <circle cx="10" cy="10" r="9" opacity=".38" /><path d="M10 1a9 9 0 1 1-7.1 14.54" />
      </g>
      <rect v-for="i in icon === 'grid' ? 4 : 0" :key="i" :x="2 + (i-1)%2 * 9.5" :y="i > 2 ? 11.5 : 2" width="6.5" height="6.5" rx="2" />
    </svg>
  </span>
</template>

<style scoped>
.gallery-badge {
  display: grid; place-items: center; width: 36px; height: 36px; border-radius: 11px;
  font-size: var(--star-text-label-size); font-weight: 600; color: white;
  background: var(--badge);
  background: var(--star-glass-glint, none) color-mix(in srgb, var(--badge) var(--badge-opacity, 100%), transparent);
  box-shadow: var(--star-glass-edge, none);
}
@media (forced-colors: none) {
  [data-star-material="liquid-glass"] .gallery-badge { --badge-opacity: calc(100% * var(--star-glass-surface-alpha)); }
}
</style>
