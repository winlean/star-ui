import assert from 'node:assert/strict'
import { test } from 'node:test'
import { createRenderer, defineComponent, h, nextTick, onUnmounted, ref } from 'vue'
import { renderToString } from 'vue/server-renderer'
import { StarAdaptiveScaffold, StarScaffold, StarSlidingPanel, resolveStarAdaptiveLayout, starAdaptiveLayouts, useStarAdaptiveLayout } from '../dist/index.js'

class HostNode {
  props = {}
  children = []
  parent = null
  clientHeight = 0
  offsetHeight = 0
  scrollTop = 0
  overflowY = 'visible'

  constructor(tag, document, text = '') {
    this.tag = tag
    this.ownerDocument = document
    this.text = text
  }

  get isConnected() { return this === this.ownerDocument.body || !!this.parent?.isConnected }
  get disabled() { return this.props.disabled === true }
  get dataset() { return { starAdaptiveNavItem: this.props['data-star-adaptive-nav-item'] } }
  get parentElement() { return this.parent }
  contains(node) { return this === node || this.children.some(child => child.contains(node)) }
  focus() { this.ownerDocument.activeElement = this }
  setPointerCapture(pointerId) { this.capturedPointer = pointerId }

  closest(selector) {
    const selectors = selector.split(',').map(part => part.trim())
    for (let node = this; node; node = node.parent) {
      if (selectors.includes(node.tag) || (selectors.includes('[data-star-panel-no-drag]') && Object.hasOwn(node.props, 'data-star-panel-no-drag'))) return node
    }
    return null
  }

  querySelectorAll(selector) {
    return descendants(this).filter(node => Object.hasOwn(node.props, selector.slice(1, -1)))
  }
}

function descendants(node) {
  return node.children.flatMap(child => [child, ...descendants(child)])
}

function host() {
  const document = { activeElement: null, body: null, defaultView: { getComputedStyle: node => ({ overflowY: node.overflowY }) } }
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
    constructor(callback) {
      this.callback = callback
      this.disconnected = false
      instances.push(this)
    }
    observe(element) { this.element = element }
    disconnect() { this.disconnected = true }
    resize(width) {
      assert.equal(this.disconnected, false)
      this.callback([{ target: this.element, contentRect: { width }, borderBoxSize: [{ inlineSize: width + 24 }] }])
    }
  }
  globalThis.ResizeObserver = MockResizeObserver
  t.after(() => { globalThis.ResizeObserver = original })
  return instances
}

const byData = (root, key) => descendants(root).filter(node => Object.hasOwn(node.props, key))
const navItems = root => byData(root, 'data-star-adaptive-nav-item')
const byClass = (root, name) => descendants(root).filter(node => node.props.class?.split(' ').includes(name))
const click = node => node.props.onClick({ preventDefault() {} })

async function tick() {
  await nextTick()
  await nextTick()
}

test('generated profiles resolve exact fractional width-class boundaries', () => {
  for (const [width, profile] of [
    [0, 'compact'], [599.999, 'compact'], [600, 'medium'], [959.999, 'medium'], [960, 'expanded'], [2000, 'expanded']
  ]) assert.equal(resolveStarAdaptiveLayout(width), starAdaptiveLayouts[profile])
})

test('the adaptive scaffold reacts to measured content width, retains content and selection, and restores navigation focus', async t => {
  const observers = installResizeObserver(t)
  const { root, document, renderer } = host()
  const items = [{ id: 'first', label: 'First' }, { id: 'second', label: 'Second' }, { id: 'disabled', label: 'Disabled', disabled: true }]
  const selectedId = ref('first')
  const changes = []
  let pageMounts = 0
  let pageUnmounts = 0

  const Page = defineComponent({
    props: ['slotLayout', 'slotWidth'],
    setup(props) {
      const { width, layout } = useStarAdaptiveLayout()
      const clicks = ref(0)
      pageMounts++
      onUnmounted(() => pageUnmounts++)
      return () => h('button', {
        'data-page': '',
        'data-context-width': width.value,
        'data-context-class': layout.value.widthClass,
        'data-slot-width': props.slotWidth,
        'data-slot-class': props.slotLayout.widthClass,
        onClick: () => clicks.value++
      }, String(clicks.value))
    }
  })

  const app = renderer.createApp({
    setup: () => () => h(StarAdaptiveScaffold, {
      modelValue: selectedId.value,
      items,
      'onUpdate:modelValue': id => { selectedId.value = id },
      onChange: id => changes.push(id),
      label: 'Test navigation'
    }, {
      default: ({ layout, width }) => h(StarScaffold, {}, { default: () => h(Page, { slotLayout: layout, slotWidth: width }) }),
      topBar: ({ layout, width }) => h('header', { 'data-top-bar': layout.widthClass, 'data-width': width }),
      header: ({ layout }) => h('header', { 'data-side-header': layout.widthClass }),
      footer: ({ layout }) => h('footer', { 'data-side-footer': layout.widthClass }),
      icon: ({ item, selected }) => h('svg', { 'data-icon': item.id, 'data-selected': selected })
    })
  })
  app.mount(root)
  assert.equal(observers.length, 1, 'nested StarScaffolds inherit the outer context')
  const observer = observers[0]
  const scaffold = observer.element
  const page = byData(root, 'data-page')[0]
  assert.equal(scaffold.props['data-star-navigation'], 'bottom')
  assert.equal(page.props['data-slot-width'], 0)
  assert.equal(pageMounts, 1)
  click(page)
  await tick()
  assert.equal(page.text, '1')

  const checkProfile = async (width, profile, navigation) => {
    observer.resize(width)
    await tick()
    assert.equal(scaffold.props['data-star-width-class'], profile)
    assert.equal(scaffold.props['data-star-navigation'], navigation)
    assert.deepEqual(byClass(root, 'star-scaffold').map(node => node.props['data-star-width-class']), [profile, profile])
    assert.equal(byData(root, 'data-page')[0], page)
    assert.equal(page.text, '1')
    assert.equal(page.props['data-slot-width'], width)
    assert.equal(page.props['data-context-width'], width)
    assert.equal(page.props['data-slot-class'], profile)
    assert.equal(page.props['data-context-class'], profile)
    const topBar = byData(root, 'data-top-bar')[0]
    assert.equal(topBar.props['data-top-bar'], profile)
    assert.equal(topBar.props['data-width'], width)
    assert.equal(pageMounts, 1)
    assert.equal(pageUnmounts, 0)
    assert.equal(observers.length, 1)
    const nav = descendants(root).find(node => node.tag === 'nav')
    assert.equal(nav.props['aria-label'], 'Test navigation')
    assert.equal(byData(root, 'data-side-header').length, navigation === 'bottom' ? 0 : 1)
    assert.equal(byData(root, 'data-side-footer').length, navigation === 'bottom' ? 0 : 1)
    assert.equal(navItems(root).length, 3)
    assert.equal(navItems(root)[2].disabled, true)
  }

  await checkProfile(599.999, 'compact', 'bottom')
  const buttons = navItems(root)
  click(buttons[2])
  click(buttons[0])
  assert.deepEqual(changes, [])
  click(buttons[1])
  buttons[1].focus()
  await tick()
  assert.equal(selectedId.value, 'second')
  assert.deepEqual(changes, ['second'])
  assert.equal(navItems(root)[1].props['aria-current'], 'page')

  await checkProfile(600, 'medium', 'rail')
  assert.equal(document.activeElement, navItems(root)[1])
  assert.notEqual(document.activeElement, buttons[1])
  assert.equal(byClass(root, 'star-sidebar--rail').length, 1)
  assert.equal(navItems(root)[1].props['aria-current'], 'page')
  const railButton = navItems(root)[1]
  await checkProfile(959.999, 'medium', 'rail')
  await checkProfile(960, 'expanded', 'sidebar')
  assert.equal(navItems(root)[1], railButton)
  assert.equal(document.activeElement, railButton)
  assert.equal(byClass(root, 'star-sidebar--rail').length, 0)

  await checkProfile(599, 'compact', 'bottom')
  assert.equal(document.activeElement, navItems(root)[1])
  assert.equal(navItems(root)[1].props['aria-current'], 'page')
  page.focus()
  await checkProfile(600, 'medium', 'rail')
  assert.equal(document.activeElement, page, 'resizing does not steal focus from page content')

  app.unmount()
  assert.equal(observer.disconnected, true)
  assert.equal(pageUnmounts, 1)
})

test('a standalone StarScaffold measures its own content width and provides context', async t => {
  const observers = installResizeObserver(t)
  const { root, renderer } = host()
  const Probe = defineComponent({
    setup() {
      const { width, layout } = useStarAdaptiveLayout()
      return () => h('span', { 'data-probe-width': width.value, 'data-probe-class': layout.value.widthClass })
    }
  })
  const app = renderer.createApp({ render: () => h(StarScaffold, {}, { default: () => h(Probe) }) })
  app.mount(root)
  assert.equal(observers.length, 1)
  const observer = observers[0]
  assert.equal(observer.element.props['data-star-width-class'], undefined)
  observer.resize(600)
  await tick()
  assert.equal(observer.element.props['data-star-width-class'], 'medium')
  assert.equal(byData(root, 'data-probe-width')[0].props['data-probe-width'], 600)
  observer.resize(960)
  await tick()
  assert.equal(observer.element.props['data-star-width-class'], 'expanded')
  assert.equal(byData(root, 'data-probe-width')[0].props['data-probe-class'], 'expanded')
  app.unmount()
  assert.equal(observer.disconnected, true)
})

test('navigation policies do not remount page or persistent bottom bar across profiles or routes', async t => {
  const observers = installResizeObserver(t)
  const { root, renderer } = host()
  const first = { id: 'first', label: 'First' }
  const second = { id: 'second', label: 'Second' }
  const third = { id: 'third', label: 'Third' }
  const lists = { compact: [first, second], medium: [second], expanded: [third, second, first] }
  const showRouteNavigation = ref(true)
  const selectedId = ref('first')
  const mounts = { page: 0, bar: 0 }
  const Stateful = defineComponent({
    props: ['kind', 'layout', 'width', 'selectedId', 'items'],
    setup(props) {
      const count = ref(0)
      mounts[props.kind]++
      return () => h('button', {
        [`data-${props.kind}`]: props.layout.widthClass,
        'data-width': props.width,
        'data-selected': props.selectedId,
        'data-items': props.items?.map(item => item.id).join(','),
        onClick: () => count.value++
      }, String(count.value))
    }
  })
  const app = renderer.createApp({
    setup: () => () => h(StarAdaptiveScaffold, {
      modelValue: selectedId.value,
      items: layout => lists[layout.widthClass],
      showNavigation: layout => showRouteNavigation.value && layout.widthClass !== 'medium',
      'onUpdate:modelValue': id => { selectedId.value = id }
    }, {
      default: props => h(Stateful, { kind: 'page', ...props }),
      bottomBar: ({ layout, width, selectedId, items }) => h(Stateful, { kind: 'bar', layout, width, selectedId, items })
    })
  })
  app.mount(root)
  const observer = observers[0]
  const scaffold = byClass(root, 'star-adaptive-scaffold')[0]
  const pageScaffold = byClass(root, 'star-adaptive-scaffold__content')[0]
  const page = byData(root, 'data-page')[0]
  const bar = byData(root, 'data-bar')[0]
  const bottomBar = byClass(root, 'star-adaptive-scaffold__bottom-bar')[0]
  assert.ok(bottomBar.parent === scaffold && pageScaffold.parent === scaffold, 'the persistent bar and the page are distinct scaffold regions')
  assert.ok(bottomBar.contains(bar) && pageScaffold.contains(page) && !pageScaffold.contains(bar), 'the persistent bar is outside the page scroll viewport')
  assert.deepEqual(navItems(root).map(item => item.dataset.starAdaptiveNavItem), ['string:first', 'string:second'])
  click(page)
  click(bar)
  click(navItems(root)[1])
  await tick()
  assert.equal(bar.props['data-selected'], 'second')
  const check = async (width, profile, visible, ids) => {
    observer.resize(width)
    await tick()
    assert.equal(byData(root, 'data-page')[0], page)
    assert.equal(byData(root, 'data-bar')[0], bar)
    assert.deepEqual(mounts, { page: 1, bar: 1 })
    assert.equal(page.text, '1')
    assert.equal(bar.text, '1')
    assert.equal(bar.props['data-bar'], profile)
    assert.equal(bar.props['data-width'], width)
    assert.equal(bar.props['data-items'], ids.join(','))
    assert.equal(bar.props['data-selected'], 'second')
    assert.equal(byClass(root, 'star-adaptive-scaffold__navigation').length, visible ? 1 : 0)
    assert.equal(byClass(root, 'star-adaptive-scaffold--navigation-hidden').length, visible ? 0 : 1)
    assert.deepEqual(navItems(root).map(item => item.dataset.starAdaptiveNavItem), visible ? ids.map(id => `string:${id}`) : [])
  }
  await check(600, 'medium', false, ['second'])
  await check(960, 'expanded', true, ['third', 'second', 'first'])
  assert.equal(navItems(root)[1].props['aria-current'], 'page')
  showRouteNavigation.value = false
  await check(960, 'expanded', false, ['third', 'second', 'first'])
  await check(390, 'compact', false, ['first', 'second'])
  showRouteNavigation.value = true
  await check(390, 'compact', true, ['first', 'second'])
  app.unmount()
})

test('custom navigation and side sections receive the selected id, layout, and guarded selection', async t => {
  const observers = installResizeObserver(t)
  const { root, renderer } = host()
  const selectedId = ref(1)
  const changes = []
  const app = renderer.createApp({
    setup: () => () => h(StarAdaptiveScaffold, {
      modelValue: selectedId.value,
      items: layout => layout.navigation === 'bottom'
        ? [{ id: 1, label: 'First' }, { id: 2, label: 'Second' }]
        : [{ id: 2, label: 'Second' }, { id: 3, label: 'Disabled', disabled: true }],
      'onUpdate:modelValue': id => { selectedId.value = id },
      onChange: id => changes.push(id)
    }, {
      default: () => h('main'),
      navigation: ({ layout, width, selectedId, items, select }) => h('div', {
        'data-custom-nav': layout.widthClass, 'data-width': width, 'data-selected': selectedId
      }, [...items.map(item => h('button', { 'data-entry': item.id, onClick: () => select(item.id) }, item.label)),
        h('button', { 'data-entry': 99, onClick: () => select(99) })]),
      header: ({ layout, selectedId }) => h('header', { 'data-custom-header': layout.widthClass, 'data-selected': selectedId }),
      footer: ({ items }) => h('footer', { 'data-custom-footer': items.length })
    })
  })
  app.mount(root)
  assert.equal(navItems(root).length, 0)
  assert.equal(byData(root, 'data-custom-nav')[0].props['data-custom-nav'], 'compact')
  assert.equal(byData(root, 'data-custom-header').length, 0)
  click(byData(root, 'data-entry')[1])
  await tick()
  assert.deepEqual(changes, [2])
  observers[0].resize(960)
  await tick()
  const custom = byData(root, 'data-custom-nav')[0]
  assert.equal(custom.props['data-width'], 960)
  assert.equal(custom.props['data-selected'], 2)
  assert.equal(byData(root, 'data-custom-header')[0].props['data-selected'], 2)
  assert.equal(byData(root, 'data-custom-footer')[0].props['data-custom-footer'], 2)
  for (const button of byData(root, 'data-entry')) click(button)
  assert.deepEqual(changes, [2], 'selected, disabled, and unavailable ids do not emit changes')
  app.unmount()
})

test('collapsed panel controls remain independent of the accessible dragging handle', async () => {
  const { root, document, renderer } = host()
  const expanded = ref(false)
  let plays = 0
  const app = renderer.createApp({
    setup: () => () => h(StarSlidingPanel, {
      label: 'Details', modelValue: expanded.value, collapsedHeight: 60,
      'onUpdate:modelValue': value => { expanded.value = value }
    }, {
      default: () => h('main', { 'data-page-content': '' }),
      collapsed: () => h('button', { 'data-play': '', onClick: () => plays++ }, 'Play'),
      handle: ({ expanded }) => h('span', { 'data-handle-state': expanded }, expanded ? 'Close' : 'Open'),
      panel: ({ collapse }) => h('button', { 'data-close': '', onClick: collapse }, 'Close')
    })
  })
  app.mount(root)
  const panel = byClass(root, 'star-sliding-panel__panel')[0]
  const header = byClass(root, 'star-sliding-panel__header')[0]
  const handle = byClass(root, 'star-sliding-panel__toggle')[0]
  const collapsed = byClass(root, 'star-sliding-panel__collapsed')[0]
  const body = byClass(root, 'star-sliding-panel__body')[0]
  const play = byData(root, 'data-play')[0]
  assert.equal(handle.contains(play), false, 'independent buttons are not nested in the drag/toggle button')
  assert.equal(play.props.onPointerdown, undefined)
  assert.equal(collapsed.props.onPointerdown, undefined)
  assert.equal(handle.props['aria-label'], 'Details')
  assert.equal(handle.props['aria-controls'], body.props.id)
  assert.equal(body.props.inert, true)
  play.focus()
  click(play)
  assert.equal(plays, 1)
  assert.equal(expanded.value, false)
  handle.props.onClick({ detail: 1 })
  await tick()
  assert.equal(expanded.value, true)
  assert.equal(collapsed.props.hidden, true)
  assert.equal(collapsed.props.inert, true)
  assert.equal(body.props.inert, false)
  assert.equal(document.activeElement, handle)
  assert.equal(byData(root, 'data-handle-state')[0].props['data-handle-state'], true)
  click(byData(root, 'data-close')[0])
  await tick()
  assert.equal(expanded.value, false)
  assert.equal(byData(root, 'data-play')[0], play)
  assert.equal(collapsed.props.hidden, false)
  panel.clientHeight = 500
  header.offsetHeight = 60
  const pointer = (name, y, timeStamp) => handle.props[name]({ isPrimary: true, button: 0, pointerId: 1, clientY: y, timeStamp })
  pointer('onPointerdown', 400, 0)
  assert.equal(handle.capturedPointer, 1)
  pointer('onPointermove', 200, 200)
  await tick()
  assert.equal(panel.props.style.transform, 'translateY(240px)')
  pointer('onPointerup', 200, 210)
  handle.props.onClick({ detail: 1 })
  await tick()
  assert.equal(expanded.value, true, 'a drag release does not trigger a second click toggle')
  app.unmount()
})

test('zero-height panel has no hidden tab stop and stays controllable through scoped slots', async () => {
  const { root, document, renderer } = host()
  const app = renderer.createApp({ render: () => h(StarSlidingPanel, { label: 'Details', collapsedHeight: 0 }, {
    default: ({ expand }) => h('button', { 'data-open': '', onClick: expand }),
    panel: ({ collapse }) => h('button', { 'data-close': '', onClick: collapse })
  }) })
  app.mount(root)
  assert.equal(byClass(root, 'star-sliding-panel__toggle').length, 0)
  const content = byClass(root, 'star-sliding-panel__content')[0]
  const body = byClass(root, 'star-sliding-panel__body')[0]
  const open = byData(root, 'data-open')[0]
  const close = byData(root, 'data-close')[0]
  open.focus()
  click(open)
  await tick()
  assert.equal(body.props.inert, false)
  assert.equal(document.activeElement, body)
  close.focus()
  click(close)
  await tick()
  assert.equal(content.props.inert, false)
  assert.equal(document.activeElement, content)
  app.unmount()
})

test('opted-in panel overscroll gives nested scrolling and interactive descendants priority', async () => {
  const { root, renderer } = host()
  const expanded = ref(true)
  const enabled = ref(false)
  const app = renderer.createApp({
    setup: () => () => h(StarSlidingPanel, {
      label: 'Details', modelValue: expanded.value, collapseOnOverscroll: enabled.value,
      'onUpdate:modelValue': value => { expanded.value = value }
    }, { panel: () => h('div', { 'data-nested-scroll': '' }, [h('span', { 'data-scroll-content': '' }), h('button', { 'data-panel-control': '' })]) })
  })
  app.mount(root)
  const panel = byClass(root, 'star-sliding-panel__panel')[0]
  const header = byClass(root, 'star-sliding-panel__header')[0]
  const body = byClass(root, 'star-sliding-panel__body')[0]
  const scroller = byData(root, 'data-nested-scroll')[0]
  const target = byData(root, 'data-scroll-content')[0]
  const control = byData(root, 'data-panel-control')[0]
  panel.clientHeight = 500
  header.offsetHeight = 60
  scroller.overflowY = 'auto'
  body.overflowY = 'auto'
  assert.equal(body.props.onWheel, undefined)
  enabled.value = true
  await tick()
  const wheel = (target, deltaY, timeStamp) => {
    let prevented = false
    body.props.onWheel({ target, deltaY, deltaX: 0, deltaMode: 0, timeStamp, cancelable: true, preventDefault() { prevented = true } })
    return prevented
  }
  scroller.scrollTop = 80
  assert.equal(wheel(target, -500, 0), false)
  scroller.scrollTop = 0
  body.scrollTop = 40
  assert.equal(wheel(target, -500, 20), false)
  body.scrollTop = 0
  assert.equal(wheel(control, -500, 40), false)
  assert.equal(expanded.value, true)
  assert.equal(wheel(target, -50, 60), true)
  assert.equal(wheel(target, -70, 80), true)
  await tick()
  assert.equal(expanded.value, false)
  assert.equal(body.props.onWheel, null)
  assert.equal(body.props.onTouchmove, null)
  expanded.value = true
  await tick()
  const touch = (y, target = scroller) => ({ target, touches: [{ identifier: 1, clientX: 0, clientY: y }], cancelable: true, preventDefault() {} })
  body.props.onTouchstart(touch(0))
  scroller.scrollTop = 80
  body.props.onTouchmove(touch(200))
  assert.equal(expanded.value, true)
  scroller.scrollTop = 0
  body.props.onTouchmove(touch(320))
  await tick()
  assert.equal(expanded.value, false)
  app.unmount()
})

test('adaptive shell and custom panel slots are safe to render on the server', async () => {
  const scaffold = await renderToString(h(StarAdaptiveScaffold, { modelValue: 1, items: [], showNavigation: false }, {
    default: ({ layout }) => h('main', layout.widthClass),
    bottomBar: ({ selectedId }) => h('footer', `Selection ${selectedId}`)
  }))
  assert.match(scaffold, /star-adaptive-scaffold--navigation-hidden/)
  assert.match(scaffold, /<footer>Selection 1<\/footer>/)
  assert.doesNotMatch(scaffold, /<nav\b/)
  const panel = await renderToString(h(StarSlidingPanel, { label: 'Details' }, {
    collapsed: () => h('button', 'Play'), handle: () => h('span', 'Open'), panel: () => h('article', 'Details')
  }))
  assert.match(panel, /<button>Play<\/button>/)
  assert.match(panel, /aria-label="Details"/)
  assert.match(panel, /<article>Details<\/article>/)
})
