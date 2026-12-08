<script setup lang="ts">
import { provide, readonly, ref } from 'vue'
import StarScrollArea from './StarScrollArea.vue'
import { provideStarAdaptiveLayout } from '../adaptive'

withDefaults(defineProps<{
  adaptive?: boolean
  gutter?: boolean
  scrollbar?: 'auto' | 'always' | 'hidden'
}>(), {
  adaptive: true,
  scrollbar: 'auto'
})

const emit = defineEmits<{
  scroll: [event: Event]
}>()

const root = ref<HTMLElement | null>(null)
const { width, layout } = provideStarAdaptiveLayout(root, true)
const scrollTop = ref(0)
provide(Symbol.for('star-ui.scaffold-scroll-top'), readonly(scrollTop))

function onScroll(event: Event) {
  scrollTop.value = (event.target as HTMLElement).scrollTop
  emit('scroll', event)
}
</script>

<template>
  <div ref="root" class="star-scaffold" :data-star-width-class="width > 0 ? layout.widthClass : undefined">
    <div class="star-scaffold__layout" :class="{ 'star-scaffold__layout--adaptive': adaptive }">
      <StarScrollArea class="star-scaffold__viewport" :visibility="scrollbar" @scroll="onScroll">
        <div v-if="$slots.topBar" class="star-scaffold__header">
          <slot name="topBar" />
        </div>
        <div class="star-scaffold__content" :class="{ 'star-scaffold__content--gutter': gutter }">
          <slot />
        </div>
      </StarScrollArea>
      <div v-if="$slots.bottomBar" class="star-scaffold__bottom-bar">
        <slot name="bottomBar" />
      </div>
    </div>
  </div>
</template>
