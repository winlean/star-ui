import { onBeforeUnmount, onDeactivated, ref, shallowRef, watch, type ShallowRef } from 'vue'
import { useStarMaterial } from './theme'

// One decorative layer per set of siblings, not a wrapper around the links or buttons.
type Members = ShallowRef<HTMLElement[] | undefined>
const families = new WeakMap<HTMLElement, Map<HTMLElement, Members>>()

function useButtonField(element: () => HTMLElement | undefined) {
  const members: Members = shallowRef()
  watch(element, (el, _, cleanup) => {
    const parent = el?.parentElement
    const view = el?.ownerDocument?.defaultView
    if (!el || !parent || !view?.ResizeObserver) return
    const group = families.get(parent) ?? new Map<HTMLElement, Members>()
    families.set(parent, group)
    group.set(el, members)
    function update() {
      const first = group.values().next().value
      if (first) first.value = Array.from(group.keys())
    }
    update()
    cleanup(() => {
      group.delete(el)
      members.value = undefined
      if (!group.size) families.delete(parent)
      else update()
    })
  }, { flush: 'post' })
  return members
}

// Both button sizes use the same light, pull and liquid bridge. Release outside still cancels the native click.
export function useGlassButton(disabled: () => boolean | undefined) {
  const material = useStarMaterial()
  const element = ref<HTMLElement>()
  const members = useButtonField(() => material.value === 'liquid-glass' && !disabled() ? element.value : undefined)
  let release: (() => void) | undefined
  watch([material, disabled], () => release?.())
  onBeforeUnmount(() => release?.())
  onDeactivated(() => release?.())

  function onPress(event: PointerEvent) {
    if (material.value !== 'liquid-glass' || disabled() || event.button !== 0 || !event.isPrimary) return
    const button = event.currentTarget as HTMLElement
    const view = button.ownerDocument.defaultView
    if (!view || view.matchMedia('(prefers-reduced-motion: reduce)').matches) return
    release?.()
    const rect = button.getBoundingClientRect()
    const extent = Math.max(button.offsetWidth, button.offsetHeight)
    const expansion = Math.min(.08, 12 / extent)
    const limit = extent <= 72 ? 4 + .15 * extent : 10
    const style = button.style
    const controller = new AbortController()
    const options = { signal: controller.signal, passive: true }
    const move = (e: PointerEvent) => {
      if (event.pointerId !== e.pointerId) return
      const x = e.clientX - event.clientX, y = e.clientY - event.clientY
      const pull = limit / (limit * (extent <= 72 ? 1.82 : 3) + Math.hypot(x, y))
      const stretch = (Math.abs(x) - Math.abs(y)) * pull / limit * expansion
      style.setProperty('--star-light-at', `${e.clientX - rect.left}px ${e.clientY - rect.top}px`)
      style.setProperty('--star-pull', `${x * pull}px ${y * pull}px`)
      style.setProperty('--star-stretch', `${1 + expansion + stretch} ${1 + expansion - stretch}`)
    }
    release = () => {
      controller.abort()
      button.removeAttribute('data-star-held')
      for (const key of ['--star-light-at', '--star-pull', '--star-stretch']) style.removeProperty(key)
      release = undefined
    }
    const stop = (e: PointerEvent) => { if (event.pointerId === e.pointerId) release?.() }
    button.setAttribute('data-star-held', '')
    move(event)
    view.addEventListener('pointermove', move, options)
    view.addEventListener('pointerup', stop, options)
    view.addEventListener('pointercancel', stop, options)
    view.addEventListener('blur', release, options)
  }
  return { element, members, onPress }
}
