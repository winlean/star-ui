import assert from 'node:assert/strict'
import { test } from 'node:test'
import { StarShapes, vStarShape } from '../dist/index.js'

function host({ enhanced = true, observer = true } = {}) {
  const instances = []
  class MockResizeObserver {
    targets = new Set()
    disconnected = false
    constructor(callback) {
      this.callback = callback
      instances.push(this)
    }
    observe(element, options) {
      assert.deepEqual(options, { box: 'border-box' })
      this.targets.add(element)
    }
    unobserve(element) { this.targets.delete(element) }
    disconnect() { this.disconnected = true }
    resize(element, inlineSize, blockSize) {
      this.callback([{ target: element, borderBoxSize: [{ inlineSize, blockSize }] }])
    }
  }
  const view = {
    ResizeObserver: observer ? MockResizeObserver : undefined,
    CSS: { supports: () => enhanced },
    getComputedStyle: element => element.computed
  }
  function element() {
    const attributes = new Map()
    const properties = new Map()
    return {
      ownerDocument: { defaultView: view },
      computed: {
        direction: 'ltr', writingMode: 'horizontal-tb',
        borderTopWidth: '1px', borderRightWidth: '2px', borderBottomWidth: '1px', borderLeftWidth: '2px',
        paddingTop: '4px', paddingRight: '5px', paddingBottom: '4px', paddingLeft: '5px'
      },
      semanticDirection: 'ltr',
      matches(selector) {
        assert.equal(selector, ':dir(rtl)')
        return this.semanticDirection === 'rtl'
      },
      getAttribute: name => attributes.get(name) ?? null,
      setAttribute: (name, value) => attributes.set(name, value),
      removeAttribute: name => attributes.delete(name),
      style: {
        getPropertyValue: name => properties.get(name) ?? '',
        setProperty: (name, value) => properties.set(name, value),
        removeProperty: name => properties.delete(name)
      }
    }
  }
  return { element, instances }
}

const mount = (el, value) => vStarShape.mounted(el, { value })
const update = (el, value) => vStarShape.updated(el, { value })
const dispose = el => vStarShape.unmounted(el)
const active = el => el.getAttribute('data-star-shape')
const fallback = el => el.getAttribute('data-star-shape-fallback')
const property = (el, name) => el.style.getPropertyValue(`--star-shape-${name}`)
const cssPath = (width, height, shape, direction = 'ltr') => `path("${StarShapes.path(width, height, shape, direction)}")`

test('shares one border-box observer across shapes and releases only when the final target is removed', () => {
  const { element, instances } = host()
  const first = element()
  const second = element()
  mount(first, StarShapes.card)
  mount(second, { shape: StarShapes.input, clipContent: false })
  assert.equal(instances.length, 1)
  const observer = instances[0]
  assert.deepEqual([...observer.targets], [first, second])
  assert.equal(active(first), null)
  assert.equal(fallback(first), '')
  observer.resize(first, 132.625, 40.125)
  observer.resize(second, 192.125, 48.5)
  assert.equal(active(first), 'clip')
  assert.equal(active(second), 'paint')
  assert.equal(property(first, 'path-ltr'), cssPath(132.625, 40.125, StarShapes.card))
  assert.equal(property(second, 'path-ltr'), cssPath(192.125, 48.5, StarShapes.input))
  assert.equal(property(first, 'native-border-left'), '2px')
  assert.equal(property(first, 'native-border-top'), '1px')
  observer.resize(first, 140.25, 25.5)
  assert.equal(property(first, 'path-ltr'), cssPath(140.25, 25.5, StarShapes.card))
  const mask = property(first, 'mask-ltr')
  const svg = decodeURIComponent(mask.match(/^url\("data:image\/svg\+xml,(.*)"\)$/)[1])
  assert.match(svg, /viewBox="0 0 140\.25 25\.5"/)
  assert.ok(svg.includes(`d="${StarShapes.path(140.25, 25.5, StarShapes.card)}"`))
  assert.ok(svg.includes('stroke-width="2" clip-path="url(#shape)"'))
  dispose(first)
  assert.equal(observer.targets.size, 1)
  assert.equal(observer.disconnected, false)
  assert.equal(active(first), null)
  assert.equal(property(first, 'mask-ltr'), '')
  observer.resize(first, 300, 300)
  assert.equal(active(first), null, 'stale measurements are ignored')
  dispose(second)
  assert.equal(observer.targets.size, 0)
  assert.equal(observer.disconnected, true)
})

test('equal shapes reuse SVG masks across hide/show until geometry changes or the last target unmounts', t => {
  const encode = t.mock.method(globalThis, 'encodeURIComponent')
  const masks = () => encode.mock.calls.filter(call => call.arguments[0].startsWith('<svg')).length
  const { element, instances } = host()
  const first = element(), second = element()
  mount(first, StarShapes.card)
  mount(second, { shape: StarShapes.card, clipContent: false })
  const observer = instances[0]
  observer.resize(first, 172, 60)
  observer.resize(second, 172, 60)
  observer.resize(first, 0, 0)
  observer.resize(first, 172, 60)
  assert.equal(masks(), 1)
  assert.equal(property(first, 'mask-ltr'), property(second, 'mask-ltr'))
  assert.equal(active(first), 'clip')
  assert.equal(active(second), 'paint')
  observer.resize(second, 172.5, 60)
  assert.equal(masks(), 2)
  update(first, StarShapes.uneven({ topStart: 6, topEnd: 4, bottomStart: 9, bottomEnd: 9 }))
  assert.equal(masks(), 4)
  assert.notEqual(property(first, 'mask-ltr'), property(first, 'mask-rtl'))
  dispose(first)
  dispose(second)
  mount(first, StarShapes.card)
  instances[1].resize(first, 172, 60)
  assert.equal(masks(), 5, 'the last unmount releases the shared cache')
  dispose(first)
})

test('updates shape and render mode without replacing targets, and supports logical corners in both directions', () => {
  const { element, instances } = host()
  const el = element()
  const uneven = StarShapes.uneven({ topStart: 9, topEnd: 3, bottomEnd: 16, bottomStart: 0 })
  mount(el, uneven)
  assert.equal(property(el, 'radius-top-start'), '9px')
  assert.equal(property(el, 'radius-bottom-end'), '16px')
  el.computed.writingMode = 'vertical-rl'
  el.computed.direction = 'rtl'
  el.semanticDirection = 'rtl'
  const observer = instances[0]
  observer.resize(el, 40, 80)
  assert.equal(property(el, 'path-ltr'), cssPath(80, 40, uneven))
  assert.equal(property(el, 'path-rtl'), cssPath(80, 40, uneven, 'rtl'))
  assert.notEqual(property(el, 'mask-ltr'), property(el, 'mask-rtl'))
  assert.equal(el.getAttribute('data-star-shape-direction'), null, ':dir selects the semantic RTL path')
  el.semanticDirection = 'ltr'
  update(el, { shape: uneven, clipContent: false })
  assert.equal(el.getAttribute('data-star-shape-direction'), 'rtl', 'CSS direction can override semantic direction')
  assert.equal(active(el), 'paint')
  update(el, StarShapes.rounded(6))
  assert.equal(active(el), 'clip')
  assert.equal(property(el, 'path-ltr'), cssPath(80, 40, StarShapes.rounded(6)))
  assert.equal(property(el, 'path-rtl'), 'var(--star-shape-path-ltr)')
  assert.equal(instances.length, 1)
  observer.resize(el, 0, 0)
  assert.equal(active(el), null)
  assert.equal(fallback(el), '')
  observer.resize(el, 30, 60)
  assert.equal(active(el), 'clip')
  assert.equal(property(el, 'path-ltr'), cssPath(60, 30, StarShapes.rounded(6)))
  update(el, false)
  assert.equal(active(el), null)
  assert.equal(fallback(el), null)
  assert.equal(property(el, 'radius-top-start'), '')
  assert.equal(observer.disconnected, true)
  dispose(el)
})

test('reconstructs a border box from padding and border when the observer lacks borderBoxSize', () => {
  const { element, instances } = host()
  const el = element()
  mount(el, StarShapes.card)
  instances[0].callback([{ target: el, contentRect: { width: 100.25, height: 20.5 } }])
  assert.equal(property(el, 'path-ltr'), cssPath(114.25, 30.5, StarShapes.card))
  dispose(el)
})

test('uses native circular radii and rectangles without observing and returns to native rendering when shape changes', () => {
  const { element, instances } = host()
  const el = element()
  mount(el, StarShapes.capsule('circular'))
  assert.equal(instances.length, 0)
  assert.equal(active(el), null)
  assert.ok(Number.parseFloat(property(el, 'radius-top-start')) > 1000)
  update(el, StarShapes.rectangle)
  assert.equal(instances.length, 0)
  assert.equal(property(el, 'radius-top-start'), '0px')
  update(el, StarShapes.card)
  assert.equal(instances.length, 1)
  instances[0].resize(el, 100, 50)
  assert.equal(active(el), 'clip')
  update(el, StarShapes.rounded(12, 'circular'))
  assert.equal(active(el), null)
  assert.equal(instances[0].disconnected, true)
  assert.equal(property(el, 'radius-top-start'), '12px')
  dispose(el)
})

test('keeps a CSS and SSR fallback when exact rendering is unsupported or no DOM is present', () => {
  const shape = StarShapes.uneven({ topStart: 7, topEnd: 13, bottomEnd: 24, bottomStart: 0 })
  for (const options of [{ enhanced: false }, { observer: false }]) {
    const { element, instances } = host(options)
    const el = element()
    mount(el, shape)
    assert.equal(instances.length, 0)
    assert.equal(active(el), null)
    assert.equal(fallback(el), '')
    assert.equal(property(el, 'radius-top-start'), '7px')
    dispose(el)
  }
  assert.deepEqual(vStarShape.getSSRProps({ value: shape }), {
    'data-star-shape-fallback': '',
    style: {
      '--star-shape-radius-top-start': '7px',
      '--star-shape-radius-top-end': '13px',
      '--star-shape-radius-bottom-end': '24px',
      '--star-shape-radius-bottom-start': '0px'
    }
  })
  assert.deepEqual(vStarShape.getSSRProps({ value: null }), {})
  const nonDom = { ownerDocument: {} }
  assert.doesNotThrow(() => mount(nonDom, shape))
  assert.doesNotThrow(() => update(nonDom, false))
  assert.doesNotThrow(() => dispose(nonDom))
})
