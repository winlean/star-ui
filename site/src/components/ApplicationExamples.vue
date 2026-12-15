<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  StarAdaptiveGrid,
  StarAdaptiveScaffold,
  StarButton,
  StarCard,
  StarChip,
  StarGroup,
  StarIcon,
  StarIconButton,
  StarImage,
  StarItem,
  StarSectionTitle,
  StarShapes,
  StarSliderItem,
  StarSurface,
  StarSwitch,
  StarSwitchItem,
  StarTextField,
  StarTheme,
  StarTopBar,
  StarVirtualList,
  starDarkColorScheme,
  starLightColorScheme
} from '@star/ui'
import { starAdaptiveLayouts } from '@star/ui/tokens'
import type { StarAdaptiveLayout } from '@star/ui'
import PagePreview from './PagePreview.vue'
import Spec from './Spec.vue'
import SiteIcon from './SiteIcon.vue'

const selectedId = ref<string | number>('overview')
const navigationVisible = ref(true)
const persistentFooter = ref(true)
const compactWidth = starAdaptiveLayouts.medium.minWidth * 0.8
const expandedWidth = starAdaptiveLayouts.expanded.minWidth + starAdaptiveLayouts.expanded.gutter * 2
const demoWidth = ref(compactWidth)
const workspace = ref('我的工作区')
const showCount = ref(true)
const projects = ref(['日落电台', '午后钢琴', '周末现场', '通勤歌单', '电影原声', '睡前轻音'].map((name, id) => ({
  id, name, tracks: 16 + id * 7, starred: id === 0, sync: true, interval: 15
})))
const project = ref<(typeof projects.value)[number]>()
const navEntries = [
  { id: 'overview', label: '概览', icon: 'star' },
  { id: 'projects', label: '项目', icon: 'folder' },
  { id: 'settings', label: '设置', icon: 'settings' }
]
function navigationItems(layout: StarAdaptiveLayout) {
  return layout.widthClass === 'compact' ? [navEntries[1], navEntries[0], navEntries[2]] : navEntries
}

const records = Array.from({ length: 10000 }, (_, index) => ({
  id: index + 1,
  title: `项目 ${String(index + 1).padStart(5, '0')}`,
  description: index % 11 === 0 ? '这一行有更长的辅助信息，用来展示实际测量高度和稳定的虚拟滚动。' : '通用数据记录'
}))
const virtualList = ref<{ scrollToIndex(index: number, align?: 'start' | 'center' | 'end' | 'nearest'): void }>()
const selectedRecord = ref<number | null>(null)
const rowAction = ref('尚未操作')
const imageSrc = ref<string | null>(null)
const previewImage = 'data:image/svg+xml,' + encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 160 100"><rect width="160" height="100" fill="#e7e8ef"/><circle cx="117" cy="28" r="12" fill="#f5b7ad"/><path d="M0 86L45 42 80 79 112 56 160 100H0Z" fill="#9ea5bc"/></svg>')
const primary = ref('#345baf')
const dark = ref(false)
const scheme = computed(() => dark.value ? starDarkColorScheme(primary.value) : starLightColorScheme(primary.value))
</script>

<template>
  <Spec id="application-shell" title="应用级自适应布局" note="点击项目进入详情，修改名称或同步偏好后返回。切换布局时保留当前页面，主导航和工作区只在首页显示。">
    <div class="flex flex-wrap items-center gap-star-lg">
      <StarButton size="sm" variant="quiet" @click="demoWidth = compactWidth">紧凑布局</StarButton>
      <StarButton size="sm" variant="quiet" @click="demoWidth = expandedWidth">展开布局</StarButton>
      <StarSwitch v-model="navigationVisible" label="导航栏" />
      <StarSwitch v-model="persistentFooter" label="持久底部区域" />
    </div>
    <PagePreview
      id="project-detail"
      class="mx-auto"
      :style="{ maxWidth: `${demoWidth}px` }"
      :title="project && '项目详情'"
      @open="project = projects[0]"
      @back="project = undefined"
    >
      <StarAdaptiveScaffold
        v-model="selectedId" :items="navigationItems" :show-navigation="navigationVisible" label="应用主导航"
        :style="{ width: demoWidth === expandedWidth ? `${expandedWidth}px` : '100%' }"
      >
        <template #icon="{ item }"><StarIcon><SiteIcon :name="navEntries.find(entry => entry.id === item.id)?.icon ?? 'star'" /></StarIcon></template>
        <template #topBar><StarTopBar :title="navEntries.find(item => item.id === selectedId)?.label" /></template>
        <template #default="{ layout, width }">
          <div v-if="selectedId === 'settings'" class="space-y-star-lg py-star-lg">
            <StarTextField v-model="workspace" label="工作区名称" maxlength="24" />
            <StarGroup><StarSwitchItem v-model="showCount" title="显示曲目数" /></StarGroup>
          </div>
          <div v-else class="pb-star-lg">
            <div class="flex flex-wrap items-center justify-between gap-star-xs py-star-sm">
              <StarSectionTitle>{{ selectedId === 'overview' ? '最近打开' : '全部项目' }}</StarSectionTitle>
              <StarChip>{{ layout.widthClass }} · {{ Math.round(width) }}px</StarChip>
            </div>
            <StarAdaptiveGrid>
              <StarItem
                v-for="item in selectedId === 'overview' ? projects.slice(0, 4) : projects" :key="item.id"
                :title="item.name.trim() || '未命名项目'" :subtitle="showCount ? `${item.tracks} 首` : undefined"
                arrow interactive @click="project = item"
              >
                <template #icon><SiteIcon :name="item.starred ? 'star' : 'folder'" :filled="item.starred" /></template>
              </StarItem>
            </StarAdaptiveGrid>
          </div>
        </template>
        <template #bottomBar>
          <StarSurface v-if="persistentFooter" as="footer" class="flex items-center justify-between gap-star-md border-t border-star-outline px-star-lg py-star-sm">
            <span class="truncate text-star-label">{{ workspace.trim() || '未命名工作区' }}</span>
            <StarButton variant="text" size="sm" @click="selectedId = selectedId === 'settings' ? 'overview' : 'settings'">{{ selectedId === 'settings' ? '概览' : '设置' }}</StarButton>
          </StarSurface>
        </template>
      </StarAdaptiveScaffold>
      <template #detail>
        <template v-if="project">
          <StarTextField v-model="project.name" label="项目名称" placeholder="未命名项目" maxlength="24" />
          <StarSectionTitle>项目偏好</StarSectionTitle>
          <StarGroup dividers>
            <StarSwitchItem v-model="project.starred" title="星标项目" subtitle="在列表中标记星号" />
            <StarSwitchItem v-model="project.sync" title="自动同步" :subtitle="`共 ${project.tracks} 首曲目`" />
            <Transition name="sync-interval">
              <div v-show="project.sync" class="sync-interval" :inert="!project.sync">
                <div class="overflow-hidden">
                  <StarSliderItem v-model="project.interval" :disabled="!project.sync" title="同步间隔" :min="5" :max="60" :step="5" :value-label="`${project.interval} 分钟`" />
                </div>
              </div>
            </Transition>
          </StarGroup>
        </template>
      </template>
    </PagePreview>
  </Spec>
  <Spec id="collections" title="大规模集合与多交互列表" note="实际列表项的主操作与尾部按钮各自独立，支持长按选择；虚拟列表只渲染可见范围和缓冲区。">
    <div class="flex flex-wrap gap-star-md">
      <StarButton size="sm" variant="tonal" @click="virtualList?.scrollToIndex(0)">列表开头</StarButton>
      <StarButton size="sm" variant="quiet" @click="virtualList?.scrollToIndex(4999, 'center')">跳到第 5000 项</StarButton>
      <StarButton size="sm" variant="quiet" @click="virtualList?.scrollToIndex(records.length - 1, 'end')">列表末尾</StarButton>
    </div>
    <p class="text-star-caption text-star-on-surface-variant" aria-live="polite">{{ rowAction }} · 共 {{ records.length.toLocaleString() }} 项</p>
    <StarVirtualList ref="virtualList" :items="records" :item-key="item => item.id" label="万项虚拟列表" class="h-80 rounded-star-card border border-star-outline">
      <template #default="{ item }">
        <StarItem :title="item.title" :subtitle="item.description" :selected="selectedRecord === item.id" interactive long-press @click="selectedRecord = item.id; rowAction = `打开 ${item.title}`" @longpress="selectedRecord = item.id; rowAction = `长按选择 ${item.title}`">
          <template #icon><SiteIcon name="folder" /></template>
          <template #trailing>
            <StarIconButton :label="`操作 ${item.title}`" size="md" @click="rowAction = `独立操作 ${item.title}`"><StarIcon><SiteIcon name="settings" /></StarIcon></StarIconButton>
          </template>
        </StarItem>
      </template>
    </StarVirtualList>
  </Spec>
  <Spec id="images-theme" title="图片与局部主题" note="图片状态与裁剪独立于业务数据；主色、深浅色与派生语义色可运行时配置，并影响局部控件和反馈。">
    <div class="flex flex-wrap gap-star-sm">
      <StarButton variant="tonal" size="sm" @click="imageSrc = previewImage">正常图片</StarButton>
      <StarButton variant="quiet" size="sm" @click="imageSrc = null">空图片</StarButton>
      <StarButton variant="quiet" size="sm" @click="imageSrc = 'data:image/png;base64,invalid'">加载失败</StarButton>
    </div>
    <StarAdaptiveGrid>
      <StarImage :src="imageSrc" alt="通用图像示例" :aspect-ratio="1.6" :shape="StarShapes.input" />
      <StarImage :src="previewImage" alt="方形封面裁剪" :aspect-ratio="1" :shape="StarShapes.card" object-fit="cover" />
      <StarImage :src="previewImage" alt="圆形头像裁剪" :aspect-ratio="1" :shape="StarShapes.pill" />
    </StarAdaptiveGrid>
    <div class="flex flex-wrap items-center gap-star-lg">
      <label class="flex items-center gap-star-sm text-star-label">主题主色 <input v-model="primary" type="color" class="size-star-action-compact" /></label>
      <StarSwitch v-model="dark" label="局部深色主题" />
      <code>{{ primary }}</code>
    </div>
    <StarTheme :colors="scheme" :mode="dark ? 'dark' : 'light'" class="rounded-star-input bg-[var(--star-color-background)] p-star-lg text-[var(--star-color-on-surface)]">
      <div class="space-y-star-md">
        <StarCard>
          <div class="space-y-star-md">
            <StarTextField model-value="局部主题不影响外层页面" label="主题预览" />
            <div class="flex flex-wrap gap-star-sm">
              <StarButton>主要操作</StarButton>
              <StarButton variant="tonal">次要操作</StarButton>
              <StarButton variant="danger">危险操作</StarButton>
            </div>
          </div>
        </StarCard>
        <div class="flex flex-wrap items-center gap-star-md text-star-caption">
          <StarChip variant="brand">主色 {{ scheme.primary }}</StarChip>
          <StarChip>派生选中色 {{ scheme.selectedContainer }}</StarChip>
        </div>
      </div>
    </StarTheme>
  </Spec>
</template>

<style scoped>
@media (prefers-reduced-motion: no-preference) and (forced-colors: none) {
  @supports (backdrop-filter: blur(1px)) {
    /* The inner clip lets the grid shrink to zero even with the slider's padding. */
    .page-preview--glass .sync-interval { display: grid; grid-template-rows: 1fr; }
    .page-preview--glass :is(.sync-interval-enter-active, .sync-interval-leave-active) {
      transition: grid-template-rows .22s cubic-bezier(.2, .8, .3, 1), opacity .16s;
    }
    .page-preview--glass :is(.sync-interval-enter-from, .sync-interval-leave-to) {
      grid-template-rows: 0fr;
      opacity: 0;
    }
  }
}
</style>
