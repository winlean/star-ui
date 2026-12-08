<script setup lang="ts" generic="Item, Key extends string | number">
import { computed, nextTick, onBeforeUnmount, onMounted, onUpdated, ref, shallowRef, watch } from 'vue'
import type { ComponentPublicInstance } from 'vue'
import { starTokens } from '../generated/tokens'

type Alignment = 'start' | 'center' | 'end' | 'nearest'
type ListLayout = { keys: Key[]; indices: Map<Key, number>; offsets: number[]; totalHeight: number }

const defaultEstimate = starTokens.size.folderBadge + starTokens.size.itemVerticalPadding * 2
const props = withDefaults(defineProps<{
  items: readonly Item[]
  itemKey: (item: Item) => Key
  estimatedItemHeight?: number
  overscan?: number
  label?: string
}>(), {
  overscan: 4
})

defineSlots<{
  default(props: { item: Item; index: number }): unknown
  empty?(): unknown
}>()

const viewport = ref<HTMLElement | null>(null)
const viewportHeight = ref(0)
const scrollTop = ref(0)
const focusedKey = shallowRef<Key>()
const measured = new Map<Key, number>()
const rowElements = new Map<Key, HTMLElement>()
const elementKeys = new WeakMap<Element, Key>()
let observer: ResizeObserver | undefined
let viewportWidth: number | undefined
let pendingTarget: { key: Key; alignment: Alignment } | undefined

function keysForItems() { return props.items.map(item => props.itemKey(item)) }

function buildLayout(keys: Key[]): ListLayout {
  const requestedEstimate = props.estimatedItemHeight ?? defaultEstimate
  const estimate = Number.isFinite(requestedEstimate) && requestedEstimate > 0 ? requestedEstimate : defaultEstimate
  const indices = new Map<Key, number>()
  const offsets = [0]
  let totalHeight = 0
  for (const [index, key] of keys.entries()) {
    indices.set(key, index)
    totalHeight += measured.get(key) ?? estimate
    offsets.push(totalHeight)
  }
  return { keys, indices, offsets, totalHeight }
}

const layout = shallowRef(buildLayout(keysForItems()))

function indexAt(model: ListLayout, offset: number): number {
  let low = 0
  let high = model.keys.length
  while (low < high) {
    const mid = Math.floor((low + high) / 2)
    if (model.offsets[mid + 1] <= offset) low = mid + 1
    else high = mid
  }
  return Math.min(low, model.keys.length - 1)
}

const visibleRows = computed(() => {
  const model = layout.value
  if (!model.keys.length) return []
  const overscan = Number.isFinite(props.overscan) ? Math.max(0, Math.floor(props.overscan)) : 4
  const first = Math.max(0, indexAt(model, scrollTop.value) - overscan)
  const last = Math.min(model.keys.length - 1, indexAt(model, scrollTop.value + Math.max(0, viewportHeight.value - 0.001)) + overscan)
  const indices = Array.from({ length: last - first + 1 }, (_, index) => first + index)
  const focused = focusedKey.value === undefined ? undefined : model.indices.get(focusedKey.value)
  if (focused !== undefined && (focused < first || focused > last)) {
    indices.push(focused)
    indices.sort((a, b) => a - b)
  }
  return indices.map(index => ({ key: model.keys[index], index, offset: model.offsets[index], item: props.items[index] }))
})

function setScrollTop(offset: number) {
  const target = Math.max(0, Math.min(offset, layout.value.totalHeight - viewportHeight.value))
  scrollTop.value = target
  // Applying the position after the spacer's patch avoids clamping to the previous scroll extent.
  void nextTick(() => {
    if (viewport.value && scrollTop.value === target && Math.abs(viewport.value.scrollTop - target) > 0.5) viewport.value.scrollTop = target
  })
}

function alignedOffset(model: ListLayout, index: number, alignment: Alignment) {
  const start = model.offsets[index]
  const end = model.offsets[index + 1]
  const height = viewportHeight.value
  if (alignment === 'start') return start
  if (alignment === 'center') return (start + end - height) / 2
  if (alignment === 'end') return end - height
  if (start < scrollTop.value && end > scrollTop.value + height) return scrollTop.value
  if (start < scrollTop.value) return start
  if (end > scrollTop.value + height) return Math.min(start, end - height)
  return scrollTop.value
}

function rebuild(keys = layout.value.keys) {
  const previous = layout.value
  const anchorIndex = indexAt(previous, scrollTop.value)
  const anchorKey = previous.keys[anchorIndex]
  const anchorOffset = scrollTop.value - (previous.offsets[anchorIndex] ?? 0)
  const next = layout.value = buildLayout(keys)
  if (pendingTarget) {
    const target = next.indices.get(pendingTarget.key)
    if (target !== undefined) {
      setScrollTop(alignedOffset(next, target, pendingTarget.alignment))
      if (measured.has(pendingTarget.key)) pendingTarget = undefined
      return
    }
    pendingTarget = undefined
  }
  if (!keys.length) { setScrollTop(0); return }
  const nextAnchor = Math.min(next.indices.get(anchorKey) ?? Math.max(0, anchorIndex), keys.length - 1)
  const anchorHeight = next.offsets[nextAnchor + 1] - next.offsets[nextAnchor]
  setScrollTop(next.offsets[nextAnchor] + Math.min(anchorOffset, Math.max(0, anchorHeight - 0.001)))
}

watch([keysForItems, () => props.estimatedItemHeight], ([keys, estimate], [previousKeys, previousEstimate]) => {
  if (estimate === previousEstimate && keys.length === previousKeys.length && keys.every((key, index) => key === previousKeys[index])) return
  const keySet = new Set(keys)
  for (const key of measured.keys()) if (!keySet.has(key)) measured.delete(key)
  if (focusedKey.value !== undefined && !keySet.has(focusedKey.value)) {
    const element = viewport.value
    const row = rowElements.get(focusedKey.value)
    if (element && row?.contains(element.ownerDocument.activeElement)) element.focus({ preventScroll: true })
    focusedKey.value = undefined
  }
  rebuild(keys)
})

function scrollToIndex(index: number, alignment: Alignment = 'nearest') {
  const model = layout.value
  if (!Number.isInteger(index) || index < 0 || index >= model.keys.length) return
  const key = model.keys[index]
  pendingTarget = measured.has(key) ? undefined : { key, alignment }
  setScrollTop(alignedOffset(model, index, alignment))
}

function onScroll() {
  if (!viewport.value) return
  const actual = viewport.value.scrollTop
  if (Math.abs(actual - scrollTop.value) > 0.5) pendingTarget = undefined
  scrollTop.value = actual
}

function setRowElement(key: Key, element: Element | ComponentPublicInstance | null) {
  const current = rowElements.get(key)
  if (current === element) return
  if (current) {
    observer?.unobserve(current)
    elementKeys.delete(current)
    rowElements.delete(key)
  }
  if (element) {
    const row = element as HTMLElement
    rowElements.set(key, row)
    elementKeys.set(row, key)
    observer?.observe(row, { box: 'border-box' })
  }
}

function setMeasurement(key: Key, height: number) {
  if (!Number.isFinite(height) || height <= 0 || !layout.value.indices.has(key) || Math.abs(height - (measured.get(key) ?? 0)) < 0.1) return false
  measured.set(key, height)
  return true
}

function measureRows() {
  let changed = false
  for (const [key, element] of rowElements) changed = setMeasurement(key, element.getBoundingClientRect().height) || changed
  return changed
}

function measureViewport() {
  const element = viewport.value
  if (!element) return false
  const widthChanged = viewportWidth !== undefined && viewportWidth !== element.clientWidth
  viewportWidth = element.clientWidth
  viewportHeight.value = element.clientHeight
  if (widthChanged) measured.clear()
  return widthChanged
}

function resize(entries: readonly ResizeObserverEntry[]) {
  const widthChanged = measureViewport()
  let changed = widthChanged
  if (widthChanged) changed = measureRows() || changed
  for (const entry of entries) {
    const key = elementKeys.get(entry.target)
    if (key === undefined) continue
    const height = entry.borderBoxSize?.[0]?.blockSize ?? entry.target.getBoundingClientRect().height
    changed = setMeasurement(key, height) || changed
  }
  if (changed) rebuild()
  else setScrollTop(scrollTop.value)
}

function onFocusOut(key: Key, event: FocusEvent) {
  if (focusedKey.value === key && !rowElements.get(key)?.contains(event.relatedTarget as Node | null)) focusedKey.value = undefined
}

async function onKeyDown(event: KeyboardEvent) {
  const model = layout.value
  if (!model.keys.length) return
  const key = elementKeys.get(event.target as Element)
  if (event.target !== viewport.value && key === undefined) return
  const index = key === undefined ? indexAt(model, scrollTop.value) : model.indices.get(key)!
  let next: number
  switch (event.key) {
    case 'Home': next = 0; break
    case 'End': next = model.keys.length - 1; break
    case 'ArrowDown': next = Math.min(model.keys.length - 1, index + (key === undefined ? 0 : 1)); break
    case 'ArrowUp': next = Math.max(0, index - (key === undefined ? 0 : 1)); break
    default: return
  }
  event.preventDefault()
  const nextKey = model.keys[next]
  focusedKey.value = nextKey
  scrollToIndex(next)
  await nextTick()
  rowElements.get(nextKey)?.focus({ preventScroll: true })
}

function fallbackMeasure() {
  const widthChanged = measureViewport()
  const changed = measureRows()
  if (widthChanged || changed) rebuild()
  else setScrollTop(scrollTop.value)
}

onMounted(() => {
  const element = viewport.value!
  const Observer = element.ownerDocument.defaultView?.ResizeObserver ?? globalThis.ResizeObserver
  scrollTop.value = element.scrollTop
  if (Observer) {
    observer = new Observer(resize)
    observer.observe(element)
    for (const row of rowElements.values()) observer.observe(row, { box: 'border-box' })
  } else element.ownerDocument.defaultView?.addEventListener('resize', fallbackMeasure)
  fallbackMeasure()
})

onUpdated(() => { if (!observer) fallbackMeasure() })
onBeforeUnmount(() => {
  observer?.disconnect()
  viewport.value?.ownerDocument.defaultView?.removeEventListener('resize', fallbackMeasure)
  observer = undefined
})

defineExpose({ viewport, scrollToIndex })
</script>

<template>
  <div
    ref="viewport"
    class="star-virtual-list"
    tabindex="0"
    :role="label ? 'region' : undefined"
    :aria-label="label"
    @scroll.passive="onScroll"
    @keydown="onKeyDown"
  >
    <div v-if="items.length" class="star-virtual-list__items" role="list" :style="{ height: `${layout.totalHeight}px` }">
      <div
        v-for="row in visibleRows"
        :key="row.key"
        :ref="element => setRowElement(row.key, element)"
        class="star-virtual-list__item"
        role="listitem"
        :aria-posinset="row.index + 1"
        :aria-setsize="items.length"
        tabindex="-1"
        :style="{ top: `${row.offset}px` }"
        @focusin="focusedKey = row.key"
        @focusout="onFocusOut(row.key, $event)"
      >
        <slot :item="row.item" :index="row.index" />
      </div>
    </div>
    <slot v-else name="empty" />
  </div>
</template>
