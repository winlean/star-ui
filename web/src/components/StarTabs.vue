<script setup lang="ts">
import { computed, ref, useId } from 'vue'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'

type TabValue = string | number
type TabItem = { value: TabValue; label: string; disabled?: boolean }

const props = withDefaults(defineProps<{
  items: readonly TabItem[]
  label?: string
  disabled?: boolean
  variant?: 'pill' | 'segmented'
}>(), {
  variant: 'pill',
  label: 'Tabs'
})

const model = defineModel<TabValue>()
const emit = defineEmits<{
  change: [value: TabValue]
}>()
const id = useId()
const list = ref<HTMLElement>()
const selectedItem = computed(() => props.items.find(item => !item.disabled && item.value === model.value) ?? props.items.find(item => !item.disabled))

function tabId(index: number) {
  return `${id}-tab-${index}`
}

function panelId(index: number) {
  return `${id}-panel-${index}`
}

function select(item: TabItem) {
  if (props.disabled || item.disabled || model.value === item.value) return
  model.value = item.value
  emit('change', item.value)
}

function onKeydown(event: KeyboardEvent, index: number) {
  if (props.disabled) return
  const enabled = props.items.map((item, position) => ({ item, position })).filter(({ item }) => !item.disabled)
  const current = enabled.findIndex(entry => entry.position === index)
  if (current < 0) return
  const rtl = (event.currentTarget as HTMLElement).ownerDocument.defaultView?.getComputedStyle(event.currentTarget as HTMLElement).direction === 'rtl'
  let target: number
  switch (event.key) {
    case 'ArrowRight': target = current + (rtl ? -1 : 1); break
    case 'ArrowLeft': target = current + (rtl ? 1 : -1); break
    case 'Home': target = 0; break
    case 'End': target = enabled.length - 1; break
    default: return
  }
  event.preventDefault()
  const next = enabled[(target + enabled.length) % enabled.length]
  list.value?.querySelectorAll<HTMLButtonElement>('[role="tab"]')[next.position]?.focus()
  select(next.item)
}
</script>

<template>
  <div class="star-tabs" :class="{ 'star-tabs--segmented': variant === 'segmented' }">
    <div ref="list" class="star-tabs__list" v-star-shape="variant === 'segmented' ? StarShapes.segmentTrack : false" role="tablist" :aria-label="label" :aria-disabled="disabled || undefined">
      <button
        v-for="(item, index) in items"
        :id="tabId(index)"
        :key="item.value"
        type="button"
        class="star-tabs__tab"
        v-star-shape="variant === 'segmented' ? StarShapes.segment : false"
        role="tab"
        :aria-selected="selectedItem?.value === item.value"
        :aria-controls="$slots.panel ? panelId(index) : undefined"
        :tabindex="!disabled && selectedItem?.value === item.value ? 0 : -1"
        :disabled="disabled || item.disabled"
        @click="select(item)"
        @keydown="onKeydown($event, index)"
      >
        <slot name="tab" :item="item" :selected="selectedItem?.value === item.value">{{ item.label }}</slot>
      </button>
    </div>
    <template v-if="$slots.panel">
      <div
        v-for="(item, index) in items"
        :id="panelId(index)"
        :key="item.value"
        class="star-tabs__panel"
        role="tabpanel"
        :aria-labelledby="tabId(index)"
        :hidden="selectedItem?.value !== item.value"
        tabindex="0"
      >
        <slot name="panel" :item="item" :selected="selectedItem?.value === item.value" />
      </div>
    </template>
  </div>
</template>
