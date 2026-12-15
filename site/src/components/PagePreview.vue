<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { StarScaffold, StarTopBar, useStarMaterial } from '@star/ui'
import GalleryWallpaper from '../gallery/GalleryWallpaper.vue'

const props = defineProps<{ id: string; title?: string }>()
const emit = defineEmits<{ open: []; back: [] }>()
const material = useStarMaterial()
const preview = ref<HTMLElement>()
let opener: HTMLElement | null = null

// Only the showcase shortcuts use fragments. In-preview navigation stays local.
function followShortcut() {
  if (location.hash === `#${props.id}`) emit('open')
  else if (props.title && location.hash === `#${preview.value?.closest('section')?.id}`) emit('back')
}
onMounted(() => {
  followShortcut()
  window.addEventListener('hashchange', followShortcut)
})
onBeforeUnmount(() => window.removeEventListener('hashchange', followShortcut))

function back() {
  const section = preview.value?.closest('section')
  if (section && location.hash === `#${props.id}`) history.replaceState(history.state, '', `#${section.id}`)
  emit('back')
}

watch(() => !!props.title, async open => {
  const focused = document.activeElement
  if (open) opener = focused instanceof HTMLElement && preview.value?.contains(focused) ? focused : null
  await nextTick()
  const target = open ? preview.value?.querySelector('header.star-top-bar--back button') : opener
  if (target instanceof HTMLElement) target.focus({ preventScroll: true })
})
</script>

<template>
  <div :id="id" ref="preview" class="page-preview relative scroll-mt-star-xl overflow-hidden rounded-star-input border border-star-outline"
    :class="{ 'page-preview--glass': material === 'liquid-glass' }">
    <GalleryWallpaper v-if="material === 'liquid-glass'" class="page-preview__wallpaper" />
    <!-- Hide the entire composited layer. A checked icon can override inherited visibility. -->
    <div class="page-preview__home h-full overflow-auto" :class="{ 'opacity-0': title }" :inert="!!title">
      <slot />
    </div>
    <StarScaffold v-if="title" gutter class="page-preview__detail absolute inset-0" role="region" :aria-label="title" @keydown.esc.stop="back">
      <template #topBar><StarTopBar :title="title" back @back="back" /></template>
      <div class="mx-auto max-w-lg py-star-lg">
        <slot name="detail" />
      </div>
    </StarScaffold>
  </div>
</template>

<style scoped>
.page-preview { height: clamp(20rem, 72dvh, 30rem); }

@media (forced-colors: none) {
  @supports (backdrop-filter: blur(1px)) {
    .page-preview--glass { isolation: isolate; }
    .page-preview__wallpaper { z-index: -1; }
    /* Only the incoming view moves: focus, scrolling and inert switch immediately. */
    @media (prefers-reduced-motion: no-preference) {
      .page-preview--glass .page-preview__home[inert] { translate: -24px; }
      .page-preview--glass .page-preview__home:not([inert]) {
        transition: opacity .26s, translate .26s cubic-bezier(.4, 0, .2, 1);
      }
      .page-preview--glass .page-preview__detail {
        animation: page-enter .26s cubic-bezier(.4, 0, .2, 1);
      }
    }
  }
}
@keyframes page-enter { from { opacity: .35; translate: var(--star-space-xxl); } }
</style>
