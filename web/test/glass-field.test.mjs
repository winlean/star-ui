import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import test from 'node:test'
import { transformWithEsbuild } from 'vite'

// Run the private field generator without requiring DOM, node-canvas or a public test hook.
const source = await readFile(new URL('../src/glass-field.ts', import.meta.url), 'utf8')
const { code } = await transformWithEsbuild(source, 'glass-field.ts')
const { paintField } = await import(`data:text/javascript;base64,${Buffer.from(code).toString('base64')}`)
const blue = [30, 70, 255, .96], red = [255, 30, 10, .96], clear = [255, 255, 255, .08]
const drop = (x, y, ink) => ({ x, y, w: 24, h: 24, ink, held: false, lightX: 0, lightY: 0 })

function frame(...drops) {
  const width = 176, height = 124
  const layer = () => ({ width, height, data: new Uint8ClampedArray(width * height * 4) })
  const front = layer(), map = layer()
  paintField(drops, front, map, 1, 56)
  const pixel = layer => (x, y) => [...layer.data.slice((y * width + x) * 4, (y * width + x) * 4 + 4)]
  return { ink: pixel(front), lens: pixel(map) }
}

test('frosted and refractive renderers paint the same bridge, rim and press highlight', () => {
  const layer = () => ({ width: 140, height: 80, data: new Uint8ClampedArray(140 * 80 * 4) })
  const frosted = layer(), refractive = layer()
  const pair = [drop(40, 40, blue), { ...drop(90, 40, clear), held: true, lightX: 78, lightY: 28 }]
  paintField(pair, frosted, undefined, 1, 56)
  paintField(pair, refractive, layer(), 1, 56)
  assert.ok(frosted.data.some(Boolean))
  assert.deepEqual(frosted.data, refractive.data)
})

test('reused buffers leave no old tint, shadow or displacement when the drops move', () => {
  const layer = () => ({ width: 224, height: 148, data: new Uint8ClampedArray(224 * 148 * 4) })
  const front = layer(), map = layer(), cleanFront = layer(), cleanMap = layer()
  const moved = [{ ...drop(124.75, 78.5, clear), w: 37, held: true, lightX: 108, lightY: 75 }]
  paintField([drop(30, 31, blue), drop(80, 31, red)], front, map, 1.25, 56)
  paintField(moved, front, map, 1.25, 56)
  paintField(moved, cleanFront, cleanMap, 1.25, 56)
  assert.deepEqual(front.data, cleanFront.data)
  assert.deepEqual(map.data, cleanMap.data)
})

test('a concave glass neck forms at 2px but is open at 4px, horizontally and vertically', () => {
  for (const [dx, dy] of [[1, 0], [0, 1]]) {
    const pair = g => frame(...[-1, 1].map(side => drop(84.5 + dx * side * (24 + g / 2), 60.5 + dy * side * (24 + g / 2), blue)))
    assert.equal(pair(10).lens(84, 60)[3], 0)
    assert.equal(pair(4).lens(84, 60)[3], 0)
    assert.ok(pair(2).lens(84, 60)[3] > 215)
    const joined = pair(0)
    assert.equal(joined.lens(84 + dy * 15, 60 + dx * 15)[3], 0)
    for (let i = -6; i <= 6; i++) {
      const x = 84 + dx * i, y = 60 + dy * i
      assert.equal(joined.lens(x, y)[3], 255)
      assert.ok(joined.ink(x, y)[0] < 80, 'no white inner outlines')
    }
  }
})

test('the neighbour recolours only its facing rim; center, opposite rim and refraction are stable', () => {
  const lens = drop(80, 60, clear), left = drop(22, 60, blue)
  const a = frame(left, lens, drop(138, 60, blue))
  const b = frame(left, lens, drop(138, 60, red))
  assert.deepEqual(a.ink(80, 60), b.ink(80, 60))
  assert.deepEqual(a.ink(60, 60), b.ink(60, 60))
  assert.deepEqual(a.lens(101, 60), b.lens(101, 60))
  assert.ok(a.ink(101, 60)[2] > b.ink(101, 60)[2] + 55)
  assert.ok(a.lens(101, 60)[0] < 128 && a.lens(58, 60)[0] > 128)
  assert.equal(a.lens(80, 60)[2], 0)
  assert.ok(a.lens(101, 60)[2] > 50)
  assert.deepEqual(frame(lens).ink(101, 60), frame(lens, drop(170, 60, blue)).ink(101, 60))
})
