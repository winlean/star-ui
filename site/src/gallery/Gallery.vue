<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { StarAdaptiveScaffold, StarButton, StarTheme, StarTopBar, useStarGlassSupport } from '@star/ui'
import { createPreferences, galleryPath, navigation, pages, paths } from './pages'
import GalleryIcon from './GalleryIcon.vue'
import GalleryWallpaper from './GalleryWallpaper.vue'
import GalleryOverview from './GalleryOverview.vue'
import GallerySettings from './GallerySettings.vue'
import GalleryDetails from './GalleryDetails.vue'
import './gallery.css'

const props = defineProps<{ initialPath?: string }>()
const path = ref(galleryPath(props.initialPath ?? (typeof location === 'undefined' ? '' : location.hash)) ?? '')
const selected = computed(() => path.value.split('/')[0])
const overview = computed(() => path.value === '')
const preferences = reactive(createPreferences())
const support = useStarGlassSupport()
const glass = computed(() => support.value !== 'classic' && preferences.material === 'liquid-glass')
const content = ref<HTMLElement>()
const title = ref<HTMLElement>()
const thumb = ref<HTMLElement>()
const showToggle = ref(false)
const scroll = new Map<string, number>()
const focused = new Map<string, HTMLElement>()
const viewport = () => content.value?.closest<HTMLElement>('.star-scaffold__viewport')
const pageUrl = (next: string) => location.pathname + location.search + (next && `#${next}`)
const updateTitle = () => { document.title = `${pages[path.value].title} · Star UI` }

let toggleAt = Infinity
let thumbScale = 0

function updateScroll(top: number) {
  showToggle.value = top >= toggleAt
  // Changing an inherited custom property on the viewport invalidates every glass control.
  if (thumb.value) thumb.value.style.transform = `translateY(${top * thumbScale}px)`
}

function updateViewport() {
  const view = viewport()
  if (!view || !thumb.value) return
  const { clientHeight, scrollHeight } = view
  // LazyColumn's firstVisibleItemIndex excludes the top inset and includes the item gap.
  const demo = overview.value ? content.value?.querySelector<HTMLElement>('#material') : null
  const next = demo?.nextElementSibling
  toggleAt = demo && next instanceof HTMLElement ? next.offsetTop - demo.offsetTop : Infinity
  const travel = scrollHeight - clientHeight
  const height = travel > 0 ? Math.max(36, clientHeight ** 2 / scrollHeight) : 0
  thumbScale = (clientHeight - height) / Math.max(1, travel)
  thumb.value.style.height = `${height}px`
  updateScroll(view.scrollTop)
}

function onScroll(event: Event) {
  updateScroll((event.target as HTMLElement).scrollTop)
}

async function show(next: string) {
  if (path.value === next) return
  const from = path.value
  scroll.set(from, viewport()?.scrollTop ?? 0)
  const active = document.activeElement
  const fromPage = active instanceof HTMLElement && content.value?.contains(active)
  if (fromPage) focused.set(from, active)
  const fromHeader = active?.closest('.star-top-bar--back')
  const keyboard = active?.matches(':focus-visible')
  path.value = next
  showToggle.value = false
  updateTitle()
  await nextTick()
  if (path.value !== next || !content.value) return
  viewport()?.scrollTo(0, scroll.get(next) ?? 0)
  updateViewport()
  if (keyboard && (fromPage || fromHeader || document.activeElement === document.body)) {
    const saved = focused.get(next)
    const back = viewport()?.querySelector<HTMLElement>('.star-scaffold__header .star-top-bar--back button')
    const target = saved?.isConnected ? saved : back ?? content.value
    target.focus({ preventScroll: true })
  }
  if (!glass.value || matchMedia('(prefers-reduced-motion: reduce)').matches) return
  const direction = paths.indexOf(next) < paths.indexOf(from) ? -1 : 1
  const dx = direction * (content.value.matches(':dir(rtl)') ? -24 : 24)
  // Move just the incoming title and page, not the shared navigation or its lens.
  for (const el of [content.value, title.value]) {
    el?.animate([{ transform: `translateX(${dx}px)`, opacity: .35 }, { transform: 'none', opacity: 1 }],
      { duration: 260, easing: 'cubic-bezier(.4,0,.2,1)' })
  }
}

function navigate(next: string) {
  if (next === path.value || !paths.includes(next)) return
  history.pushState('star-gallery', '', pageUrl(next))
  show(next)
}
function back() {
  if (overview.value) return
  if (history.state === 'star-gallery') return history.back()
  const parent = path.value.includes('/') ? selected.value : ''
  history.replaceState(null, '', pageUrl(parent))
  show(parent)
}
function sync() {
  const next = galleryPath(location.hash)
  if (next === undefined) location.reload() // Switch to a legacy documentation fragment.
  else show(next)
}
function key(event: KeyboardEvent) {
  if (event.key === 'Escape' && !event.defaultPrevented && !event.isComposing && !document.querySelector('dialog[open]')) back()
}
let resize: ResizeObserver | undefined
onMounted(() => {
  updateTitle()
  const view = viewport()
  if (view && content.value && typeof ResizeObserver !== 'undefined') {
    resize = new ResizeObserver(updateViewport)
    resize.observe(view)
    resize.observe(content.value)
  }
  window.addEventListener('popstate', sync)
  window.addEventListener('hashchange', sync)
  window.addEventListener('keydown', key)
})
onBeforeUnmount(() => {
  resize?.disconnect()
  window.removeEventListener('popstate', sync)
  window.removeEventListener('hashchange', sync)
  window.removeEventListener('keydown', key)
})
</script>

<template>
  <StarTheme :mode="preferences.dark ? 'dark' : 'light'" :material="preferences.material" class="gallery">
    <GalleryWallpaper v-if="glass" :index="preferences.wallpaper" :waves="preferences.waves" :intensity="preferences.intensity" />
    <StarAdaptiveScaffold class="gallery-shell" label="Main navigation" :items="navigation" :model-value="selected"
      :show-navigation="layout => path === selected || layout.navigation !== 'bottom'"
      @change="navigate" @reselect="navigate" @scroll="onScroll">
      <template #header="{ layout }"><strong class="gallery-brand">{{ layout.navigation === 'sidebar' ? 'Star UI' : '★' }}</strong></template>
      <template #icon="{ item }"><GalleryIcon :path="item.id" /></template>
      <template #topBar>
        <StarTopBar class="gallery-toolbar" :variant="overview ? 'large' : 'center'" :back="!overview" back-label="Back" :show-divider="false" @back="back">
          <template #title><span ref="title" class="gallery-title">{{ pages[path].title }}</span></template>
          <template #expanded><div v-if="overview" class="star-top-bar__large-title">Overview</div></template>
          <template #leading>
            <StarButton v-if="overview && showToggle && support !== 'classic'" variant="text" @click="preferences.material = glass ? 'classic' : 'liquid-glass'">
              {{ glass ? 'Classic' : 'Liquid Glass' }}
            </StarButton>
          </template>
          <template #trailing>
            <StarButton class="gallery-mode" :variant="glass ? 'quiet' : 'text'" @click="preferences.dark = !preferences.dark">{{ preferences.dark ? 'Light' : 'Dark' }}</StarButton>
          </template>
        </StarTopBar>
      </template>
      <main ref="content" tabindex="-1" class="gallery-page" :class="{ 'gallery-page--overview': overview }" :aria-label="pages[path].title">
        <KeepAlive>
          <GalleryOverview v-if="overview" :preferences="preferences" @navigate="navigate" />
          <GallerySettings v-else-if="selected === 'settings'" :key="path" :path="path" :preferences="preferences" @navigate="navigate" />
          <GalleryDetails v-else :key="path" :path="path" @navigate="navigate" />
        </KeepAlive>
      </main>
      <div ref="thumb" class="gallery-scroll-thumb" aria-hidden="true" />
    </StarAdaptiveScaffold>
  </StarTheme>
</template>
