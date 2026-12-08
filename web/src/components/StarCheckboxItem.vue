<script setup lang="ts">
import StarItem from './StarItem.vue'
import StarCheckbox from './StarCheckbox.vue'

const props = defineProps<{
  title: string
  subtitle?: string
  disabled?: boolean
}>()

const model = defineModel<boolean>({ default: false })

function toggle() {
  if (!props.disabled) model.value = !model.value
}
</script>

<template>
  <StarItem
    :title="title"
    :subtitle="subtitle"
    :disabled="disabled"
    class="star-setting-item"
    @click="toggle"
  >
    <template v-if="$slots.icon" #icon><slot name="icon" /></template>
    <template v-if="$slots.title" #title><slot name="title" /></template>
    <template v-if="$slots.subtitle" #subtitle><slot name="subtitle" /></template>
    <template #trailing>
      <span @click.stop>
        <StarCheckbox v-model="model" :aria-label="title" :disabled="disabled" variant="checkmark" />
      </span>
    </template>
  </StarItem>
</template>
