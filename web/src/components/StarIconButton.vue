<script setup lang="ts">
import ButtonField from '../ButtonField.vue'
import { useGlassButton } from '../button-field'

const props = withDefaults(defineProps<{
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
const { element, members, onPress } = useGlassButton(() => props.disabled)
</script>

<template>
  <button
    ref="element"
    :type="type"
    class="star-icon-button"
    :class="`star-icon-button--${size}`"
    :disabled="disabled"
    :aria-label="label"
    @pointerdown="onPress"
    @click="emit('click', $event)"
  >
    <ButtonField v-if="members" :members="members" />
    <slot />
  </button>
</template>
