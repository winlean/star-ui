<script setup lang="ts">
import { computed, h, onDeactivated, ref } from 'vue'
import {
  StarBottomSheet, StarButton, StarCheckboxItem, StarChoiceRow, StarDialog,
  StarGroup, StarIconButton, StarSearchField, StarToast, useStarMaterial
} from '@star/ui'
import MaterialPreview from '../components/MaterialPreview.vue'
import { wallpapers, type Preferences } from './pages'
import GalleryLinks from './GalleryLinks.vue'
import GalleryAccount from './GalleryAccount.vue'
import GalleryProgress from './GalleryProgress.vue'

const props = defineProps<{ preferences: Preferences }>()
const emit = defineEmits<{ navigate: [path: string] }>()
const prefs = props.preferences
const material = useStarMaterial()
const glass = computed(() => material.value === 'liquid-glass')
const toast = ref<InstanceType<typeof StarToast>>()
const search = ref('')
const overlays = ['Dialog', 'Sheet'] as const
const actions = computed(() => {
  const query = search.value.trim().toLowerCase()
  return overlays.filter(name => (name === 'Dialog' ? 'alert dialog' : 'sheet').includes(query))
})
const overlay = ref<typeof overlays[number]>()
const position = ref<'half' | 'expanded'>('half')
function close() { overlay.value = undefined }
onDeactivated(close)
const Check = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'currentColor', 'aria-hidden': true },
  h('path', { d: 'M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z' }))
</script>

<template>
  <div class="overview">
    <MaterialPreview v-model="prefs.material" gallery />
    <div :class="{ 'gallery-columns': glass }">
      <div class="finder">
        <StarSearchField v-model="search" aria-label="Search overlays" placeholder="Search overlays" />
        <div class="actions">
          <span v-if="!actions.length" class="p-star-md">No matches</span>
          <StarButton v-for="action in actions" :key="action" variant="quiet" @click="overlay = action; position = 'half'">{{ action }}</StarButton>
        </div>
      </div>
      <StarGroup v-if="glass" class="wave-options">
        <StarCheckboxItem v-model="prefs.waves" title="Background waves" />
        <StarChoiceRow v-model="prefs.wallpaper" :items="wallpapers" aria-label="Wallpaper" />
      </StarGroup>
    </div>
    <h2 class="text-star-section-title">Actions</h2>
    <div class="actions examples">
      <StarButton class="toast" @click="toast?.post('Saved')"><Check />Toast</StarButton>
      <StarIconButton label="Icon button" @click="toast?.post('Icon button')"><Check /></StarIconButton>
      <StarButton disabled>Disabled</StarButton>
      <StarIconButton disabled label="Disabled"><Check /></StarIconButton>
    </div>
    <GalleryLinks :paths="['settings', 'details']" @navigate="emit('navigate', $event)" />
    <a class="docs" lang="zh-CN" :href="glass ? '?docs&glass#material' : '?docs'">组件与令牌 ↗</a>
    <StarDialog :model-value="overlay === 'Dialog'" title="Settings" @update:model-value="close">
      Save changes to your settings?
      <template #neutral><StarButton variant="text" @click="toast?.post('Reset')">Reset</StarButton></template>
      <template #negative><StarButton variant="text" @click="close">Cancel</StarButton></template>
      <template #positive><StarButton variant="text" @click="close">Save</StarButton></template>
    </StarDialog>
    <StarBottomSheet v-model:position="position" title="Options" :model-value="overlay === 'Sheet'" allow-half close-label="Close options" @update:model-value="close">
      <div v-if="overlay === 'Sheet'" class="options">
        <p>Drag up to expand, down to dismiss, or tap outside.</p>
        <StarButton class="mt-star-md" @click="close">Close</StarButton>
        <GalleryAccount />
        <GalleryProgress class="mt-star-md" />
      </div>
    </StarBottomSheet>
    <StarToast ref="toast" />
  </div>
</template>

<style scoped>
.overview, .finder { display: grid; grid-template-columns: minmax(0, 1fr); gap: var(--star-space-md); }
.actions { display: flex; align-items: center; gap: var(--star-space-sm); --star-glass-button-tint: .48; }
.finder .star-button { flex: 1; }
.examples { flex-wrap: wrap; }
.examples .toast { font-size: var(--star-text-caption-size); padding-inline: var(--star-space-sm); gap: 0; }
.wave-options.star-group.star-surface { border-radius: 22px !important; padding-block: var(--star-space-sm); align-self: center; }
.wave-options .star-choice-row { padding-inline: var(--star-space-md); }
.options { min-height: 75dvh; }
/* Fit the docs link in the page's bottom inset without adding a sixth scrolling item. */
.overview { position: relative; }
.docs {
  position: absolute; top: 100%; inset-inline-end: 0; line-height: var(--star-space-xxl);
  color: var(--star-glass-muted, var(--star-color-on-surface-variant)); font-size: var(--star-text-caption-size);
}
.docs:hover { text-decoration: underline; }
</style>
