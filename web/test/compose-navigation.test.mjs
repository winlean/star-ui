import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import test from 'node:test'
import { transformWithEsbuild } from 'vite'

const source = await readFile(new URL('../src/glass-selection.ts', import.meta.url), 'utf8')
const { code } = await transformWithEsbuild(source, 'glass-selection.ts')
const { vGlassSelection } = await import(`data:text/javascript;base64,${Buffer.from(code).toString('base64')}`)

test('one decorative lens follows unequal labels and rail layout, then releases both observers', () => {
  const properties = new Map()
  const watched = new Set()
  let resize, mutate, selected, active = false, disconnected = false
  const view = {
    getComputedStyle: node => ({ direction: node.dir }),
    ResizeObserver: class {
      constructor(callback) { resize = callback }
      observe(node) { watched.add(node) }
      disconnect() { watched.clear() }
    },
    MutationObserver: class {
      constructor(callback) { mutate = callback }
      observe() {}
      disconnect() { disconnected = true }
    }
  }
  const tab = (offsetLeft, offsetWidth) => ({
    offsetLeft, offsetWidth, offsetTop: 4, offsetHeight: 28,
    matches() { return this.disabled }
  })
  const track = {
    dir: 'ltr', clientWidth: 214, ownerDocument: { defaultView: view },
    children: [tab(4, 54), tab(58, 64), tab(122, 88)],
    querySelector() { return selected },
    style: { setProperty: (key, value) => properties.set(key, value), removeProperty: key => properties.delete(key) },
    setAttribute() { active = true }, removeAttribute() { active = false }
  }
  const box = () => ['start', 'top', 'width', 'height'].map(key => properties.get(`--star-selection-${key}`))
  selected = track.children[0]
  vGlassSelection.mounted(track, { value: false })
  assert.equal(watched.size, 0)
  vGlassSelection.updated(track, { oldValue: false, value: true })
  assert.equal(watched.size, 4)
  assert.deepEqual(box(), ['4px', '4px', '54px', '28px'])
  selected = track.children[2]
  mutate([{ type: 'attributes' }])
  assert.deepEqual(box(), ['122px', '4px', '88px', '28px'])
  track.dir = 'rtl'
  selected.offsetLeft = 4
  resize()
  assert.deepEqual(box(), ['122px', '4px', '88px', '28px'])
  selected.disabled = true
  mutate([{ type: 'attributes' }])
  assert.equal(active, false)
  selected = { ...tab(2, 64), offsetHeight: 60, offsetTop: 124 }
  track.clientWidth = 68
  track.children = [selected]
  mutate([{ type: 'childList', target: track }])
  assert.equal(active, true)
  assert.equal(watched.size, 2)
  assert.deepEqual(box(), ['2px', '124px', '64px', '60px'])
  vGlassSelection.beforeUnmount(track)
  assert.equal(active, false)
  assert.equal(properties.size, 0)
  assert.equal(watched.size, 0)
  assert.equal(disconnected, true)
})
