import assert from 'node:assert/strict'
import { test } from 'node:test'
import { createRenderer, h, nextTick, ref } from 'vue'
import { renderToString } from 'vue/server-renderer'
import { StarImage, StarShapes } from '../dist/index.js'

function host(cached = {}) {
  let observed
  let resize
  const document = {
    defaultView: {
      CSS: { supports: () => true },
      getComputedStyle: () => ({
        direction: 'ltr', writingMode: 'horizontal-tb',
        borderTopWidth: '0px', borderRightWidth: '0px', borderBottomWidth: '0px', borderLeftWidth: '0px',
        paddingTop: '0px', paddingRight: '0px', paddingBottom: '0px', paddingLeft: '0px'
      }),
      ResizeObserver: class {
        constructor(callback) { resize = callback }
        observe(node) { observed = node }
        unobserve(node) { if (observed === node) observed = undefined }
        disconnect() {}
      }
    }
  }

  function node(tag, text = '') {
    const styles = new Map()
    return {
      tag, text, ownerDocument: document, parent: null, props: {}, children: [],
      get complete() { return Object.hasOwn(cached, this.props.src) },
      get naturalWidth() { return cached[this.props.src] ?? 0 },
      matches: () => false,
      getAttribute(key) { return this.props[key] ?? null },
      setAttribute(key, value) { this.props[key] = value },
      removeAttribute(key) { delete this.props[key] },
      style: {
        getPropertyValue: key => styles.get(key) ?? '',
        setProperty: (key, value) => styles.set(key, value),
        removeProperty: key => styles.delete(key)
      }
    }
  }

  function detach(n) {
    if (!n.parent) return
    n.parent.children.splice(n.parent.children.indexOf(n), 1)
    n.parent = null
  }

  const root = node('root')
  const renderer = createRenderer({
    createElement: tag => node(tag),
    createText: text => node('#text', text),
    createComment: text => node('#comment', text),
    setText(n, text) { n.text = text },
    setElementText(n, text) {
      for (const child of [...n.children]) detach(child)
      n.text = text
    },
    patchProp(n, key, _, value) { n.props[key] = value },
    insert(n, parent, anchor = null) {
      detach(n)
      n.parent = parent
      parent.children.splice(anchor ? parent.children.indexOf(anchor) : parent.children.length, 0, n)
    },
    remove: detach,
    parentNode: n => n.parent,
    nextSibling: n => n.parent?.children[n.parent.children.indexOf(n) + 1] ?? null,
    setScopeId() {}
  })

  return {
    root, renderer,
    get surface() { return root.children[0] },
    get observed() { return observed },
    resize(width, height) {
      resize([{ target: observed, borderBoxSize: [{ inlineSize: width, blockSize: height }] }])
    }
  }
}

function descendants(node) {
  return node.children.flatMap(child => [child, ...descendants(child)])
}

const img = root => descendants(root).find(node => node.tag === 'img')
const fallback = root => descendants(root).find(node => node.props.class === 'star-image__fallback')
const state = surface => surface.props['data-star-image-state']
const dispatch = (image, event) => image.props[`on${event}`]({ currentTarget: image })

async function tick() {
  await nextTick()
  await nextTick()
}

test('renders native image semantics, options, and a server-safe shape fallback', async () => {
  const html = await renderToString(h(StarImage, {
    src: '/art.png', alt: 'Album art', loading: 'lazy', aspectRatio: '4 / 3',
    objectFit: 'contain', shape: StarShapes.rounded(8)
  }, { loading: () => h('span', 'Loading art') }))
  assert.match(html, /data-star-image-state="loading"/)
  assert.match(html, /data-star-shape-fallback/)
  assert.match(html, /--star-shape-radius-top-start:8px/)
  assert.match(html, /aspect-ratio:4 \/ 3/)
  assert.match(html, /<img[^>]*src="\/art\.png"[^>]*alt="Album art"[^>]*loading="lazy"/)
  assert.match(html, /object-fit:contain/)
  assert.match(html, /<div class="star-image__fallback" aria-hidden="true">/)
  assert.match(html, /<span>Loading art<\/span>/)

  const missing = await renderToString(h(StarImage, { src: '', alt: '' }))
  assert.match(missing, /data-star-image-state="error"/)
  assert.doesNotMatch(missing, /<img[^>]*\bsrc=/)
  assert.match(missing, /<img[^>]*\balt(?:="")?(?=\s|\/?>)/)
  assert.match(missing, /class="star-image__fallback-icon"/)
})

test('clips native images and fallback content with the shared shape, resets on source changes, and ignores stale events', async () => {
  const ui = host()
  const src = ref('/first.png')
  const shape = ref(StarShapes.card)
  const events = []
  const app = ui.renderer.createApp({
    setup: () => () => h(StarImage, {
      src: src.value, alt: 'Artwork', shape: shape.value,
      aspectRatio: 1, loading: 'eager', onLoad: event => events.push(['load', event.currentTarget.props.src]),
      onError: event => events.push(['error', event.currentTarget.props.src])
    }, {
      loading: () => h('span', 'Pending'),
      error: () => h('span', 'Unavailable')
    })
  })
  app.mount(ui.root)
  await tick()

  assert.equal(state(ui.surface), 'loading')
  assert.equal(ui.observed, ui.surface)
  ui.resize(96, 96)
  assert.equal(ui.surface.getAttribute('data-star-shape'), 'clip')
  assert.equal(ui.surface.style.getPropertyValue('--star-shape-path-ltr'), `path("${StarShapes.path(96, 96, StarShapes.card)}")`)
  shape.value = StarShapes.rounded(10)
  await tick()
  assert.equal(ui.surface.style.getPropertyValue('--star-shape-path-ltr'), `path("${StarShapes.path(96, 96, shape.value)}")`)
  const first = img(ui.root)
  assert.equal(first.props.alt, 'Artwork')
  assert.equal(first.props.loading, 'eager')
  assert.equal(fallback(ui.root).props['aria-hidden'], 'true')
  assert.equal(descendants(fallback(ui.root)).find(node => node.tag === 'span').text, 'Pending')
  dispatch(first, 'Load')
  await tick()
  assert.equal(state(ui.surface), 'loaded')
  assert.equal(fallback(ui.root), undefined)
  assert.deepEqual(events, [['load', '/first.png']])

  src.value = '/second.png'
  await tick()
  const second = img(ui.root)
  assert.notEqual(second, first)
  assert.equal(state(ui.surface), 'loading')
  dispatch(first, 'Error')
  await tick()
  assert.equal(state(ui.surface), 'loading')
  dispatch(second, 'Error')
  await tick()
  assert.equal(state(ui.surface), 'error')
  assert.equal(img(ui.root).props.alt, 'Artwork')
  assert.equal(descendants(fallback(ui.root)).find(node => node.tag === 'span').text, 'Unavailable')
  assert.deepEqual(events, [['load', '/first.png'], ['error', '/second.png']])

  // A later request for the same source must still ignore callbacks from its earlier image node.
  src.value = '/first.png'
  await tick()
  const third = img(ui.root)
  assert.notEqual(third, first)
  assert.equal(state(ui.surface), 'loading')
  dispatch(first, 'Load')
  await tick()
  assert.equal(state(ui.surface), 'loading')
  dispatch(third, 'Load')
  await tick()
  assert.equal(state(ui.surface), 'loaded')
  assert.deepEqual(events, [['load', '/first.png'], ['error', '/second.png'], ['load', '/first.png']])

  src.value = null
  await tick()
  assert.equal(state(ui.surface), 'error')
  assert.equal(img(ui.root).props.src, undefined)
  assert.equal(descendants(fallback(ui.root)).find(node => node.tag === 'span').text, 'Unavailable')
  app.unmount()
})

test('recognizes already completed images without synthesizing load or error events', async () => {
  const ui = host({ '/cached.png': 160, '/broken.png': 0 })
  const src = ref('/cached.png')
  const events = []
  const app = ui.renderer.createApp({
    setup: () => () => h(StarImage, {
      src: src.value, alt: '', onLoad: () => events.push('load'), onError: () => events.push('error')
    })
  })
  app.mount(ui.root)
  await tick()
  assert.equal(state(ui.surface), 'loaded')
  assert.equal(fallback(ui.root), undefined)
  src.value = '/broken.png'
  await tick()
  assert.equal(state(ui.surface), 'error')
  assert.ok(descendants(fallback(ui.root)).some(node => node.tag === 'svg'))
  assert.deepEqual(events, [])
  app.unmount()
})
