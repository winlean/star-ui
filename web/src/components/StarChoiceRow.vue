<script setup lang="ts">
import { useId } from 'vue'

type ChoiceValue = string | number
type ChoiceItem = { value: ChoiceValue; label: string; disabled?: boolean }

defineProps<{
  items: readonly ChoiceItem[]
  name?: string
  label?: string
  disabled?: boolean
  required?: boolean
}>()

const model = defineModel<ChoiceValue>()
const emit = defineEmits<{
  change: [value: ChoiceValue]
}>()
const id = useId()
</script>

<template>
  <fieldset
    class="star-choice-row"
    :disabled="disabled"
    :aria-label="typeof $attrs['aria-label'] === 'string' ? $attrs['aria-label'] : !label && !$attrs['aria-labelledby'] ? 'Choices' : undefined"
  >
    <legend v-if="label" class="star-choice-row__legend">{{ label }}</legend>
    <div class="star-choice-row__choices">
      <label v-for="item in items" :key="item.value" class="star-choice-row__choice">
        <input
          v-model="model"
          class="star-choice-row__input"
          type="radio"
          :name="name ?? `${id}-choice`"
          :value="item.value"
          :disabled="disabled || item.disabled"
          :required="required"
          @change="emit('change', item.value)"
        >
        <span class="star-choice-row__surface">
          <span class="star-choice-row__label"><slot name="choice" :item="item" :selected="model === item.value">{{ item.label }}</slot></span>
        </span>
      </label>
    </div>
  </fieldset>
</template>
