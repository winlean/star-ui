<script setup lang="ts">
import { ref } from 'vue'
import {
  StarBottomNav,
  StarCheckboxItem,
  StarChoiceRow,
  StarDivider,
  StarGroup,
  StarIcon,
  StarIconButton,
  StarItem,
  StarNavItem,
  StarScaffold,
  StarScrollArea,
  StarSectionTitle,
  StarSliderItem,
  StarSurface,
  StarSwitchItem,
  StarText,
  StarTheme,
  StarTopBar,
  useStarMaterial
} from '@star/ui'
import PagePreview from './PagePreview.vue'
import SiteIcon from './SiteIcon.vue'
import Spec from './Spec.vue'

const darkMode = ref(false)
const notification = ref(true)
const syncInterval = ref(15)
const setting = ref<'语言与地区' | '关于 Star UI'>()
const languages = ['简体中文', '繁體中文', 'English']
const language = ref(languages[0])
const clock24 = ref(true)
const weekStarts = ['星期一', '星期日'].map(label => ({ label, value: label }))
const weekStart = ref(weekStarts[0].value)
const material = useStarMaterial()
const navIndex = ref(0)
const lastAction = ref('尚未操作')
const shellNav = [
  { title: '概览', icon: 'star' },
  { title: '目录', icon: 'folder' },
  { title: '设置', icon: 'settings' }
]
</script>

<template>
  <Spec id="primitives" title="基础控件与表面" note="从 Compose 的 Text、Icon、Button、Surface、Divider 和 RoundColumn 提取通用构建单元。">
    <div class="grid gap-star-md sm:grid-cols-2">
      <StarSurface tone="container" rounded class="space-y-star-xs p-star-lg">
        <StarText as="h3" variant="detail-title">填充表面</StarText>
        <StarText as="p" variant="caption" tone="muted">适用于承载次级信息。</StarText>
      </StarSurface>
      <StarSurface bordered rounded class="space-y-star-xs p-star-lg">
        <StarText as="h3" variant="detail-title">描边表面</StarText>
        <StarText as="p" variant="caption" tone="muted">适用于独立区域和分组。</StarText>
      </StarSurface>
      <StarSurface elevation="floating" rounded class="space-y-star-xs p-star-lg">
        <StarText as="h3" variant="detail-title">浮动表面</StarText>
        <StarText as="p" variant="caption" tone="muted">轻量阴影展示层次。</StarText>
      </StarSurface>
      <StarSurface tone="primary" rounded class="space-y-star-xs p-star-lg">
        <StarText as="h3" variant="detail-title">强调表面</StarText>
        <StarText as="p" variant="caption">正文采用自动配对的前景色。</StarText>
      </StarSurface>
    </div>
    <StarDivider />
    <div class="min-w-0 space-y-star-sm">
      <StarText as="p" variant="body-medium">正文与强调字重</StarText>
      <StarText as="p" variant="caption" tone="muted">说明文字与次要语义色</StarText>
      <StarText as="p" variant="body" tone="primary">主题色文本</StarText>
      <div class="max-w-56 space-y-star-sm">
        <StarText as="p" variant="body" :max-lines="1">过长的标题会在单行内省略，不会撑开父容器。</StarText>
        <StarText as="p" variant="caption" tone="muted" :max-lines="2">较长的辅助文字也可以限定为两行，超出部分自动省略，保证列表与卡片布局整齐。</StarText>
      </div>
    </div>
    <StarDivider inset />
    <div class="flex flex-wrap items-center gap-star-md">
      <StarIcon size="sm"><SiteIcon name="search" /></StarIcon>
      <StarIcon size="default"><SiteIcon name="folder" /></StarIcon>
      <StarIcon size="lg" tone="primary"><SiteIcon name="star" /></StarIcon>
      <StarIconButton label="打开设置" @click="lastAction = '已点击设置'">
        <StarIcon><SiteIcon name="settings" /></StarIcon>
      </StarIconButton>
      <StarIconButton label="搜索" size="md" @click="lastAction = '已点击搜索'">
        <StarIcon><SiteIcon name="search" /></StarIcon>
      </StarIconButton>
      <StarIconButton label="不可用" disabled>
        <StarIcon><SiteIcon name="star" /></StarIcon>
      </StarIconButton>
      <StarText as="p" variant="caption" tone="muted" aria-live="polite">{{ lastAction }}</StarText>
    </div>
    <code class="block break-words">{{ '<StarSurface tone="container" rounded><StarText>内容</StarText></StarSurface>' }}</code>
  </Spec>

  <Spec id="settings" title="设置项与分组" note="打开「语言与地区」或「关于」查看二级页。返回后保留设置和列表位置，偏好仅在示例内生效。">
    <StarTheme :mode="darkMode ? 'dark' : 'light'">
    <PagePreview id="language-settings" :title="setting" @open="setting = '语言与地区'" @back="setting = undefined">
      <StarScaffold gutter>
        <template #topBar><StarTopBar title="设置" /></template>
        <div class="mx-auto max-w-lg pb-star-lg">
          <StarSectionTitle>通用设置</StarSectionTitle>
          <StarGroup dividers>
            <StarItem title="语言与地区" :subtitle="`${language} · ${clock24 ? '24' : '12'} 小时制`" arrow interactive @click="setting = '语言与地区'">
              <template #icon><SiteIcon name="settings" /></template>
            </StarItem>
            <StarSwitchItem v-model="darkMode" title="深色模式" subtitle="同时应用于设置子页" />
            <StarCheckboxItem v-model="notification" title="通知" subtitle="接收更新提醒" />
            <StarSliderItem v-model="syncInterval" title="同步间隔" :min="5" :max="60" :step="5" :value-label="`${syncInterval} 分钟`" />
            <StarItem title="不可用的设置项" disabled interactive arrow />
          </StarGroup>
          <StarSectionTitle>其他设置</StarSectionTitle>
          <StarGroup>
            <StarItem title="关于" arrow interactive @click="setting = '关于 Star UI'" />
            <StarDivider inset />
            <StarItem title="版本" subtitle="0.1.0" />
          </StarGroup>
        </div>
      </StarScaffold>
      <template #detail>
        <template v-if="setting === '语言与地区'">
          <StarSectionTitle>显示语言</StarSectionTitle>
          <StarGroup dividers>
            <StarItem v-for="name in languages" :key="name" :title="name" :selected="language === name" interactive @click="language = name">
              <template v-if="language === name" #trailing><span aria-hidden="true" class="language-check text-star-primary">✓</span></template>
            </StarItem>
          </StarGroup>
          <StarSectionTitle>日期与时间</StarSectionTitle>
          <StarGroup dividers>
            <StarSwitchItem v-model="clock24" title="24 小时制" :subtitle="clock24 ? '18:30' : '下午 6:30'" />
            <div class="p-star-lg"><StarChoiceRow v-model="weekStart" label="每周第一天" :items="weekStarts" /></div>
          </StarGroup>
        </template>
        <StarGroup v-else dividers>
          <StarItem title="Star UI" subtitle="Compose 与 Vue 组件库">
            <template #icon><SiteIcon name="star" filled /></template>
          </StarItem>
          <StarItem title="版本" subtitle="0.1.0" />
          <StarItem title="主题材质" :subtitle="material === 'liquid-glass' ? '液态玻璃' : '经典'" />
        </StarGroup>
      </template>
    </PagePreview>
    </StarTheme>
    <StarText as="p" variant="caption" tone="muted" aria-live="polite">{{ language }} · 每周从{{ weekStart }}开始 · 同步间隔 {{ syncInterval }} 分钟</StarText>
    <code class="block break-words">{{ '<StarGroup dividers><StarSwitchItem v-model="enabled" title="启用" /></StarGroup>' }}</code>
  </Spec>

  <Spec id="scaffold" title="页面骨架与顶部栏" note="StarScaffold 把顶栏、滚动正文和底栏组合起来；大标题会随着内部滚动自动折叠。">
    <div class="h-96 overflow-hidden rounded-star-input border border-star-outline">
      <StarScaffold gutter>
        <template #topBar>
          <StarTopBar :title="shellNav[navIndex].title" variant="large" back @back="lastAction = '返回'">
            <template #trailing>
              <StarIconButton label="搜索" size="md" @click="lastAction = '搜索'">
                <StarIcon><SiteIcon name="search" /></StarIcon>
              </StarIconButton>
            </template>
          </StarTopBar>
        </template>
        <div class="space-y-star-md py-star-lg">
          <StarGroup dividers>
            <StarItem v-for="n in 10" :key="n" :title="`${shellNav[navIndex].title} ${n}`" subtitle="滚动内容 · 查看顶部栏的折叠效果" />
          </StarGroup>
        </div>
        <template #bottomBar>
          <StarBottomNav label="预览导航">
            <StarNavItem v-for="(item, index) in shellNav" :key="item.title" variant="bottom" :label="item.title" :selected="navIndex === index" @click="navIndex = index">
              <template #icon><SiteIcon :name="item.icon" /></template>
            </StarNavItem>
          </StarBottomNav>
        </template>
      </StarScaffold>
    </div>
    <div class="overflow-hidden rounded-star-input border border-star-outline">
      <StarTopBar title="居中标题" back @back="lastAction = '返回'">
        <template #trailing>
          <StarIconButton label="设置" size="sm" @click="lastAction = '设置'"><StarIcon><SiteIcon name="settings" /></StarIcon></StarIconButton>
        </template>
      </StarTopBar>
      <div class="p-star-md text-star-caption text-star-on-surface-variant">紧凑的普通顶栏，无需滚动容器也能单独使用。</div>
    </div>
    <StarSectionTitle variant="section">独立滚动区域</StarSectionTitle>
    <StarScrollArea label="滚动列表预览" visibility="always" class="h-40 rounded-star-card border border-star-outline p-star-md">
      <div class="space-y-star-sm">
        <StarSurface v-for="n in 6" :key="n" tone="container" rounded class="p-star-md">
          <StarText variant="body">列表内容 {{ n }}</StarText>
        </StarSurface>
      </div>
    </StarScrollArea>
    <code class="block break-words">{{ '<StarScaffold><template #topBar><StarTopBar title="设置" /></template>…</StarScaffold>' }}</code>
  </Spec>
</template>

<style scoped>
@media (forced-colors: none) {
  @supports (backdrop-filter: blur(1px)) {
    .page-preview--glass .language-check {
      display: grid;
      place-items: center;
      width: var(--star-size-icon-default);
      height: var(--star-size-icon-default);
      border-radius: 50%;
      background: var(--star-glass-glint) var(--star-glass-tint);
      box-shadow: var(--star-glass-edge);
      color: var(--star-color-on-primary);
      pointer-events: none;
    }
    @media (prefers-reduced-motion: no-preference) {
      .page-preview--glass .language-check { animation: check-in var(--star-glass-spring); }
    }
  }
}
@keyframes check-in { from { opacity: 0; scale: .65; } }
</style>
