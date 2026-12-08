<script setup lang="ts">
import { computed, inject, ref, watch } from 'vue'
import type { Ref } from 'vue'
import StarDivider from './StarDivider.vue'
import StarIconButton from './StarIconButton.vue'
import StarIcon from './StarIcon.vue'

const props = withDefaults(defineProps<{
  title?: string
  variant?: 'center' | 'large'
  showDivider?: boolean
  back?: boolean
  backLabel?: string
}>(), {
  variant: 'center',
  showDivider: true,
  backLabel: '返回'
})

const emit = defineEmits<{
  back: []
}>()

const scrollTop = inject<Readonly<Ref<number>>>(Symbol.for('star-ui.scaffold-scroll-top'), ref(0))
const leading = ref<HTMLElement | null>(null)
const trailing = ref<HTMLElement | null>(null)
const expanded = ref<HTMLElement | null>(null)
const leadingWidth = ref(0)
const trailingWidth = ref(0)
const expandedHeight = ref(0)

watch([leading, trailing, expanded], (elements, _, onCleanup) => {
  function measure() {
    leadingWidth.value = leading.value?.offsetWidth ?? 0
    trailingWidth.value = trailing.value?.offsetWidth ?? 0
    expandedHeight.value = expanded.value?.offsetHeight ?? 0
  }
  measure()
  if (typeof ResizeObserver === 'undefined') return
  const observer = new ResizeObserver(measure)
  for (const element of elements) if (element) observer.observe(element)
  onCleanup(() => observer.disconnect())
}, { flush: 'post' })

const progress = computed(() => props.variant === 'center'
  ? 1
  : expandedHeight.value > 0 ? Math.min(1, Math.max(0, scrollTop.value / expandedHeight.value)) : 0)

const style = computed(() => ({
  '--star-top-bar-expanded-height': `${expandedHeight.value}px`,
  '--star-top-bar-leading-width': `${leadingWidth.value}px`,
  '--star-top-bar-trailing-width': `${trailingWidth.value}px`,
  '--star-top-bar-side-width': `${Math.max(leadingWidth.value, trailingWidth.value)}px`,
  '--star-top-bar-progress': progress.value
}))
</script>

<template>
  <header
    class="star-top-bar"
    :class="[`star-top-bar--${variant}`, { 'star-top-bar--back': back }]"
    :style="style"
  >
    <div class="star-top-bar__fixed">
      <div class="star-top-bar__toolbar">
        <div ref="leading" class="star-top-bar__leading">
          <StarIconButton v-if="back" :label="backLabel" size="md" @click="emit('back')">
            <StarIcon class="star-top-bar__back-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="m15 18-6-6 6-6" />
              </svg>
            </StarIcon>
          </StarIconButton>
          <slot name="leading" />
        </div>
        <div class="star-top-bar__title" :aria-hidden="variant === 'large' && progress < 1 ? true : undefined">
          <slot name="title">{{ title }}</slot>
        </div>
        <div ref="trailing" class="star-top-bar__trailing">
          <slot name="trailing" />
        </div>
      </div>
      <StarDivider v-if="showDivider" class="star-top-bar__divider" />
    </div>
    <div
      v-if="variant === 'large'"
      ref="expanded"
      class="star-top-bar__expanded"
      :aria-hidden="progress >= 1 ? true : undefined"
      :inert="progress >= 1 ? true : undefined"
    >
      <slot name="expanded">
        <div class="star-top-bar__large-title"><slot name="title">{{ title }}</slot></div>
      </slot>
    </div>
  </header>
</template>
