<script setup lang="ts">
import { ref } from 'vue'
import StarTextField from './StarTextField.vue'

withDefaults(defineProps<{
  id?: string
  label?: string
  placeholder?: string
  hint?: string
  error?: string
  disabled?: boolean
  readOnly?: boolean
  variant?: 'filled' | 'outlined'
  showLabel?: string
  hideLabel?: string
  autocomplete?: string
}>(), {
  showLabel: 'Show password',
  hideLabel: 'Hide password',
  autocomplete: 'current-password'
})

const model = defineModel<string>({ default: '' })
const revealed = defineModel<boolean>('revealed', { default: false })
const field = ref<InstanceType<typeof StarTextField>>()

defineExpose({ focus: () => field.value?.focus() })
</script>

<template>
  <StarTextField
    ref="field"
    v-model="model"
    class="star-password-field"
    :id="id"
    :label="label"
    :placeholder="placeholder"
    :hint="hint"
    :error="error"
    :disabled="disabled"
    :read-only="readOnly"
    :variant="variant"
    :type="revealed ? 'text' : 'password'"
    :autocomplete="autocomplete"
    autocapitalize="none"
    :spellcheck="false"
  >
    <template v-if="$slots.leading" #leading><slot name="leading" /></template>
    <template #trailing>
      <button
        type="button"
        class="star-password-field__toggle"
        :aria-label="revealed ? hideLabel : showLabel"
        :disabled="disabled"
        @click="revealed = !revealed"
      >
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <template v-if="revealed">
            <path d="m3 3 18 18M10.6 10.6a2 2 0 0 0 2.8 2.8M6.3 6.3A13 13 0 0 0 2 12s3.5 6 10 6a10 10 0 0 0 4.7-1.3M10 6.2a11 11 0 0 1 2-.2c6.5 0 10 6 10 6a16 16 0 0 1-2.2 2.9" />
          </template>
          <template v-else>
            <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6S2 12 2 12Z" />
            <circle cx="12" cy="12" r="2.5" />
          </template>
        </svg>
      </button>
    </template>
  </StarTextField>
</template>
