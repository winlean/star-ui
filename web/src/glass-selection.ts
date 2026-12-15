import type { ObjectDirective } from 'vue'

// The selected item is the anchor, not the lens. Keep one non-interactive face
// on the scrollable track so it moves with the labels without scroll listeners.
const tracks = new WeakMap<HTMLElement, () => void>()
const selected = ':scope > .star-nav-item[aria-current="page"], :scope > .star-tabs__tab[aria-selected="true"]'

function attach(track: HTMLElement) {
  const view = track.ownerDocument?.defaultView
  if (!view?.ResizeObserver || !view.MutationObserver) return

  const measure = () => {
    const item = track.querySelector<HTMLElement>(selected)
    if (!item || item.matches(':disabled, [aria-disabled="true"]') || !item.offsetWidth || !item.offsetHeight) {
      track.removeAttribute('data-star-selection')
      return
    }
    // Unlike getBoundingClientRect, layout offsets ignore press scale, page
    // transitions and the current scroll position. CSS mirrors inline-start.
    const start = view.getComputedStyle(track).direction === 'rtl'
      ? track.clientWidth - item.offsetLeft - item.offsetWidth : item.offsetLeft
    track.style.setProperty('--star-selection-start', `${start}px`)
    track.style.setProperty('--star-selection-top', `${item.offsetTop}px`)
    track.style.setProperty('--star-selection-width', `${item.offsetWidth}px`)
    track.style.setProperty('--star-selection-height', `${item.offsetHeight}px`)
    track.setAttribute('data-star-selection', '')
  }

  const sizes = new view.ResizeObserver(measure)
  function observeItems() {
    sizes.disconnect()
    sizes.observe(track)
    // Earlier items may move the anchor when a font loads or a label changes.
    for (const item of track.children) sizes.observe(item)
  }
  const changes = new view.MutationObserver(records => {
    if (records.some(record => record.type === 'childList' && record.target === track)) observeItems()
    measure()
  })
  changes.observe(track, {
    childList: true, subtree: true, attributeFilter: ['aria-current', 'aria-selected', 'aria-disabled', 'disabled', 'dir']
  })
  observeItems()
  measure()
  tracks.set(track, () => {
    sizes.disconnect()
    changes.disconnect()
    track.removeAttribute('data-star-selection')
    for (const key of ['start', 'top', 'width', 'height']) track.style.removeProperty(`--star-selection-${key}`)
    tracks.delete(track)
  })
}

export const vGlassSelection: ObjectDirective<HTMLElement, boolean> = {
  mounted(track, { value }) { if (value) attach(track) },
  updated(track, { value, oldValue }) {
    if (value === oldValue) return
    if (value) attach(track)
    else tracks.get(track)?.()
  },
  beforeUnmount(track) { tracks.get(track)?.() }
}
