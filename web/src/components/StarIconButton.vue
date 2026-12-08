<script setup lang="ts">
withDefaults(defineProps<{
  label: string
  size?: 'sm' | 'md' | 'lg'
  disabled?: boolean
  type?: 'button' | 'submit' | 'reset'
}>(), {
  size: 'lg',
  type: 'button'
})

const emit = defineEmits<{
  click: [event: MouseEvent]
}>()
</script>

<template>
  <button
    :type="type"
    class="star-icon-button"
    :class="`star-icon-button--${size}`"
    :disabled="disabled"
    :aria-label="label"
    @click="emit('click', $event)"
  >
    <slot />
  </button>
</template>
