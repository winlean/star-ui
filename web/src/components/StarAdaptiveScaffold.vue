<script setup lang="ts" generic="Id extends string | number">
import { computed, nextTick, ref, watch } from 'vue'
import { provideStarAdaptiveLayout } from '../adaptive'
import type { StarAdaptiveLayout } from '../generated/tokens'
import type { StarAdaptiveNavigationItem } from '../types'
import StarBottomNav from './StarBottomNav.vue'
import StarNavItem from './StarNavItem.vue'
import StarScaffold from './StarScaffold.vue'
import StarSidebar from './StarSidebar.vue'

type LayoutSlotProps = { layout: StarAdaptiveLayout; width: number }
type NavigationSlotProps = LayoutSlotProps & {
  selectedId: Id
  items: readonly StarAdaptiveNavigationItem<Id>[]
  select(id: Id): void
}

const props = withDefaults(defineProps<{
  modelValue: Id
  items: readonly StarAdaptiveNavigationItem<Id>[] | ((layout: StarAdaptiveLayout) => readonly StarAdaptiveNavigationItem<Id>[])
  showNavigation?: boolean | ((layout: StarAdaptiveLayout) => boolean)
  gutter?: boolean
  scrollbar?: 'auto' | 'always' | 'hidden'
  label?: string
}>(), {
  showNavigation: true,
  gutter: true,
  scrollbar: 'auto',
  label: '主导航'
})

const emit = defineEmits<{
  'update:modelValue': [id: Id]
  change: [id: Id]
  reselect: [id: Id]
  scroll: [event: Event]
}>()

defineSlots<{
  default(props: LayoutSlotProps): unknown
  topBar?(props: LayoutSlotProps): unknown
  icon?(props: { item: StarAdaptiveNavigationItem<Id>; selected: boolean }): unknown
  header?(props: NavigationSlotProps): unknown
  footer?(props: NavigationSlotProps): unknown
  navigation?(props: NavigationSlotProps): unknown
  bottomBar?(props: NavigationSlotProps): unknown
}>()

const root = ref<HTMLElement | null>(null)
const navigation = ref<HTMLElement | null>(null)
const { layout, width } = provideStarAdaptiveLayout(root)
const navigationVisible = computed(() => typeof props.showNavigation === 'function' ? props.showNavigation(layout.value) : props.showNavigation)
const navigationItems = computed(() => typeof props.items === 'function' ? props.items(layout.value) : props.items)
const navigationProps = computed(() => layout.value.navigation === 'bottom'
  ? { label: props.label }
  : { label: props.label, collapsed: layout.value.navigation === 'rail' })
const navigationSlotProps = computed<NavigationSlotProps>(() => ({
  layout: layout.value,
  width: width.value,
  selectedId: props.modelValue,
  items: navigationItems.value,
  select
}))

function select(id: Id) {
  const item = navigationItems.value.find(item => item.id === id)
  if (!item || item.disabled) return
  if (id === props.modelValue) return emit('reselect', id)
  emit('update:modelValue', id)
  emit('change', id)
}

function itemKey(id: Id) { return `${typeof id}:${id}` }

function navigationButtons() {
  return Array.from(navigation.value?.querySelectorAll<HTMLButtonElement>('[data-star-adaptive-nav-item]') ?? [])
}

watch(() => layout.value.navigation, async () => {
  const element = navigation.value
  const document = element?.ownerDocument
  const focused = document?.activeElement
  if (!element || !document || !focused || !element.contains(focused)) return
  const previousId = navigationButtons().find(button => button.contains(focused))?.dataset.starAdaptiveNavItem
  if (previousId === undefined) return

  // Preserve keyboard focus when the side navigation and bottom navigation exchange elements.
  await nextTick()
  if (!element.isConnected || (document.activeElement && document.activeElement !== document.body && document.activeElement !== focused)) return
  const buttons = navigationButtons().filter(button => !button.disabled)
  const next = buttons.find(button => button.dataset.starAdaptiveNavItem === previousId)
    ?? buttons.find(button => button.dataset.starAdaptiveNavItem === itemKey(props.modelValue))
    ?? buttons[0]
  next?.focus({ preventScroll: true })
})
</script>

<template>
  <div
    ref="root"
    class="star-adaptive-scaffold"
    :class="[`star-adaptive-scaffold--${layout.navigation}`, { 'star-adaptive-scaffold--navigation-hidden': !navigationVisible }]"
    :data-star-width-class="layout.widthClass"
    :data-star-navigation="layout.navigation"
  >
    <div v-if="navigationVisible" ref="navigation" class="star-adaptive-scaffold__navigation">
      <component :is="layout.navigation === 'bottom' ? StarBottomNav : StarSidebar" v-bind="navigationProps">
        <template v-if="$slots.header && layout.navigation !== 'bottom'" #header>
          <slot name="header" v-bind="navigationSlotProps" />
        </template>
        <slot name="navigation" v-bind="navigationSlotProps">
          <StarNavItem
            v-for="item in navigationItems"
            :key="item.id"
            :data-star-adaptive-nav-item="itemKey(item.id)"
            :label="item.label"
            :variant="layout.navigation"
            :selected="modelValue === item.id"
            :disabled="item.disabled"
            @click="select(item.id)"
          >
            <template v-if="$slots.icon" #icon>
              <span class="star-adaptive-scaffold__icon" aria-hidden="true">
                <slot name="icon" :item="item" :selected="modelValue === item.id" />
              </span>
            </template>
          </StarNavItem>
        </slot>
        <template v-if="$slots.footer && layout.navigation !== 'bottom'" #footer>
          <slot name="footer" v-bind="navigationSlotProps" />
        </template>
      </component>
    </div>
    <StarScaffold class="star-adaptive-scaffold__content" :gutter="gutter" :scrollbar="scrollbar" @scroll="emit('scroll', $event)">
      <template v-if="$slots.topBar" #topBar>
        <slot name="topBar" :layout="layout" :width="width" />
      </template>
      <slot :layout="layout" :width="width" />
    </StarScaffold>
    <div v-if="$slots.bottomBar" class="star-adaptive-scaffold__bottom-bar">
      <slot name="bottomBar" v-bind="navigationSlotProps" />
    </div>
  </div>
</template>
