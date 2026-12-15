<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  StarContentState, StarGroup, StarItem, StarSearchField, StarSliderItem, StarSwitch,
  StarSwitchItem, StarTabs, StarTextField, useStarGlassSupport, useStarMaterial
} from '@star/ui'
import { pages, paths, wallpapers, type Preferences } from './pages'
import GalleryIcon from './GalleryIcon.vue'
import GalleryLinks from './GalleryLinks.vue'
import GalleryWallpaper from './GalleryWallpaper.vue'
import GalleryAccount from './GalleryAccount.vue'
import GalleryProgress from './GalleryProgress.vue'

const props = defineProps<{ path: string; preferences: Preferences }>()
const emit = defineEmits<{ navigate: [path: string] }>()
const prefs = props.preferences
const support = useStarGlassSupport()
const material = useStarMaterial()
const glass = computed({
  get: () => material.value === 'liquid-glass',
  set: enabled => { prefs.material = enabled ? 'liquid-glass' : 'classic' }
})
const displayName = computed(() => {
  const name = prefs.name.trim()
  if (!prefs.showName || !name) return 'Private'
  return prefs.initialsOnly ? Array.from(name)[0].toUpperCase() : name
})
const search = ref('')
const query = computed(() => search.value.trim().toLowerCase())
const matches = computed(() => paths.filter(key => key.startsWith('settings/') &&
  `${pages[key].title} ${pages[key].caption}`.toLowerCase().includes(query.value)))
const isPreference = (key: string) => key === 'settings/general' || key === 'settings/privacy'
const options = computed(() => matches.value.filter(isPreference))
const controls = computed(() => matches.value.filter(key => !isPreference(key)))
const value = ref(''), name = ref('')
const checked = ref(true), compact = ref(false)
const tab = ref(0)
const tabs = [{ value: 0, label: 'All' }, { value: 1, label: 'Active' }, { value: 2, label: 'Disabled', disabled: true }]
</script>

<template>
  <div>
    <template v-if="path === 'settings'">
      <StarSearchField v-model="search" placeholder="Search settings" aria-label="Search settings" />
      <StarContentState v-if="!matches.length" class="no-results" state="empty" title="No results" description="Try another setting" />
      <template v-if="options.length">
        <h2 class="gallery-caption">Preferences</h2>
        <GalleryLinks :paths="options" @navigate="emit('navigate', $event)" />
      </template>
    </template>
    <fieldset v-if="path === 'settings/general'" class="previews" aria-label="Wallpaper">
      <label v-for="{ label, value: index } in wallpapers" :key="index" class="wallpaper-option">
        <input v-model="prefs.wallpaper" class="sr-only" type="radio" name="wallpaper" :value="index" />
        <GalleryWallpaper :index="index" preview class="preview" />
        <span>{{ label }}</span>
      </label>
    </fieldset>
    <template v-if="path === 'settings/general' || (path === 'settings' && !query)">
      <h2 class="gallery-caption">Appearance</h2>
      <StarGroup dividers>
        <StarSwitchItem v-model="glass" title="Liquid Glass" :disabled="support === 'classic'"
          :subtitle="support === 'classic' ? 'Check your browser or display settings' : 'Apply to all pages'" />
        <StarSwitchItem v-model="prefs.dark" title="Dark mode" />
      </StarGroup>
    </template>
    <template v-if="path === 'settings'">
      <template v-if="controls.length">
        <h2 class="gallery-caption">Controls</h2>
        <GalleryLinks :paths="controls" @navigate="emit('navigate', $event)" />
      </template>
      <template v-if="!query">
        <h2 class="gallery-caption">Profile</h2>
        <StarGroup>
          <StarItem interactive arrow :title="displayName" subtitle="Edit name and visibility" @click="emit('navigate', 'settings/privacy')" />
        </StarGroup>
      </template>
    </template>
    <template v-else-if="path === 'settings/general'">
      <h2 class="gallery-caption">Wallpaper</h2>
      <StarGroup dividers>
        <StarSwitchItem v-model="prefs.waves" title="Background waves" :disabled="!glass"
          :subtitle="glass ? wallpapers[prefs.wallpaper].label : 'Available in Liquid Glass'" />
        <StarSliderItem v-model="prefs.intensity" title="Colour intensity" :value-label="`${Math.round(prefs.intensity * 100)}%`" step="any" :disabled="!glass" />
      </StarGroup>
    </template>
    <template v-else-if="path === 'settings/privacy'">
      <StarGroup class="profile">
        <GalleryIcon path="settings/privacy" badge />
        <h2>{{ displayName }}</h2>
        <span>Profile preview</span>
      </StarGroup>
      <h2 class="gallery-caption">Profile visibility</h2>
      <StarGroup dividers>
        <StarSwitchItem v-model="prefs.showName" title="Show display name" subtitle="Visible on the settings page" />
        <StarSwitchItem v-model="prefs.initialsOnly" title="Use initial only" :disabled="!prefs.showName" />
      </StarGroup>
      <h2 class="gallery-caption">Profile</h2>
      <StarGroup class="gallery-form">
        <StarTextField :model-value="prefs.showName ? prefs.name : ''" label="Display name" placeholder="Private" :disabled="!prefs.showName"
          @update:model-value="prefs.name = $event" />
      </StarGroup>
    </template>
    <template v-else-if="path === 'settings/inputs'">
      <div class="form-examples">
        <StarSearchField v-model="search" placeholder="Search" aria-label="Search" />
        <StarTextField v-model="value" placeholder="Text input" aria-label="Text input" />
        <StarTextField model-value="Editable selection" aria-label="Editable selection" read-only />
        <StarTextField v-model="name" label="Name" variant="outlined" />
        <StarTextField model-value="Invalid" label="Code" variant="outlined" error="Invalid code" class="code-example" @beforeinput.prevent />
        <StarTextField model-value="Invalid" aria-label="Invalid" aria-invalid="true" disabled />
        <div class="switches">
          <StarSwitch v-model="checked" aria-label="Default switch" />
          <StarSwitch v-model="compact" compact aria-label="Compact switch" />
          <StarSwitch disabled aria-label="Disabled switch" />
        </div>
        <StarTabs v-model="tab" :items="tabs" label="Filter" />
      </div>
      <GalleryAccount />
    </template>
    <template v-else-if="path === 'settings/progress'">
      <h2 class="gallery-caption">Sliders and indicators</h2>
      <StarGroup class="gallery-form"><GalleryProgress /></StarGroup>
    </template>
  </div>
</template>

<style scoped>
.no-results { margin-top: var(--star-space-xxl); }
.previews { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: var(--star-space-md); }
.wallpaper-option {
  position: relative; display: grid; place-items: end center; cursor: pointer;
  overflow: hidden; height: 128px; padding-bottom: var(--star-space-md); border-radius: 18px;
}
.wallpaper-option span {
  position: relative; border-radius: var(--star-radius-pill); font-size: var(--star-text-caption-size);
  padding: 5px 10px; background: var(--star-glass-surface, var(--star-color-surface));
  box-shadow: var(--star-glass-edge, none); backdrop-filter: var(--star-glass-frost, none);
}
.wallpaper-option::after { content: ''; position: absolute; inset: 0; border: 2px solid var(--star-color-primary); border-radius: inherit; opacity: 0; }
.wallpaper-option:has(:checked)::after { opacity: 1; }
.wallpaper-option:has(:focus-visible) { outline: 2px solid var(--star-color-on-surface); outline-offset: 2px; }
@media (prefers-reduced-motion: no-preference) {
  [data-star-material="liquid-glass"] .wallpaper-option { transition: scale var(--star-glass-spring, .25s); }
  [data-star-material="liquid-glass"] .wallpaper-option:active { scale: .955; }
  [data-star-material="liquid-glass"] .wallpaper-option::after { transition: opacity .19s; }
}
.profile { padding: var(--star-space-xxl); align-items: center; gap: var(--star-space-sm); font-size: var(--star-text-caption-size); }
.profile h2 { max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; font-size: var(--star-text-section-title-size); font-weight: 600; }
.form-examples { display: grid; grid-template-columns: minmax(0, 1fr); gap: var(--star-space-md); }
/* The outlined example announces its error through aria-describedby, not a second caption. */
.code-example :deep(.star-field__hint) { position: absolute; inline-size: 1px; block-size: 1px; clip-path: inset(50%); overflow: hidden; }
.form-examples > .star-field--filled:not(.star-search-field) { margin-top: var(--star-size-border); }
.switches { display: flex; align-items: center; gap: var(--star-space-lg); min-height: 48px; }
</style>
