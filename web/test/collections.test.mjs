import assert from 'node:assert/strict'
import { test } from 'node:test'
import { createRenderer, createSSRApp, h, markRaw, nextTick, ref } from 'vue'
import { renderToString } from 'vue/server-renderer'
import { StarAdaptiveGrid, StarItem, StarScaffold, StarVirtualList, starAdaptiveLayouts } from '../dist/index.js'

class HostNode {
  props = {}
  children = []
  parent = null
  scrollTop = 0
  clientWidth = 400
  clientHeight = 160

  constructor(tag, document, text = '') {
    this.tag = tag
    this.ownerDocument = document
    this.text = text
    markRaw(this)
  }

  contains(node) { return this === node || this.children.some(child => child.contains(node)) }
  hasClass(name) { return (this.props.class ?? '').split(' ').includes(name) }
  getBoundingClientRect() { return { height: Number(descendants(this).find(node => 'data-height' in node.props)?.props['data-height'] ?? 64) } }

  matches(selector) {
    if (selector.startsWith('.')) return this.hasClass(selector.slice(1))
    if (selector === 'button') return this.tag === 'button'
    if (selector === '[tabindex]') return 'tabindex' in this.props
    return false
  }

  closest(selectors) {
    const list = selectors.split(',').map(selector => selector.trim())
    for (let node = this; node; node = node.parent) if (list.some(selector => node.matches(selector))) return node
    return null
  }

  focus() {
    const previous = this.ownerDocument.activeElement
    this.ownerDocument.activeElement = this
    if (previous !== this) {
      if (previous) dispatch(previous, 'Focusout', { relatedTarget: this })
      dispatch(this, 'Focusin', { relatedTarget: previous })
    }
  }
}

function descendants(node) { return node.children.flatMap(child => [child, ...descendants(child)]) }
function byClass(root, name) { return descendants(root).filter(node => node.hasClass(name)) }
function byAttribute(root, name, value) { return descendants(root).find(node => node.props[name] === value) }

function dispatch(node, name, fields = {}) {
  let stopped = false
  const event = {
    target: node,
    currentTarget: node,
    preventDefault() { this.defaultPrevented = true },
    stopPropagation() { stopped = true },
    ...fields
  }
  for (let current = node; current && !stopped; current = current.parent) {
    event.currentTarget = current
    const handlers = current.props[`on${name}`]
    for (const handler of Array.isArray(handlers) ? handlers : handlers ? [handlers] : []) handler(event)
  }
  return event
}

function host() {
  const document = { activeElement: null, body: null }
  const root = new HostNode('body', document)
  document.activeElement = document.body = root

  function detach(node) {
    if (!node.parent) return
    node.parent.children.splice(node.parent.children.indexOf(node), 1)
    node.parent = null
  }

  const renderer = createRenderer({
    createElement: tag => new HostNode(tag, document),
    createText: text => new HostNode('#text', document, text),
    createComment: text => new HostNode('#comment', document, text),
    setText(node, text) { node.text = text },
    setElementText(node, text) {
      for (const child of [...node.children]) detach(child)
      node.text = text
    },
    patchProp(node, key, _, value) { node.props[key] = value },
    insert(node, parent, anchor = null) {
      detach(node)
      node.parent = parent
      parent.children.splice(anchor ? parent.children.indexOf(anchor) : parent.children.length, 0, node)
    },
    remove(node) {
      if (node.contains(document.activeElement)) root.focus()
      detach(node)
    },
    parentNode: node => node.parent,
    nextSibling: node => node.parent?.children[node.parent.children.indexOf(node) + 1] ?? null,
    setScopeId() {}
  })
  return { root, document, renderer }
}

function installResizeObserver(t) {
  const original = globalThis.ResizeObserver
  const instances = []
  class MockResizeObserver {
    targets = new Set()
    disconnected = false
    constructor(callback) { this.callback = callback; instances.push(this) }
    observe(element) { this.targets.add(element) }
    unobserve(element) { this.targets.delete(element) }
    disconnect() { this.disconnected = true; this.targets.clear() }
    deliver(entries) { this.callback(entries) }
    flush() {
      this.deliver([...this.targets].map(target => ({
        target,
        contentRect: { width: target.clientWidth },
        borderBoxSize: [{ blockSize: target.getBoundingClientRect().height }]
      })))
    }
  }
  globalThis.ResizeObserver = MockResizeObserver
  t.after(() => { globalThis.ResizeObserver = original })
  return instances
}

async function tick() { await nextTick(); await nextTick() }

function pointer(node, name, fields = {}) {
  return dispatch(node, name, { pointerId: 1, isPrimary: true, button: 0, clientX: 10, clientY: 10, ...fields })
}

test('StarItem SSR keeps the native main button and trailing controls as siblings', async () => {
  const html = await renderToString(createSSRApp({
    render: () => h(StarItem, { title: 'Song', subtitle: 'Artist', interactive: true, selected: true, arrow: true }, {
      leading: () => h('span', 'S'),
      trailing: () => h('button', { type: 'button', 'aria-label': 'More actions' }, 'More')
    })
  }))
  const button = html.match(/<button[^>]*star-item__main[^>]*>.*?<\/button>/)?.[0]
  assert.ok(button, html)
  assert.match(button, /aria-pressed="true"/)
  assert.match(button, /Song/)
  assert.match(button, /Artist/)
  assert.doesNotMatch(button, /More actions|<button[^>]*>.*<button/)
  assert.match(html, /<\/button><span class="star-item__trailing">(?:<!--\[-->)?<button[^>]*aria-label="More actions"/)
  assert.match(html, /<span class="star-item__arrow" aria-hidden="true">/)
})

test('StarItem main, decoration, trailing control, keyboard and opt-in long-press do not double-activate', async t => {
  t.mock.timers.enable({ apis: ['setTimeout'] })
  const { root, renderer } = host()
  const events = []
  const disabled = ref(false)
  const app = renderer.createApp({
    setup: () => () => h(StarItem, {
      title: 'Song', subtitle: 'Artist', interactive: true, longPress: true, disabled: disabled.value,
      'aria-label': 'Play song', onClick: () => events.push('main'), onLongpress: () => events.push('long')
    }, { trailing: () => [h('span', { 'data-decoration': 'metadata' }, 'HQ'), h('button', { 'data-action': 'more', onClick: () => events.push('more') })] })
  })
  app.mount(root)
  const row = byClass(root, 'star-item')[0]
  const main = byClass(root, 'star-item__main')[0]
  const more = byAttribute(root, 'data-action', 'more')
  const decoration = byAttribute(root, 'data-decoration', 'metadata')
  assert.equal(main.tag, 'button')
  assert.equal(main.props['aria-label'], 'Play song')
  assert.equal(main.props['aria-pressed'], undefined)
  assert.equal(main.contains(more), false)
  assert.equal(row.contains(more), true)

  dispatch(main, 'Click', { detail: 0 })
  dispatch(more, 'Click', { detail: 1 })
  dispatch(decoration, 'Click', { detail: 1 })
  assert.deepEqual(events, ['main', 'more', 'main'])
  pointer(more, 'Pointerdown')
  t.mock.timers.tick(600)
  pointer(more, 'Pointerup')
  assert.deepEqual(events, ['main', 'more', 'main'])

  pointer(main, 'Pointerdown')
  t.mock.timers.tick(499)
  assert.equal(events.length, 3)
  t.mock.timers.tick(1)
  pointer(main, 'Pointerup')
  assert.equal(dispatch(main, 'Click', { detail: 1 }).defaultPrevented, true)
  assert.deepEqual(events, ['main', 'more', 'main', 'long'])

  pointer(main, 'Pointerdown')
  pointer(main, 'Pointermove', { clientY: 40 })
  t.mock.timers.tick(600)
  pointer(main, 'Pointerup')
  dispatch(main, 'Click', { detail: 1 })
  pointer(main, 'Pointerdown')
  pointer(main, 'Pointercancel')
  t.mock.timers.tick(600)
  assert.deepEqual(events, ['main', 'more', 'main', 'long'])

  assert.equal(dispatch(main, 'Keydown', { key: 'F10', shiftKey: true }).defaultPrevented, true)
  dispatch(main, 'Click', { detail: 0 })
  assert.deepEqual(events.slice(-2), ['long', 'main'])

  pointer(main, 'Pointerdown')
  disabled.value = true
  await tick()
  t.mock.timers.tick(600)
  dispatch(main, 'Click', { detail: 0 })
  assert.equal(main.props.disabled, true)
  assert.equal(byClass(root, 'star-item__trailing')[0].props.inert, true)
  assert.deepEqual(events, ['main', 'more', 'main', 'long', 'long', 'main'])
  app.unmount()
})

test('StarAdaptiveGrid follows the provided adaptive context and token values', async t => {
  const observers = installResizeObserver(t)
  const { root, renderer } = host()
  const app = renderer.createApp({
    render: () => h(StarScaffold, {}, { default: () => h(StarAdaptiveGrid, {}, {
      default: ({ layout, width }) => h('article', { 'data-layout': layout.widthClass, 'data-width': width })
    }) })
  })
  app.mount(root)
  const grid = byClass(root, 'star-adaptive-grid')[0]
  const child = descendants(grid).find(node => node.tag === 'article')
  assert.equal(observers.length, 1)
  for (const [width, profile] of [[420, 'compact'], [600, 'medium'], [960, 'expanded']]) {
    observers[0].deliver([{ contentRect: { width } }])
    await tick()
    assert.equal(grid.props['data-star-width-class'], profile)
    assert.deepEqual(grid.props.style, {
      '--star-grid-min-width': `${starAdaptiveLayouts[profile].gridMinWidth}px`,
      '--star-grid-gap': `${starAdaptiveLayouts[profile].gridGap}px`
    })
    assert.equal(child.props['data-layout'], profile)
    assert.equal(child.props['data-width'], width)
  }
  app.unmount()
})

test('StarVirtualList windows a large varied-height list, keeps identity/anchor and supports imperative and keyboard scrolling', async t => {
  const observers = installResizeObserver(t)
  const { root, document, renderer } = host()
  const items = ref(Array.from({ length: 1000 }, (_, id) => ({ id, height: id % 5 === 0 ? 32 : 64 })))
  const list = ref(null)
  const app = renderer.createApp({
    setup: () => () => h(StarVirtualList, {
      ref: list, items: items.value, itemKey: item => item.id, estimatedItemHeight: 64, overscan: 1, label: 'Songs'
    }, {
      default: ({ item, index }) => h('button', { 'data-id': item.id, 'data-height': item.height, 'data-index': index }, `Song ${item.id}`),
      empty: () => h('p', { 'data-empty': true }, 'Empty')
    })
  })
  app.mount(root)
  await tick()
  const viewport = byClass(root, 'star-virtual-list')[0]
  const rows = () => byClass(root, 'star-virtual-list__item')
  const rowOf = id => byAttribute(root, 'data-id', id)?.parent
  const observer = observers[0]
  assert.ok(rows().length >= 3 && rows().length < 10)
  assert.equal(rows()[0].props['aria-setsize'], 1000)
  assert.equal(rows()[0].props['aria-posinset'], 1)
  assert.equal(rowOf(1).props.style.top, '32px')

  list.value.scrollToIndex(500, 'start')
  await tick()
  observer.flush()
  await tick()
  const anchored = rowOf(500)
  assert.ok(anchored)
  assert.ok(rows().length < 10)
  assert.equal(viewport.scrollTop, Number.parseFloat(anchored.props.style.top))
  const previousTop = viewport.scrollTop
  items.value[499].height = 120
  await tick()
  observer.flush()
  await tick()
  assert.equal(rowOf(500), anchored)
  assert.equal(viewport.scrollTop, previousTop + 56)

  items.value.unshift({ id: -1, height: 64 })
  await tick()
  assert.equal(rowOf(500), anchored, 'keyed mounted row remains the same across insertion')
  assert.equal(anchored.props['aria-posinset'], 502)
  assert.equal(viewport.scrollTop, Number.parseFloat(anchored.props.style.top))

  anchored.children.find(node => node.tag === 'button').focus()
  list.value.scrollToIndex(900, 'center')
  await tick()
  observer.flush()
  await tick()
  assert.equal(rowOf(500), anchored, 'focused row stays mounted outside the window')
  assert.ok(rowOf(899))
  assert.ok(rows().length < 12)
  assert.equal(document.activeElement.parent, anchored)

  viewport.focus()
  const endEvent = dispatch(viewport, 'Keydown', { key: 'End' })
  await tick()
  observer.flush()
  await tick()
  assert.equal(endEvent.defaultPrevented, true)
  assert.equal(document.activeElement, rowOf(999))
  assert.equal(rows().at(-1).props['aria-posinset'], 1001)
  viewport.clientHeight = 360
  observer.flush()
  await tick()
  assert.ok(rows().length > 4 && rows().length < 20)

  items.value = []
  await tick()
  assert.equal(rows().length, 0)
  assert.equal(viewport.scrollTop, 0)
  assert.equal(document.activeElement, viewport)
  assert.ok(byAttribute(root, 'data-empty', true))
  app.unmount()
  assert.equal(observer.disconnected, true)
})
