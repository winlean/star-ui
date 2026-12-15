<script setup lang="ts">
import { computed, ref, useAttrs, useId } from 'vue'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'
import { useStarMaterial } from '../theme'

defineOptions({ inheritAttrs: false })

const props = withDefaults(defineProps<{
  id?: string
  label?: string
  hint?: string
  placeholder?: string
  error?: string
  disabled?: boolean
  readOnly?: boolean
  type?: string
  multiline?: boolean
  rows?: number
  variant?: 'filled' | 'outlined'
}>(), {
  type: 'text',
  rows: 3,
  variant: 'filled'
})

const model = defineModel<string>({ default: '' })
const attrs = useAttrs()
const uid = useId()
const inputId = computed(() => props.id ?? uid)
const input = ref<HTMLInputElement | HTMLTextAreaElement>()
const material = useStarMaterial()
const floatingLabel = computed(() => material.value === 'liquid-glass' && props.variant === 'outlined' && !!props.label)
const invalid = computed(() => Boolean(props.error))
const hintId = computed(() => (invalid.value || props.hint ? `${inputId.value}-hint` : undefined))

function inputAttrs() {
  return Object.fromEntries(Object.entries(attrs).filter(([key]) => key !== 'class' && key !== 'style'))
}

function describedBy() {
  return [attrs['aria-describedby'], hintId.value].filter(Boolean).join(' ') || undefined
}

function ariaInvalid() {
  if (invalid.value) return true
  const value = attrs['aria-invalid']
  if (value === true || value === false || value === 'true' || value === 'false' || value === 'grammar' || value === 'spelling') return value
}

function focus() {
  input.value?.focus()
}

defineExpose({ focus })
</script>

<template>
  <div
    class="star-field star-field--decorated"
    :class="[$attrs.class, `star-field--${variant}`, {
      'star-field--invalid': invalid, 'star-field--disabled': disabled,
      'star-field--multiline': multiline, 'star-field--populated': floatingLabel && !!model
    }]"
    :style="$attrs.style"
  >
    <label v-if="label" class="star-field__label" :for="inputId">{{ label }}</label>
    <div class="star-field__control" v-star-shape="StarShapes.input" @click.self="focus">
      <span v-if="$slots.leading" class="star-field__leading"><slot name="leading" /></span>
      <textarea
        v-if="multiline"
        :id="inputId"
        ref="input"
        v-model="model"
        v-bind="inputAttrs()"
        class="star-field__input"
        :rows="rows"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="readOnly"
        :aria-invalid="ariaInvalid()"
        :aria-describedby="describedBy()"
      />
      <input
        v-else
        :id="inputId"
        ref="input"
        v-model="model"
        v-bind="inputAttrs()"
        class="star-field__input"
        :type="type"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="readOnly"
        :aria-invalid="ariaInvalid()"
        :aria-describedby="describedBy()"
      >
      <span v-if="$slots.trailing" class="star-field__trailing"><slot name="trailing" /></span>
      <!-- The decorative legend cuts only the outline, never the frosted face or input. -->
      <fieldset v-if="floatingLabel" class="star-field__rim" aria-hidden="true">
        <legend :data-label="label" />
      </fieldset>
    </div>
    <span v-if="error || hint" :id="hintId" class="star-field__hint">{{ error || hint }}</span>
  </div>
</template>
