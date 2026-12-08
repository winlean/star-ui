<script setup lang="ts">
import { onBeforeUnmount, ref } from 'vue'

withDefaults(defineProps<{
  axis?: 'vertical' | 'horizontal' | 'both'
  visibility?: 'auto' | 'always' | 'hidden'
  label?: string
}>(), {
  axis: 'vertical',
  visibility: 'auto'
})

const emit = defineEmits<{
  scroll: [event: Event]
}>()

const viewport = ref<HTMLElement | null>(null)
const scrolling = ref(false)
let idleTimeout: ReturnType<typeof setTimeout> | undefined

function onScroll(event: Event) {
  scrolling.value = true
  clearTimeout(idleTimeout)
  idleTimeout = setTimeout(() => { scrolling.value = false }, 1100)
  emit('scroll', event)
}

onBeforeUnmount(() => clearTimeout(idleTimeout))
defineExpose({ viewport })
</script>

<template>
  <div
    ref="viewport"
    class="star-scroll-area"
    :class="[
      `star-scroll-area--${axis}`,
      `star-scroll-area--${visibility}`,
      { 'star-scroll-area--scrolling': scrolling }
    ]"
    tabindex="0"
    :role="label ? 'region' : undefined"
    :aria-label="label || undefined"
    @scroll="onScroll"
  >
    <slot />
  </div>
</template>
