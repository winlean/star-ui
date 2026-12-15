import assert from 'node:assert/strict'
import test from 'node:test'
import { createRenderer, h, nextTick, ref } from 'vue'
import { renderToString } from 'vue/server-renderer'
import { StarProgress, StarSliderItem, StarSpinner, StarSwitchItem, StarTextField, StarTheme } from '../dist/index.js'

test('outlined glass fields float a single accessible label and keep validation on the editor', async () => {
  const field = props => h(StarTextField, { label: 'Code', variant: 'outlined', ...props })
  const html = await renderToString(h(StarTheme, { material: 'liquid-glass' }, () => [
    field({ id: 'code', modelValue: 'A', error: 'Invalid' }),
    field({ id: 'empty' }), field({ variant: 'filled' }),
    h(StarTheme, { material: 'classic' }, () => field({ modelValue: 'A' }))
  ]))
  assert.equal(html.match(/star-field--populated/g)?.length, 1)
  assert.equal(html.match(/<fieldset class="star-field__rim" aria-hidden="true"/g)?.length, 2)
  assert.equal(html.match(/<label [^>]*for="code"/g)?.length, 1)
  assert.match(html, /<input [^>]*id="code"[^>]*aria-invalid="true"[^>]*aria-describedby="code-hint"/)
  assert.match(html, /id="code-hint"[^>]*>Invalid</)
})

test('compact and continuous item variants still expose exactly one switch and native range', async () => {
  const html = await renderToString(h(StarTheme, { material: 'liquid-glass' }, () => [
    h(StarSwitchItem, { title: 'Sync', compact: true, modelValue: true }),
    h(StarSliderItem, { title: 'Volume', continuous: true, modelValue: .4, valueLabel: '40%' })
  ]))
  assert.equal(html.match(/role="switch"/g)?.length, 1)
  assert.match(html, /star-switch--compact[^>]*aria-checked="true"/)
  assert.match(html, /star-slider--continuous/)
  assert.equal(html.match(/type="range"/g)?.length, 1)
  assert.match(html, /<input [^>]*aria-valuetext="40%"/)
  assert.match(html, /<span [^>]*star-slider__thumb[^>]*aria-hidden="true"/)
})

test('bars and rings animate jumps of 7.5% or more, never the value announced to assistive technology', async () => {
  // Only patched progressbar attributes matter; no animation timer or browser layout is needed.
  const bars = []
  const renderer = createRenderer({
    createElement: () => ({}),
    patchProp(node, key, _, value) { node[key] = value },
    insert(node, parent) { node.parent = parent; if (node.role === 'progressbar') bars.push(node) },
    parentNode: node => node.parent,
    nextSibling: () => null,
    remove() {}
  })
  const value = ref(42)
  const app = renderer.createApp({ render: () => h('div', [
    h(StarProgress, { value: value.value, indeterminate: value.value === undefined }),
    h(StarSpinner, { value: value.value })
  ]) })
  app.mount({})
  assert.equal(bars.length, 2)
  for (const [next, jumps] of [[43, false], [50.5, true], [50, false], [0, true], [undefined, false], [80, false]]) {
    value.value = next
    await nextTick()
    for (const bar of bars) {
      assert.equal(bar['aria-valuenow'], next)
      assert.equal(bar.class.includes('--jump'), jumps)
    }
  }
  app.unmount()
})
