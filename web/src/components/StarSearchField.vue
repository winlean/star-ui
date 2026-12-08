<script setup lang="ts">
import { ref } from 'vue'
import StarTextField from './StarTextField.vue'

const props = withDefaults(defineProps<{
  id?: string
  label?: string
  placeholder?: string
  hint?: string
  error?: string
  disabled?: boolean
  readOnly?: boolean
  clearable?: boolean
  clearLabel?: string
}>(), {
  clearable: true,
  clearLabel: 'Clear search'
})

const model = defineModel<string>({ default: '' })
const emit = defineEmits<{
  search: [value: string]
  clear: []
}>()
const field = ref<InstanceType<typeof StarTextField>>()

function search(event: KeyboardEvent) {
  if (event.isComposing || event.keyCode === 229) return
  event.preventDefault()
  if (!props.disabled) emit('search', model.value)
}

function clear() {
  if (props.disabled || props.readOnly || !model.value) return
  model.value = ''
  emit('clear')
  field.value?.focus()
}

defineExpose({ focus: () => field.value?.focus() })
</script>

<template>
  <StarTextField
    ref="field"
    v-model="model"
    class="star-search-field"
    :id="id"
    :label="label"
    :hint="hint"
    :error="error"
    :placeholder="placeholder"
    :disabled="disabled"
    :read-only="readOnly"
    :aria-label="$attrs['aria-label'] || (!label && !$attrs['aria-labelledby'] ? placeholder || 'Search' : undefined)"
    type="search"
    enterkeyhint="search"
    @keydown.enter="search"
  >
    <template #leading>
      <slot name="leading">
        <svg class="star-search-field__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true">
          <circle cx="10.5" cy="10.5" r="6.5" />
          <path d="m16 16 4 4" />
        </svg>
      </slot>
    </template>
    <template v-if="$slots.trailing || (clearable && model)" #trailing>
      <slot name="trailing" :clear="clear" :value="model" :disabled="disabled || readOnly">
        <button v-if="clearable && model" type="button" class="star-search-field__clear" :aria-label="clearLabel" :disabled="disabled || readOnly" @click="clear">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true">
            <path d="m6 6 12 12M18 6 6 18" />
          </svg>
        </button>
      </slot>
    </template>
  </StarTextField>
</template>
