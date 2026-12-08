<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  StarAdaptiveScaffold,
  StarButton,
  StarChip,
  StarIcon,
  StarItem,
  StarSlider,
  StarSurface,
  StarTextField,
  StarTopBar
} from '@star/ui'
import { resolveStarAdaptiveLayout, starAdaptiveLayouts, type StarWidthClass } from '@star/ui/tokens'
import SiteIcon from './SiteIcon.vue'
import Spec from './Spec.vue'

const profiles = Object.values(starAdaptiveLayouts)
const { medium, expanded } = starAdaptiveLayouts
const labels: Record<StarWidthClass, string> = { compact: '紧凑', medium: '中等', expanded: '展开' }
const navigationLabels = { bottom: '底部导航', rail: '图标侧栏', sidebar: '完整侧栏' }
const presetWidths = {
  compact: Math.round(medium.minWidth * 0.65),
  medium: Math.round((medium.minWidth + expanded.minWidth) / 2),
  expanded: Math.round((expanded.minWidth + expanded.contentMaxWidth) / 2)
}
const previewWidth = ref(presetWidths.compact)
const autoWidth = ref(false)
const requestedLayout = computed(() => resolveStarAdaptiveLayout(previewWidth.value))
const selected = ref<string | number>('overview')
const items = [
  { id: 'overview', label: '概览', icon: 'star' },
  { id: 'projects', label: '项目', icon: 'folder' },
  { id: 'settings', label: '设置', icon: 'settings' }
]
const selectedLabel = computed(() => items.find(item => item.id === selected.value)?.label ?? '')
const draft = ref('切换尺寸时保留当前页面内容')

function choosePreset(widthClass: StarWidthClass) {
  autoWidth.value = false
  previewWidth.value = presetWidths[widthClass]
}
</script>

<template>
  <Spec id="adaptive" title="多平台自适应布局" note="Compose 与 Vue 共用同一份宽度档位规则。调整下方真实容器宽度，导航位置、页面留白、顶部栏与网格同步切换；控件不会整体等比缩放。">
    <div class="grid gap-star-md sm:grid-cols-3">
      <StarSurface v-for="(profile, index) in profiles" :key="profile.widthClass" tone="container" rounded class="space-y-star-xs p-star-lg">
        <div class="flex flex-wrap items-center justify-between gap-star-xs">
          <span class="text-star-detail-title">{{ labels[profile.widthClass] }}</span>
          <StarChip>{{ index === 0 ? `< ${medium.minWidth}` : index === profiles.length - 1 ? `≥ ${expanded.minWidth}` : `${medium.minWidth}–<${expanded.minWidth}` }}</StarChip>
        </div>
        <p class="text-star-body">{{ navigationLabels[profile.navigation] }}</p>
        <p class="text-star-caption text-star-on-surface-variant">页边距 {{ profile.gutter }} · 顶栏 {{ profile.toolbarHeight }}<br>网格最小宽度 {{ profile.gridMinWidth }} · 间距 {{ profile.gridGap }}</p>
      </StarSurface>
    </div>
    <div class="flex flex-wrap gap-star-sm">
      <StarButton v-for="profile in profiles" :key="profile.widthClass" size="sm" :variant="!autoWidth && requestedLayout.widthClass === profile.widthClass ? 'primary' : 'quiet'" @click="choosePreset(profile.widthClass)">
        {{ labels[profile.widthClass] }} · {{ presetWidths[profile.widthClass] }}
      </StarButton>
      <StarButton size="sm" :variant="autoWidth ? 'primary' : 'quiet'" @click="autoWidth = true">跟随当前宽度</StarButton>
    </div>
    <StarSlider v-model="previewWidth" label="预览逻辑宽度" :min="Math.round(medium.minWidth / 2)" :max="expanded.contentMaxWidth" :step="1" :disabled="autoWidth" :value-label="`${previewWidth}px`" />
    <p class="text-star-caption text-star-on-surface-variant">预览保持真实逻辑尺寸，宽于示例区域时可横向滚动；也可选择跟随当前宽度并调整浏览器大小。</p>
    <div class="min-w-0 max-w-full overflow-auto rounded-star-input border border-star-outline">
      <div class="h-[460px]" :style="{ width: autoWidth ? '100%' : `${previewWidth}px` }">
        <StarAdaptiveScaffold v-model="selected" :items="items" label="自适应布局预览" gutter>
          <template #icon="{ item }">
            <StarIcon><SiteIcon :name="items.find(entry => entry.id === item.id)?.icon ?? 'star'" /></StarIcon>
          </template>
          <template #topBar>
            <StarTopBar :title="selectedLabel" variant="large" />
          </template>
          <template #default="{ layout, width }">
            <div class="space-y-star-lg py-star-lg">
              <div class="flex flex-wrap items-center gap-star-sm">
                <StarChip variant="brand">{{ labels[layout.widthClass] }}</StarChip>
                <StarChip>{{ navigationLabels[layout.navigation] }}</StarChip>
                <code>{{ Math.round(width) }}px</code>
              </div>
              <StarTextField v-model="draft" label="页面草稿" />
              <div class="grid" :style="{ gridTemplateColumns: 'repeat(auto-fit, minmax(min(100%, var(--star-adaptive-grid-min-width)), 1fr))', gap: 'var(--star-adaptive-grid-gap)' }">
                <StarSurface v-for="n in 4" :key="n" rounded class="p-star-md">
                  <p class="text-star-detail-title">项目 {{ n }}</p>
                  <p class="mt-star-xs text-star-caption text-star-on-surface-variant">网格按令牌自动换列</p>
                </StarSurface>
              </div>
              <StarSurface rounded>
                <StarItem title="布局参数" :subtitle="`留白 ${layout.gutter} · 导航宽 ${layout.navigationWidth} · 顶栏 ${layout.toolbarHeight}`" />
              </StarSurface>
            </div>
          </template>
        </StarAdaptiveScaffold>
      </div>
    </div>
    <code class="block break-words">{{ '<StarAdaptiveScaffold v-model="selected" :items="items">…</StarAdaptiveScaffold>' }}</code>
  </Spec>
</template>
