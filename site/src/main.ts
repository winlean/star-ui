import { createApp } from 'vue'
import { galleryPath } from './gallery/pages'
import './style.css'

// Retain existing documentation bookmarks. In docs mode #settings and #details
// are local anchors, not requests to leave the component catalogue.
const docs = new URLSearchParams(location.search).has('docs') || galleryPath(location.hash) === undefined
if (docs) {
  import('./App.vue').then(({ default: App }) => {
    createApp(App).mount('#app')
    document.getElementById(location.hash.slice(1))?.scrollIntoView()
  })
} else {
  document.documentElement.lang = 'en'
  import('./gallery/Gallery.vue').then(({ default: Gallery }) => createApp(Gallery).mount('#app'))
}
