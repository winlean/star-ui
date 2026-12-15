<script setup lang="ts">
import { computed, h, ref, useId } from 'vue'
import {
  StarButton, StarCheckboxItem, StarContentState, StarDivider, StarGroup, StarIconButton, StarItem,
  StarNavItem, StarProgress, StarShapes, StarSidebar, StarSliderItem, StarSlidingPanel, StarSpinner,
  StarStats, StarSurface, StarSwitchItem, StarText, StarTextField, StarTheme, StarToast, StarTopBar,
  useStarMaterial, vStarShape
} from '@star/ui'
import { starTokens } from '@star/ui/tokens'
import GalleryLinks from './GalleryLinks.vue'
import { pages } from './pages'

defineProps<{ path: string }>()
const emit = defineEmits<{ navigate: [path: string] }>()
const material = useStarMaterial()
const glass = computed(() => material.value === 'liquid-glass')
const toast = ref<InstanceType<typeof StarToast>>()

const design = ['details/containers', 'details/shapes']
const components = ['details/items', 'details/navigation', 'details/feedback']
const itemGroups = [
  { heading: 'Grouped settings', paths: ['settings/general', 'settings/privacy'], dividers: true },
  { heading: 'More examples', paths: ['settings/inputs', 'settings/progress'], dividers: false }
]
const overviewStats = [
  { value: design.length + components.length, label: 'Sections' }, { value: 2, label: 'Materials' }, { value: 3, label: 'Wallpapers' }
]
const navigationStats = [{ value: 12, label: 'Items' }, { value: 3, label: 'Groups' }, { value: '100%', label: 'Complete' }]

const { radius, style } = starTokens.shape.input
const sheetTop = StarShapes.uneven({ topStart: radius, topEnd: radius, bottomEnd: 0, bottomStart: 0 }, style)
const shapes = [
  [['Card', StarShapes.card], ['Button', StarShapes.button], ['Input', StarShapes.input]],
  [['Segment track', StarShapes.segmentTrack], ['Segment', StarShapes.segment], ['Icon badge', StarShapes.iconBadge]],
  [['Navigation', StarShapes.navigationItem], ['Rail', StarShapes.navigationRailItem], ['Brand', StarShapes.brand]],
  [['Pill', StarShapes.pill], ['Sheet top', sheetTop]]
] as const

const CheckIcon = () => h('svg', {
  width: 20, height: 20, viewBox: '0 0 24 24', fill: 'currentColor', 'aria-hidden': true
}, h('path', { d: 'M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z' }))

const editing = ref(false)
const editorId = useId()
const itemName = ref('Item')
const checked = ref(true)
const switched = ref(false)
const level = ref(.5)
const selected = ref(0)
const panelOpen = ref(false)
const panelLabel = computed(() => panelOpen.value ? 'Collapse panel' : 'Expand panel')
</script>

<template>
  <div class="gallery-details" :class="{ 'gallery-details--glass': glass }">
    <template v-if="path === 'details'">
      <StarStats :items="overviewStats" />
      <h2 class="gallery-caption">Design</h2>
      <GalleryLinks :paths="design" @navigate="emit('navigate', $event)" />
      <h2 class="gallery-caption">Components</h2>
      <GalleryLinks :paths="components" @navigate="emit('navigate', $event)" />
    </template>

    <div v-else-if="path === 'details/containers'" class="flex flex-col gap-star-lg">
      <StarSurface v-star-shape="StarShapes.button" tone="transparent" class="accent-surface">
        Surface with continuous-curvature corners
      </StarSurface>
      <StarSurface class="sample-card">
        <StarText as="h2" variant="page-title">Typography</StarText>
        <StarDivider />
        <StarText as="h3" variant="section-title">Section heading</StarText>
        <StarText variant="body">Body text</StarText>
        <StarText variant="caption">Caption</StarText>
      </StarSurface>
      <StarSurface class="sample-card" elevation="floating">
        <StarText as="h2" variant="detail-title">Floating AppCard</StarText>
        <StarDivider />
        <StarTheme mode="light" :colors="{ primary: starTokens.palette.lightSurface }">
          <StarButton class="clear-action" @click="toast?.post('Card clicked')">Custom light accent</StarButton>
        </StarTheme>
      </StarSurface>
    </div>

    <div v-else-if="path === 'details/shapes'" class="flex flex-col gap-star-md">
      <div v-for="row in shapes" :key="row[0][0]" class="flex gap-star-sm">
        <StarSurface v-for="[label, shape] in row" :key="label" v-star-shape="shape" class="shape-sample" :tone="glass ? 'surface' : 'primary'">
          <StarText variant="caption">{{ label }}</StarText>
        </StarSurface>
      </div>
      <div class="flex items-center gap-star-md">
        <StarProgress :value="100" label="Pill track" class="flex-1" />
        <StarText variant="caption">Pill track</StarText>
      </div>
    </div>

    <template v-else-if="path === 'details/items'">
      <StarGroup>
        <StarText as="h2" variant="caption" class="item-heading">Preferences</StarText>
        <StarText as="h3" variant="caption" class="item-heading item-heading--nested">General</StarText>
        <StarItem :title="itemName.trim() ? itemName : 'Item'" subtitle="With icon and action" interactive @click="toast?.post('Item clicked')">
          <template #icon><CheckIcon /></template>
          <template #trailing>
            <StarButton class="clear-action" variant="quiet" :aria-controls="editorId" :aria-expanded="editing" @click="editing = !editing">
              {{ editing ? 'Done' : 'Edit' }}
            </StarButton>
          </template>
        </StarItem>
        <Transition name="editor">
          <div v-show="editing" :id="editorId" class="editor" :inert="!editing">
            <div class="overflow-hidden">
              <StarTextField v-model="itemName" aria-label="Item name" placeholder="Item name" :disabled="!editing" />
            </div>
          </div>
        </Transition>
        <StarDivider inset />
        <StarCheckboxItem v-model="checked" title="Checkbox" subtitle="Selectable" />
        <StarDivider inset />
        <StarSwitchItem v-model="switched" title="Switch" subtitle="Tap to toggle" />
        <StarSliderItem v-model="level" title="Level" step="any" :value-label="`${Math.floor(level * 100)}%`" class="item-level" />
      </StarGroup>
      <template v-for="group in itemGroups" :key="group.heading">
        <h2 class="detail-heading">{{ group.heading }}</h2>
        <StarGroup :dividers="group.dividers">
          <StarItem v-for="target in group.paths" :key="target" :title="pages[target].title" :subtitle="pages[target].caption"
            interactive arrow @click="emit('navigate', target)" />
        </StarGroup>
      </template>
    </template>

    <div v-else-if="path === 'details/navigation'" class="navigation-sample flex flex-col gap-star-md">
      <StarTopBar title="Centered title" :show-divider="false">
        <template #leading>
          <StarIconButton label="Show selection" @click="toast?.post(`Selected: ${selected + 1}`)"><CheckIcon /></StarIconButton>
        </template>
      </StarTopBar>
      <div class="rail-example">
        <StarSidebar collapsed label="Example navigation">
          <StarNavItem v-for="(label, index) in ['One', 'Two', 'Disabled']" :key="label" :label="label"
            variant="rail" :selected="selected === index" :disabled="index === 2" @click="selected = index">
            <template #icon><CheckIcon /></template>
          </StarNavItem>
        </StarSidebar>
        <StarSurface :tone="glass ? 'surface' : 'transparent'" class="current" aria-live="polite">
          <Transition name="current"><span :key="selected">Current: {{ selected + 1 }}</span></Transition>
        </StarSurface>
      </div>
      <h2 class="detail-heading">Detail section</h2>
      <StarStats :items="navigationStats" />
    </div>

    <template v-else-if="path === 'details/feedback'">
      <div class="status-examples flex flex-col items-center gap-star-sm">
        <div class="grid h-[100px] place-items-center">
          <StarSurface :tone="glass ? 'surface' : 'transparent'" class="loading"><StarSpinner /></StarSurface>
        </div>
        <StarContentState state="error" title="Unable to load" description="Try again later.">
          <template #icon>
            <div class="status-icon">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M9 6.4 14.6 12 9 17.6 10.4 19l7-7-7-7z" /></svg>
            </div>
          </template>
          <template #actions><StarButton class="retry" @click="toast?.post('Retrying')">Retry</StarButton></template>
        </StarContentState>
        <StarContentState state="empty" title="No results" description="Change your search">
          <template #icon><div class="status-icon status-icon--empty"><CheckIcon /></div></template>
        </StarContentState>
      </div>
      <h2 class="detail-heading">Sliding panel</h2>
      <StarSlidingPanel v-model="panelOpen" :label="panelLabel" :collapsed-height="starTokens.size.toolbarCompact" class="panel-example">
        <div class="grid h-full place-items-center">Background content</div>
        <!-- The draggable handle is already a native button. Keep it as the only interactive target. -->
        <template #handle><span class="star-button star-button--quiet clear-action">{{ panelLabel }}</span></template>
        <template #panel>Drag vertically or use the button to change the panel state.</template>
      </StarSlidingPanel>
    </template>
    <StarToast ref="toast" />
  </div>
</template>

<style scoped>
.gallery-details { line-height: 1.17; }
.gallery-details .star-stats, .gallery-details :deep(.star-stats__item) { gap: 0; }
.gallery-details--glass .star-stats { padding-block: var(--star-space-md); }
.gallery-details :deep(.star-stats__value) {
  font-size: var(--star-text-detail-title-size);
  font-weight: var(--star-text-detail-title-weight);
}
.gallery-details .clear-action {
  --star-glass-button-tint: .36;
  min-width: var(--star-size-button-min-width);
  padding-inline: var(--star-space-lg);
  font-size: var(--star-text-body-size);
  font-weight: var(--star-text-body-weight);
}
.detail-heading {
  padding-block: var(--star-space-sm);
  font-size: var(--star-text-label-strong-size);
  font-weight: var(--star-text-label-strong-weight);
  color: var(--star-glass-accent-text, var(--star-color-primary));
}
.accent-surface { padding: var(--star-space-lg); background-color: var(--star-color-primary-container); }
.sample-card { display: flex; flex-direction: column; gap: var(--star-space-md); padding: var(--star-space-lg); border-radius: 18px; }
.shape-sample { display: grid; flex: 1; min-width: 0; height: 76px; place-items: center; text-align: center; }
.item-heading {
  padding: var(--star-size-item-vertical-padding) var(--star-space-lg);
  color: var(--star-glass-muted, var(--star-color-on-surface-variant));
}
.item-heading--nested { padding-inline: var(--star-space-xxxl); }
.item-level { margin-top: var(--star-size-item-vertical-padding); }
.editor { display: grid; grid-template-rows: 1fr; }
.editor .star-field { margin: var(--star-space-sm) var(--star-space-lg); }

.rail-example { display: grid; grid-template-columns: var(--star-size-toolbar-compact) 1fr; height: 180px; }
.rail-example .star-sidebar--rail { width: 100%; padding: 0; border: 0; border-radius: var(--star-radius-input); }
.rail-example :deep(.star-sidebar__divider) { display: none; }
.rail-example :deep(.star-sidebar__section) {
  --star-selection-radius: var(--star-radius-pill);
  width: 100%; gap: 0; padding: 0; overflow: visible;
}
.rail-example .star-nav-item--rail {
  width: 100%; min-height: var(--star-size-toolbar-compact); gap: var(--star-space-xs);
  font-size: var(--star-text-micro-size); font-weight: var(--star-text-micro-weight);
}
.navigation-sample .detail-heading { padding-inline: var(--star-adaptive-gutter); }
.current {
  place-self: center;
  display: grid;
  border-radius: var(--star-radius-pill);
  padding: var(--star-space-sm) var(--star-space-lg);
}
.current span { grid-area: 1 / 1; }

.loading { display: grid; border-radius: var(--star-radius-pill); padding: var(--star-space-md); }
.status-examples .star-content-state { min-height: 0; height: auto; padding-block: 0; }
.gallery-details--glass .status-examples .star-content-state { padding-block: var(--star-space-lg); }
.status-icon { display: grid; place-items: center; height: var(--star-size-empty-icon); color: var(--star-glass-muted, var(--star-color-on-surface-disabled)); }
.status-icon--empty { height: var(--star-size-empty-badge); }
.status-examples .retry { min-width: var(--star-size-button-min-width); padding-inline: var(--star-space-lg); font-size: var(--star-text-caption-size); }
.panel-example.star-sliding-panel { height: 220px; background: transparent; }
.panel-example :deep(.star-sliding-panel__toggle) { padding: var(--star-space-sm); }
.panel-example .clear-action { --star-glass-button-tint: .38; }
.panel-example :deep(.star-sliding-panel__body) { padding: var(--star-space-xs) var(--star-space-sm); }

@media (prefers-reduced-motion: no-preference) {
  .editor-enter-active, .editor-leave-active { transition: grid-template-rows .26s cubic-bezier(.4, 0, .2, 1), opacity .19s; }
  .editor-enter-from, .editor-leave-to { grid-template-rows: 0fr; opacity: 0; }
  .gallery-details--glass .current-enter-active, .gallery-details--glass .current-leave-active { transition: opacity .19s cubic-bezier(.4, 0, .2, 1); }
  .current-enter-from, .current-leave-to { opacity: 0; }
}
</style>
