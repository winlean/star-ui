<script setup lang="ts">
import StarButton from './StarButton.vue'
import StarSpinner from './StarSpinner.vue'

withDefaults(defineProps<{
  state: 'content' | 'loading' | 'empty' | 'error'
  title?: string
  description?: string
  retryLabel?: string
}>(), {
  state: 'content'
})

const emit = defineEmits<{ retry: [] }>()
</script>

<template>
  <div v-if="state === 'content'" class="star-content-state-content">
    <slot />
  </div>
  <div v-else class="star-content-state" :role="state === 'error' ? 'alert' : 'status'">
    <slot name="icon">
      <StarSpinner v-if="state === 'loading'" :label="title || 'Loading'" />
      <svg v-else-if="state === 'error'" class="star-content-state__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" aria-hidden="true">
        <circle cx="12" cy="12" r="9" />
        <path d="M12 7v6m0 4h.01" />
      </svg>
      <svg v-else class="star-content-state__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <path d="M3 7h18l-2 13H5L3 7Zm3 0 3-4h6l3 4M9 12h6" />
      </svg>
    </slot>
    <p v-if="title" class="star-content-state__title">{{ title }}</p>
    <p v-if="description" class="star-content-state__description">{{ description }}</p>
    <slot name="actions">
      <StarButton v-if="state === 'error' && retryLabel" variant="tonal" @click="emit('retry')">{{ retryLabel }}</StarButton>
    </slot>
  </div>
</template>
