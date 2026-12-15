import type { StarMaterial } from '@star/ui'

type Page = { title: string; caption: string; icon: 'grid' | 'controls' | 'list' | 'lock' | 'text' | 'progress'; color?: string }

// Order is also the direction of the incoming page, as in GalleryPage.
export const pages: Record<string, Page> = {
  '': { title: 'Overview', caption: '', icon: 'grid' },
  'settings': { title: 'Settings', caption: 'Appearance, privacy and controls', icon: 'controls', color: '#3369e6' },
  'details': { title: 'Details', caption: 'Components and layouts', icon: 'grid' },
  'settings/general': { title: 'General', caption: 'Material, colour and wallpaper', icon: 'controls', color: '#3369e6' },
  'settings/privacy': { title: 'Privacy', caption: 'Profile and name visibility', icon: 'lock', color: '#078277' },
  'settings/inputs': { title: 'Inputs', caption: 'Search, text fields and selection', icon: 'text', color: '#854ad4' },
  'settings/progress': { title: 'Progress', caption: 'Sliders and progress indicators', icon: 'progress' },
  'details/containers': { title: 'Containers', caption: 'Typography, surfaces and cards', icon: 'text', color: '#854ad4' },
  'details/shapes': { title: 'Shapes', caption: 'Corner and track presets', icon: 'grid', color: '#3369e6' },
  'details/items': { title: 'Grouped items', caption: 'Settings rows, switches and checkboxes', icon: 'list' },
  'details/navigation': { title: 'Navigation', caption: 'Top bar, rail and detail stats', icon: 'list', color: '#078277' },
  'details/feedback': { title: 'Feedback', caption: 'Loading, error, empty state and sliding panel', icon: 'progress' }
}
export const paths = Object.keys(pages)
export const navigation = paths.filter(path => !path.includes('/')).map(id => ({ id, label: pages[id].title }))
export const wallpapers = ['Iris', 'Lagoon', 'Sunset'].map((label, value) => ({ label, value }))

export function galleryPath(hash: string) {
  const path = hash.replace(/^#/, '')
  return paths.includes(path) ? path : undefined
}

export function createPreferences() {
  return {
    dark: false, material: 'liquid-glass' as StarMaterial, wallpaper: 0, waves: true, intensity: .75,
    name: 'Alex', showName: true, initialsOnly: false
  }
}
export type Preferences = ReturnType<typeof createPreferences>
