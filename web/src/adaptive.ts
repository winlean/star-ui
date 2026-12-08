import { computed, inject, onBeforeUnmount, onMounted, provide, readonly, ref } from 'vue'
import type { ComputedRef, InjectionKey, Ref } from 'vue'
import { resolveStarAdaptiveLayout } from './generated/tokens'
import type { StarAdaptiveLayout } from './generated/tokens'

export interface StarAdaptiveLayoutContext {
  readonly layout: ComputedRef<StarAdaptiveLayout>
  readonly width: Readonly<Ref<number>>
}

const adaptiveLayoutKey: InjectionKey<StarAdaptiveLayoutContext> = Symbol('star-ui.adaptive-layout')

function createContext(width: Ref<number>): StarAdaptiveLayoutContext {
  return { width: readonly(width), layout: computed(() => resolveStarAdaptiveLayout(width.value)) }
}

export function provideStarAdaptiveLayout(element: Ref<HTMLElement | null>, inherit = false): StarAdaptiveLayoutContext {
  const parent = inherit ? inject(adaptiveLayoutKey, undefined) : undefined
  if (parent) return parent

  const width = ref(0)
  const context = createContext(width)
  let observer: ResizeObserver | undefined

  function measure() {
    if (!element.value) return
    const style = window.getComputedStyle(element.value)
    width.value = element.value.clientWidth - parseFloat(style.paddingLeft) - parseFloat(style.paddingRight)
  }

  onMounted(() => {
    if (!element.value) return
    if (typeof ResizeObserver === 'undefined') {
      measure()
      window.addEventListener('resize', measure)
      return
    }
    observer = new ResizeObserver(([entry]) => { width.value = entry.contentRect.width })
    observer.observe(element.value)
  })
  onBeforeUnmount(() => {
    if (observer) observer.disconnect()
    else if (typeof window !== 'undefined') window.removeEventListener('resize', measure)
  })
  provide(adaptiveLayoutKey, context)
  return context
}

export function useStarAdaptiveLayout(): StarAdaptiveLayoutContext {
  const context = inject(adaptiveLayoutKey, undefined)
  if (context) return context

  const width = ref(0)
  function measure() { width.value = window.innerWidth }
  onMounted(() => {
    measure()
    window.addEventListener('resize', measure)
  })
  onBeforeUnmount(() => window.removeEventListener('resize', measure))
  return createContext(width)
}
