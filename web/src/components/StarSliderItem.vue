<script setup lang="ts">
import StarSlider from './StarSlider.vue'

withDefaults(defineProps<{
  title: string
  valueLabel?: string
  min?: number
  max?: number
  step?: number | 'any'
  disabled?: boolean
  continuous?: boolean
}>(), {
  min: 0,
  max: 1
})

const model = defineModel<number>({ default: 0 })
const emit = defineEmits<{
  change: [value: number]
  'drag-start': [value: number]
  'drag-end': [value: number]
  'drag-cancel': [value: number]
}>()
</script>

<template>
  <div class="star-slider-item" :class="{ 'star-slider-item--disabled': disabled }">
    <div class="star-slider-item__heading">
      <span><slot name="title">{{ title }}</slot></span>
      <span><slot name="value" :value="model">{{ valueLabel ?? model }}</slot></span>
    </div>
    <StarSlider
      v-model="model"
      :aria-label="title"
      :aria-valuetext="valueLabel"
      :min="min"
      :max="max"
      :step="step"
      :disabled="disabled"
      :continuous="continuous"
      :show-value="false"
      @change="emit('change', $event)"
      @drag-start="emit('drag-start', $event)"
      @drag-end="emit('drag-end', $event)"
      @drag-cancel="emit('drag-cancel', $event)"
    />
  </div>
</template>
