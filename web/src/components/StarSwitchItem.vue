<script setup lang="ts">
import StarItem from './StarItem.vue'
import StarSwitch from './StarSwitch.vue'

const props = defineProps<{
  title: string
  subtitle?: string
  disabled?: boolean
  compact?: boolean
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
      <StarSwitch v-model="model" :aria-label="title" :disabled="disabled" :compact="compact" @click.stop />
    </template>
  </StarItem>
</template>
