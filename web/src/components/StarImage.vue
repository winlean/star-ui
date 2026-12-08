<script setup lang="ts">
import { ref, shallowRef, watch } from 'vue'
import { StarShapes, type StarShape } from '../shapes'
import { vStarShape } from '../shape-directive'

const props = withDefaults(defineProps<{
  src?: string | null
  alt: string
  aspectRatio?: number | string
  objectFit?: 'cover' | 'contain' | 'fill' | 'none' | 'scale-down'
  shape?: StarShape
  loading?: 'eager' | 'lazy'
}>(), {
  objectFit: 'cover',
  shape: () => StarShapes.card
})

const emit = defineEmits<{
  load: [event: Event]
  error: [event: Event]
}>()

const image = shallowRef<HTMLImageElement | null>(null)
const generation = ref(0)
const state = ref<'loading' | 'loaded' | 'error'>(props.src ? 'loading' : 'error')

watch(() => props.src, src => {
  generation.value++
  state.value = src ? 'loading' : 'error'
}, { flush: 'sync' })

function isCurrent(element: HTMLImageElement | null): element is HTMLImageElement {
  return !!props.src && element !== null && element === image.value && element.getAttribute('src') === props.src
}

// Cached images may finish loading before hydration attaches the event listeners.
watch(image, element => {
  if (isCurrent(element) && element.complete) {
    state.value = element.naturalWidth > 0 ? 'loaded' : 'error'
  }
}, { flush: 'post' })

function onLoad(event: Event) {
  if (!isCurrent(event.currentTarget as HTMLImageElement | null)) return
  state.value = 'loaded'
  emit('load', event)
}

function onError(event: Event) {
  if (!isCurrent(event.currentTarget as HTMLImageElement | null)) return
  state.value = 'error'
  emit('error', event)
}
</script>

<template>
  <div
    v-star-shape="shape"
    class="star-image"
    :data-star-image-state="state"
    :style="{ aspectRatio }"
  >
    <img
      :key="generation"
      ref="image"
      class="star-image__image"
      :class="{ 'star-image__image--hidden': state === 'error' || (state === 'loading' && $slots.loading) }"
      :src="src || undefined"
      :alt="alt"
      :loading="loading"
      :style="{ objectFit }"
      @load="onLoad"
      @error="onError"
    />
    <div v-if="state === 'loading' && $slots.loading" class="star-image__fallback" aria-hidden="true">
      <slot name="loading" />
    </div>
    <div v-else-if="state === 'error'" class="star-image__fallback" aria-hidden="true">
      <slot name="error">
        <svg class="star-image__fallback-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
          <rect x="3" y="3" width="18" height="18" rx="2" />
          <circle cx="9" cy="9" r="2" />
          <path d="m3 17 5-5 4 4 4-4 5 5" />
        </svg>
      </slot>
    </div>
  </div>
</template>
