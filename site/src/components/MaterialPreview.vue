<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  StarButton, StarCard, StarCheckbox, StarChoiceRow, StarProgress, StarSearchField, StarSlider,
  StarSurface, StarSwitch, StarTabs, StarTheme, useStarGlassSupport, type StarMaterial
} from '@star/ui'
import GalleryWallpaper from '../gallery/GalleryWallpaper.vue'
import MaterialArtwork from './MaterialArtwork.vue'

const props = defineProps<{ sections?: { id: string; label: string }[]; gallery?: boolean }>()
const text = (en: string, zh: string) => props.gallery ? en : zh
const material = defineModel<StarMaterial>({ required: true })
const query = ref('')
const quick = computed(() => {
  const term = query.value.trim().toLowerCase()
  return (props.sections ?? []).filter(s => term ? s.label.includes(term) || s.id.includes(term) : ['fields', 'selection', 'dialogs'].includes(s.id)).slice(0, 3)
})
const tones = [{ value: 0, label: '鸢尾' }, { value: 1, label: '潟湖' }, { value: 2, label: '日落' }]
const showArt = ref(true)
function openFirstResult() {
  if (quick.value.length) location.hash = quick.value[0].id
}
const support = useStarGlassSupport()
const options = computed(() => [
  { value: 'classic', label: text('Classic', '经典') },
  { value: 'liquid-glass', label: text('Liquid Glass', '液态玻璃'), disabled: support.value === 'classic' }
])
const dark = ref(false)
const wallpaper = ref(0), intensity = ref(75)
const playing = ref(false)
const position = ref(40)
const scene = ref('grid')
const gap = ref(10)
const palette = ['#2763ff', '#00a67c', '#8c42f9', '#ff5127', '#dc2174']
const left = ref(0)
const right = ref(3)
const match = ref(false)
function changeRight() {
  const target = match.value ? left : right
  target.value = (target.value + 1) % palette.length
}
const scenes = [
  { value: 'grid', label: text('Grid', '网格') },
  { value: 'vinyl', label: text('Vinyl', '唱片') },
  { value: 'spectrum', label: text('Spectrum', '波形') }
]
</script>

<template>
  <section id="material" :class="gallery ? 'overview-studio' : 'mt-star-xxxl scroll-mt-star-xl'">
    <div class="mb-star-lg flex flex-wrap items-center justify-between gap-star-sm">
      <h2 :class="gallery ? 'text-star-body' : 'text-star-section-title text-star-on-surface'">{{ text('Material', '主题材质') }}</h2>
      <StarTabs v-model="material" :label="text('Material', '主题材质')" variant="segmented" :items="options" class="w-56 max-w-full" />
    </div>
    <nav v-if="!gallery" aria-label="二级页面预览" class="mb-star-lg flex flex-wrap items-center gap-star-sm">
      <span class="text-star-label text-star-on-surface-variant">二级页面</span>
      <StarButton href="#language-settings" size="sm" variant="quiet">语言与地区</StarButton>
      <StarButton href="#project-detail" size="sm" variant="quiet">项目详情</StarButton>
    </nav>
    <div :class="gallery ? 'gallery-columns' : 'playground'">
      <div class="artwork" :class="scene">
        <MaterialArtwork :scene="scene" :position="position" :playing="playing" />
        <div class="transport" :style="{ gap: `${gap}px` }">
          <StarButton class="colour" :aria-label="text('Change left colour', '更换左侧颜色')" :style="{ '--star-color-primary': palette[left] }" @click="left = (left + 1) % palette.length">
            <svg width="22" height="22" aria-hidden="true" fill="white"><circle cx="11" cy="5" r="3.7"/><circle cx="5" cy="16" r="3.7"/><circle cx="17" cy="16" r="3.7"/></svg>
          </StarButton>
          <StarButton :variant="match ? 'primary' : 'quiet'" class="play" :style="{ '--star-color-primary': palette[left], '--star-color-on-primary': 'white' }" :aria-pressed="playing" @click="playing = !playing">
            <svg width="18" height="18" viewBox="0 0 20 20" aria-hidden="true" fill="currentColor">
              <path v-if="playing" d="M2 1h6v18H2zm10 0h6v18h-6z"/><path v-else d="M2 1.5a1 1 0 0 1 1.5-.87l15 8.5a1 1 0 0 1 0 1.74l-15 8.5A1 1 0 0 1 2 18.5Z"/>
            </svg>
            {{ playing ? text('Pause', '暂停') : text('Play', '播放') }}
          </StarButton>
          <StarButton class="colour" :aria-label="text('Change right colour', '更换右侧颜色')" :style="{ '--star-color-primary': palette[match ? left : right] }" @click="changeRight">
            <svg width="22" height="22" aria-hidden="true" fill="white"><circle cx="11" cy="5" r="3.7"/><circle cx="5" cy="16" r="3.7"/><circle cx="17" cy="16" r="3.7"/></svg>
          </StarButton>
        </div>
        <span class="hint">{{ text('Pull the middle button · Tap a side to recolour', '按住中间按钮左右拉动 · 点两侧换色') }}</span>
      </div>
      <StarSurface class="studio">
        <StarTabs v-model="scene" :label="text('Scene', '演示背景')" variant="segmented" :items="scenes" />
        <StarSlider v-model="gap" :label="text('Button gap', '按钮间距')" :max="24" step="any" :value-label="`${Math.round(gap)} dp`" />
        <StarSlider v-model="position" :label="text('Position', '位置')" :max="100" step="any" :value-label="`${Math.round(position)}%`" />
        <div class="toggles">
          <StarSwitch v-model="match" :label="text('Match', '同色')" />
          <StarSwitch v-model="playing" :label="text('Motion', '背景运动')" />
        </div>
      </StarSurface>
    </div>
    <StarTheme v-if="!gallery" :mode="dark ? 'dark' : 'light'" class="scene">
      <GalleryWallpaper class="landscape" :index="wallpaper" :waves="showArt" :intensity="intensity / 100" />
      <div class="finder">
        <StarSearchField v-model="query" placeholder="搜索组件" clear-label="清空" @search="openFirstResult" />
        <StarCard :pad="false" class="p-star-md">
          <nav aria-label="组件快捷入口">
            <a v-for="s in quick" :key="s.id" :href="`#${s.id}`">{{ s.label }}<span aria-hidden="true">›</span></a>
            <p v-if="!quick.length" class="p-star-sm">没有匹配的组件</p>
          </nav>
        </StarCard>
      </div>
      <div class="controls">
        <StarCard :pad="false" class="grid gap-star-md p-star-lg">
          <div class="flex flex-wrap items-center justify-between gap-star-sm">
            <StarSwitch v-model="dark" label="深色预览" />
            <StarCheckbox v-model="showArt" label="背景波纹" />
          </div>
          <StarSlider v-model="intensity" label="色彩强度" :max="100" :step="1" :value-label="`${intensity}%`" />
          <StarChoiceRow v-model="wallpaper" :items="tones" aria-label="配色预设" />
        </StarCard>
        <StarProgress :value="intensity" label="当前强度" />
      </div>
    </StarTheme>
    <p v-if="!gallery" class="mt-star-sm text-star-caption text-star-on-surface-variant">
      材质应用于整个陈列站，深色和背景只在这里预览。
      <code>&lt;StarTheme material="{{ material }}"&gt;</code>
    </p>
  </section>
</template>

<style scoped>
.playground {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(0, 1fr);
  gap: var(--star-space-lg);
  margin-bottom: var(--star-space-lg);
}
.artwork, .studio {
  min-height: 256px;
  border-radius: 22px;
  color: var(--star-color-on-surface);
}
.artwork { display: grid; position: relative; overflow: hidden; place-items: center; isolation: isolate; background: var(--star-color-surface); }
.transport { display: flex; align-items: center; justify-content: center; width: calc(100% - 16px); }
.artwork .transport .play { --star-glass-button-tint: .48; width: 144px; min-width: 76px; height: 60px; font-size: 20px; gap: 8px; padding: 0; }
.artwork .transport .colour { flex: none; min-width: 0; width: 60px; height: 60px; padding: 0; }
.artwork.grid .transport .play { --star-glass-button-tint: .08; }
.artwork { container-type: inline-size; }
.hint { position: absolute; bottom: 12px; font-size: 13px; border-radius: 12px; padding: 4px 8px; background: color-mix(in srgb, var(--star-color-surface) 90%, transparent); }
@container (width < 340px) {
  .artwork .transport .play { height: 48px; }
  .artwork .transport .colour { width: 48px; height: 48px; }
}
.studio { display: flex; flex-direction: column; justify-content: space-between; padding: var(--star-space-xxl); }
.studio :deep(.star-slider__input) { height: 36px; }
.studio :deep(.star-slider--glass) { --star-pill-height: 21px; --star-glass-rail: color-mix(in srgb, var(--star-color-on-surface) 12%, transparent); }
.studio :deep(.star-slider__heading) { font-size: var(--star-text-body-size); line-height: 19px; }
.toggles { display: flex; justify-content: space-between; gap: 8px; flex-wrap: wrap; }
.studio :deep(.star-switch) { flex-direction: row-reverse; justify-content: space-between; }
.studio :deep(.star-slider__label) { color: var(--star-color-on-surface); }
.studio :deep(.star-slider) { gap: 0; }
@media (max-width: 720px) { .playground { grid-template-columns: minmax(0, 1fr); } }
.scene {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--star-space-xxl);
  background: var(--star-color-background);
  padding: clamp(var(--star-space-lg), 4vw, var(--star-space-huge));
  border-radius: var(--star-radius-input);
  color: var(--star-color-on-surface);
}
.landscape { z-index: -1; }
.finder, .controls {
  display: grid;
  gap: var(--star-space-md);
  width: min(100%, 20rem);
  min-width: 0;
}
.finder nav a { display: flex; justify-content: space-between; align-items: center; padding: 8px; font-size: 14px; }
.finder nav a:hover { color: var(--star-color-primary); }
.finder nav a span { font-size: 20px; line-height: 1; }
.controls :deep(.star-slider) { color: var(--star-color-on-surface); }
@media (max-width: 720px) {
  .scene { flex-direction: column; justify-content: center; }
}
</style>
