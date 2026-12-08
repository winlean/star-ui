<script setup lang="ts">
withDefaults(defineProps<{
  label?: string
  disabled?: boolean
}>(), {
  disabled: false
})

const model = defineModel<boolean>({ default: false })
</script>

<template>
  <button
    type="button"
    class="star-switch"
    role="switch"
    :aria-checked="model"
    :disabled="disabled"
    @click="model = !model"
  >
    <span class="star-switch__track">
      <span class="star-switch__thumb" />
    </span>
    <span v-if="label">{{ label }}</span>
  </button>
</template>
