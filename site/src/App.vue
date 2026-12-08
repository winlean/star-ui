<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  StarBadge,
  StarBottomNav,
  StarButton,
  StarCard,
  StarChip,
  StarItem,
  StarNavItem,
  StarProgress,
  StarSidebar,
  StarShapes,
  StarSwitch,
  vStarShape,
  StarTextField
} from '@star/ui'
import * as starUi from '@star/ui'
import SiteIcon from './components/SiteIcon.vue'
import { starTokens, starVar } from '@star/ui/tokens'
import fontLicenseUrl from '@star/ui/font-license.txt?url&no-inline'
import Spec from './components/Spec.vue'
import InteractiveExamples from './components/InteractiveExamples.vue'
import StructureExamples from './components/StructureExamples.vue'
import AdaptiveExamples from './components/AdaptiveExamples.vue'
import StateExamples from './components/StateExamples.vue'
import ShapeExamples from './components/ShapeExamples.vue'
import ApplicationExamples from './components/ApplicationExamples.vue'

const componentCount = Object.entries(starUi).filter(([key, value]) => key.startsWith('Star') && typeof value === 'object' && value !== null && ('setup' in value || 'render' in value)).length

const colorKeys = Object.keys(starTokens.color)
const textRoles = Object.entries(starTokens.text)
const spacing = Object.entries(starTokens.spacing)
const radius = Object.entries(starTokens.radius)

const wrap = ref('')
const search = ref('Star Music')
const invalidEmail = ref('not-an-email')
const wifi = ref(true)
const lyrics = ref(false)
const progress = ref(35)

const selectedNav = ref('媒体库')
const navigationItems = [
  { label: '媒体库', icon: 'music' },
  { label: '文件夹', icon: 'folder' },
  { label: '搜索', icon: 'search' },
  { label: '设置', icon: 'settings' }
]
const nav = [
  { id: 'tokens', label: '令牌' },
  { id: 'colors', label: '语义色' },
  { id: 'typography', label: '字级' },
  { id: 'spacing', label: '间距与圆角' },
  { id: 'shapes', label: '连续曲率形状' },
  { id: 'buttons', label: '按钮' },
  { id: 'chips', label: '标签' },
  { id: 'containers', label: '容器与列表' },
  { id: 'forms', label: '表单' },
  { id: 'fields', label: '输入组件' },
  { id: 'selection', label: '选择与调节' },
  { id: 'dialogs', label: '对话框与底部面板' },
  { id: 'nav', label: '侧栏与底栏' },
  { id: 'primitives', label: '基础控件与表面' },
  { id: 'settings', label: '设置项与分组' },
  { id: 'scaffold', label: '页面骨架与顶部栏' },
  { id: 'adaptive', label: '多平台自适应布局' },
  { id: 'application-shell', label: '应用级页面骨架' },
  { id: 'collections', label: '集合与多交互列表' },
  { id: 'images-theme', label: '图片与局部主题' },
  { id: 'feedback', label: '进度条' },
  { id: 'states', label: '状态反馈' },
  { id: 'details', label: '统计与拖动面板' }
]

const usage = computed(() => ({
  button: '<StarButton variant="primary" size="md">下载</StarButton>',
  chip: '<StarChip variant="brand">WebDAV</StarChip>',
  badge: '<StarBadge tone="hr">HR</StarBadge>',
  card: '<StarCard pad>…</StarCard>',
  item: '<StarItem title="着眼" subtitle="双笙" interactive />',
  field: '<StarTextField v-model="value" label="搜索" placeholder="输入关键词" />',
  switch: '<StarSwitch v-model="on" label="空间效果" />',
  progress: '<StarProgress :value="35" label="缓冲" />',
  nav: '<StarSidebar> … <StarNavItem label="媒体库" selected /> … </StarSidebar>'
}))
</script>

<template>
  <div class="mx-auto flex w-full max-w-6xl gap-star-xxl px-star-lg">
    <aside class="hidden w-44 flex-none py-star-xxl lg:block">
      <div class="sticky top-star-xl flex max-h-[calc(100dvh-40px)] flex-col gap-star-sm overflow-auto pb-star-md">
        <p class="text-star-micro tracking-[0.08em] text-star-on-surface-variant uppercase">目录</p>
        <a
          v-for="item in nav"
          :key="item.id"
          :href="`#${item.id}`"
          class="text-star-label text-star-on-surface-variant no-underline hover:text-star-primary"
        >{{ item.label }}</a>
      </div>
    </aside>

    <main class="min-w-0 flex-1 pb-star-huge">
      <header id="tokens" class="scroll-mt-star-xl pt-star-xxl pb-star-huge">
        <p class="text-star-micro tracking-[0.08em] text-star-primary uppercase">Star UI · 0.1.0</p>
        <h1 class="mt-star-sm text-star-display text-star-on-surface">组件与令牌</h1>
        <p class="mt-star-md max-w-2xl text-star-body text-star-on-surface-variant">
          同一份令牌同时喂给 Compose 与网页：这里展示的每个颜色、字号、圆角都来自
          <code>tokens</code> 模块导出的产物，组件则来自 <code>@star/ui</code>。
        </p>
        <div class="mt-star-lg flex flex-wrap gap-star-sm">
          <StarChip variant="brand">{{ componentCount }} 个组件</StarChip>
          <StarChip>{{ Object.keys(starTokens.palette).length }} 个调色板值</StarChip>
          <StarChip>{{ colorKeys.length }} 个语义色</StarChip>
          <StarChip>{{ textRoles.length }} 个字级</StarChip>
        </div>
        <nav aria-label="组件目录" class="mt-star-lg flex flex-wrap gap-star-md lg:hidden">
          <a v-for="item in nav" :key="item.id" :href="`#${item.id}`" class="text-star-caption text-star-on-surface-variant hover:text-star-primary">{{ item.label }}</a>
        </nav>
      </header>

      <!-- 语义色 -->
      <Spec id="colors" title="语义色" note="浅色主题；深色主题由 [data-theme=dark] 覆盖同名变量。">
        <div class="grid grid-cols-2 gap-star-md sm:grid-cols-3 lg:grid-cols-4">
          <div v-for="key in colorKeys" :key="key">
            <div
              v-star-shape="StarShapes.card"
              class="h-star-folder-badge w-full rounded-star-card border"
              :style="{ background: starVar.color[key as keyof typeof starVar.color], borderColor: 'var(--star-shape-border-color)', '--star-shape-border-color': 'var(--star-color-outline)' }"
            />
            <p class="mt-star-xs text-star-caption text-star-on-surface">{{ key }}</p>
            <p class="text-star-micro text-star-on-surface-variant"><code>{{ starTokens.color[key as keyof typeof starTokens.color] }}</code></p>
          </div>
        </div>
      </Spec>

      <!-- 字级 -->
      <Spec id="typography" title="字级" note="字重与行高随令牌一起导出，网页与 Compose 用同一字体及数值。">
        <div class="flex flex-wrap items-baseline justify-between gap-star-md">
          <div>
            <span class="text-star-detail-title">{{ starTokens.fontFamily }}</span>
            <p class="text-star-caption text-star-on-surface-variant">本软件使用 HarmonyOS Sans 字体 · © Huawei Device Co., Ltd.</p>
          </div>
          <a :href="fontLicenseUrl" target="_blank" rel="noreferrer" class="text-star-caption text-star-primary underline">HarmonyOS Sans 字体许可</a>
        </div>
        <div class="divide-y divide-star-outline/60">
          <div v-for="[name, style] in textRoles" :key="name" class="flex items-baseline justify-between gap-star-md py-star-sm">
            <span :style="{ fontSize: style.size + 'px', fontWeight: style.weight, lineHeight: style.lineHeight ?? 1.3 }">
              {{ name }}
            </span>
            <code>{{ style.size }} / {{ style.weight }}{{ style.lineHeight ? ' / ' + style.lineHeight : '' }}</code>
          </div>
        </div>
      </Spec>

      <!-- 间距与圆角 -->
      <Spec id="spacing" title="间距与圆角" note="间距按 4dp 基准递增；圆角只有固定几档，没有任意值。">
        <div class="space-y-star-sm">
          <div v-for="[name, value] in spacing" :key="name" class="flex items-center gap-star-md">
            <code class="w-16 flex-none">{{ name }}</code>
            <div class="h-star-icon rounded-star-segment bg-star-primary" :style="{ width: value + 'px' }" />
            <code>{{ value }}px</code>
          </div>
        </div>
        <div class="mt-star-xl flex flex-wrap gap-star-md">
          <div v-for="[name, value] in radius" :key="name" class="text-center">
            <div
              v-star-shape="StarShapes[name as keyof typeof starTokens.radius]"
              class="h-star-brand w-star-brand border bg-star-surface"
              :style="{ borderRadius: value, borderColor: 'var(--star-shape-border-color)', '--star-shape-border-color': 'var(--star-color-outline)' }"
            />
            <code>{{ name }}</code>
          </div>
        </div>
      </Spec>

      <ShapeExamples />

      <!-- 按钮 -->
      <Spec id="buttons" title="按钮" note="五种变体、三档尺寸，禁用态与块级按钮同一套令牌。">
        <div class="flex flex-wrap items-center gap-star-md">
          <StarButton>主要</StarButton>
          <StarButton variant="tonal">次要</StarButton>
          <StarButton variant="quiet">描边</StarButton>
          <StarButton variant="danger">危险</StarButton>
          <StarButton variant="text">文字按钮</StarButton>
          <StarButton disabled>禁用</StarButton>
        </div>
        <div class="flex flex-wrap items-end gap-star-md">
          <StarButton size="sm">小号</StarButton>
          <StarButton size="md">中号</StarButton>
          <StarButton size="lg">大号</StarButton>
        </div>
        <div class="max-w-sm">
          <StarButton block>块级按钮</StarButton>
        </div>
        <code>{{ usage.button }}</code>
      </Spec>

      <!-- 标签 -->
      <Spec id="chips" title="标签与徽标" note="胶囊用于标签，直角程度由 radius-pill 决定；徽标用于码率等短标记。">
        <div class="flex flex-wrap items-center gap-star-sm">
          <StarChip>本地文件</StarChip>
          <StarChip variant="brand">WebDAV</StarChip>
          <StarChip selectable :selected="wrap === 'all'" @click="wrap = 'all'">全部</StarChip>
          <StarChip selectable :selected="wrap === 'recent'" @click="wrap = 'recent'">最近添加</StarChip>
        </div>
        <div class="flex flex-wrap items-center gap-star-sm">
          <StarBadge>默认</StarBadge>
          <StarBadge tone="hq">HQ</StarBadge>
          <StarBadge tone="sq">SQ</StarBadge>
          <StarBadge tone="hr">HR</StarBadge>
        </div>
        <code>{{ usage.chip }} · {{ usage.badge }}</code>
      </Spec>

      <!-- 容器与列表 -->
      <Spec id="containers" title="容器与列表" note="卡片承载内容块，列表项对应 Compose 里的 AppItem：前导图、标题、副标题与尾部插槽。">
        <StarCard>
          <p class="text-star-detail-title text-star-on-surface">曲库</p>
          <p class="mt-star-xs text-star-caption text-star-on-surface-variant">3 个音源 · 1,284 首</p>
          <div class="mt-star-md space-y-star-xs">
            <StarItem title="着眼" subtitle="双笙" interactive>
              <template #leading>
                <span class="text-star-label text-star-primary">着</span>
              </template>
              <template #trailing>
                <StarBadge tone="hr">HR</StarBadge>
              </template>
            </StarItem>
            <StarItem title="云中帆" subtitle="双笙" interactive>
              <template #leading>
                <span class="text-star-label text-star-primary">云</span>
              </template>
              <template #trailing>
                <StarBadge tone="sq">SQ</StarBadge>
              </template>
            </StarItem>
            <StarItem title="霜雪千年" subtitle="双笙 / 封茗囧菌" interactive selected>
              <template #leading>
                <span class="text-star-label text-star-on-primary">霜</span>
              </template>
              <template #trailing>
                <StarBadge tone="hq">HQ</StarBadge>
              </template>
            </StarItem>
          </div>
        </StarCard>
        <code>{{ usage.card }} · {{ usage.item }}</code>
      </Spec>

      <!-- 表单 -->
      <Spec id="forms" title="表单" note="输入框与开关；错误态用 error 语义色，不用手写红色。">
        <div class="grid gap-star-lg sm:grid-cols-2">
          <StarTextField v-model="search" label="搜索" hint="支持歌名、歌手与专辑" placeholder="输入关键词" />
          <StarTextField label="只读" model-value="本地 / WebDAV / Navidrome" disabled />
          <StarTextField v-model="invalidEmail" label="邮箱" error="格式不正确" />
          <div class="flex flex-col gap-star-md justify-center">
            <StarSwitch v-model="wifi" label="仅 Wi-Fi 下载" />
            <StarSwitch v-model="lyrics" label="显示歌词翻译" />
            <StarSwitch :model-value="false" label="不可用" disabled />
          </div>
        </div>
        <code>{{ usage.field }} · {{ usage.switch }}</code>
      </Spec>

      <InteractiveExamples />

      <!-- 导航 -->
      <Spec id="nav" title="侧边栏与底部导航" note="展开态 248dp、收起成图标栏 84dp，底部导航每项等宽；点击各导航项切换选中状态。">
        <div class="flex flex-wrap items-start gap-star-xl">
          <div class="h-80 overflow-hidden rounded-star-input border border-star-outline">
            <StarSidebar>
              <template #header>
                <div class="flex items-center gap-star-sm px-star-md">
                  <span class="grid size-star-action-compact place-items-center rounded-star-card bg-star-primary text-star-on-primary">
                    <SiteIcon name="star" filled size="var(--star-size-icon)" />
                  </span>
                  <span class="text-star-label font-semibold text-star-on-surface">Star Music</span>
                </div>
              </template>
              <StarNavItem v-for="item in navigationItems.slice(0, -1)" :key="item.label" :label="item.label" :selected="selectedNav === item.label" @click="selectedNav = item.label">
                <template #icon><SiteIcon :name="item.icon" /></template>
              </StarNavItem>
              <template #footer>
                <StarNavItem label="设置" :selected="selectedNav === '设置'" @click="selectedNav = '设置'">
                  <template #icon><SiteIcon name="settings" /></template>
                </StarNavItem>
              </template>
            </StarSidebar>
          </div>

          <div class="h-80 overflow-hidden rounded-star-input border border-star-outline">
            <StarSidebar collapsed>
              <template #header>
                <span class="grid size-star-action-compact place-items-center rounded-star-card bg-star-primary text-star-on-primary">
                  <SiteIcon name="star" filled size="var(--star-size-icon)" />
                </span>
              </template>
              <StarNavItem v-for="item in navigationItems" :key="item.label" variant="rail" :label="item.label" :selected="selectedNav === item.label" @click="selectedNav = item.label">
                <template #icon><SiteIcon :name="item.icon" /></template>
              </StarNavItem>
            </StarSidebar>
          </div>

          <div class="w-full min-w-0 max-w-sm">
            <div class="overflow-hidden rounded-star-input border border-star-outline">
              <div class="px-star-lg py-star-xl text-star-caption text-star-on-surface-variant">
                当前页面：{{ selectedNav }} · 底部导航
              </div>
              <StarBottomNav>
                <StarNavItem v-for="item in navigationItems" :key="item.label" variant="bottom" :label="item.label" :selected="selectedNav === item.label" @click="selectedNav = item.label">
                  <template #icon><SiteIcon :name="item.icon" /></template>
                </StarNavItem>
              </StarBottomNav>
            </div>
          </div>
        </div>
        <code>{{ usage.nav }}</code>
      </Spec>

      <StructureExamples />

      <AdaptiveExamples />

      <ApplicationExamples />

      <!-- 反馈 -->
      <Spec id="feedback" title="进度条" note="进度条；数值会被夹在 0–100，负值或溢出都不会破样式。">
        <div class="space-y-star-md">
          <StarProgress :value="progress" label="缓冲" />
          <StarProgress :value="0" label="起始" />
          <StarProgress :value="100" label="完成" />
        </div>
        <div class="flex flex-wrap gap-star-sm">
          <StarButton size="sm" variant="quiet" @click="progress = Math.max(0, progress - 15)">-15</StarButton>
          <StarButton size="sm" variant="quiet" @click="progress = Math.min(100, progress + 15)">+15</StarButton>
          <code>{{ progress }}%</code>
        </div>
        <code>{{ usage.progress }}</code>
      </Spec>

      <StateExamples />
    </main>
  </div>
</template>
