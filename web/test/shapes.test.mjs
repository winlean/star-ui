import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { test } from 'node:test'
import { StarShapes, starShapePath } from '../dist/index.js'

const fixtures = JSON.parse(readFileSync(new URL('./fixtures/shape-paths.json', import.meta.url), 'utf8'))
const tokens = JSON.parse(readFileSync(new URL('../src/generated/tokens.json', import.meta.url), 'utf8'))
const samePoint = (a, b) => a[0] === b[0] && a[1] === b[1]

function parsePath(path) {
  const commands = []
  let current, start
  for (const match of path.matchAll(/([MLCAZ])([^MLCAZ]*)/g)) {
    const kind = match[1]
    const coordinates = match[2].trim().split(/\s+/).filter(Boolean).map(Number)
    assert.ok(coordinates.every(Number.isFinite), `non-finite SVG path: ${path}`)
    assert.equal(coordinates.length, { M: 2, L: 2, C: 6, A: 7, Z: 0 }[kind])
    if (kind === 'M') start = current = coordinates
    if (kind === 'L' && samePoint(current, coordinates)) continue
    if (kind === 'C' && [0, 2, 4].every(i => samePoint(current, coordinates.slice(i, i + 2)))) continue
    if (kind === 'Z' && commands.at(-1)?.kind === 'L' && samePoint(current, start)) commands.pop()
    if (kind !== 'Z') current = coordinates.slice(-2)
    commands.push({ kind, coordinates })
  }
  return commands
}

function closeEnough(actual, expected) {
  const tolerance = Math.max(1e-6, Math.abs(expected) * 2e-7)
  assert.ok(Math.abs(actual - expected) <= tolerance, `${actual} differs from Compose ${expected} by more than ${tolerance}`)
}

function comparePaths(actual, expected) {
  const a = parsePath(actual)
  const e = parsePath(expected)
  assert.deepEqual(a.map(c => c.kind), e.map(c => c.kind))
  for (let i = 0; i < e.length; i++) {
    for (let j = 0; j < e[i].coordinates.length; j++) closeEnough(a[i].coordinates[j], e[i].coordinates[j])
  }
}

function shapeForFixture({ radius, style }) {
  if (radius === null) return StarShapes.capsule(style)
  if (typeof radius === 'number') return StarShapes.rounded(radius, style)
  const [topStart, topEnd, bottomEnd, bottomStart] = radius
  return StarShapes.uneven({ topStart, topEnd, bottomEnd, bottomStart }, style)
}

for (const fixture of fixtures) {
  test(`path matches JVM Compose outline: ${fixture.name}`, () => {
    const { width, height, kind, direction } = fixture
    const shape = shapeForFixture(fixture)
    const actual = StarShapes.path(width, height, shape, direction)
    assert.equal(actual, starShapePath(width, height, shape, direction))
    if (kind === 'generic') comparePaths(actual, fixture.path)
    else {
      const [left, top, right, bottom] = fixture.bounds
      if (kind === 'rectangle') comparePaths(actual, `M${right} ${top} L${right} ${bottom} L${left} ${bottom} L${left} ${top} Z`)
      else {
        assert.equal(kind, 'rounded')
        const [tl, tr, br, bl] = fixture.radii
        const svgArc = (r, x, y) => r > 0 ? `A${r} ${r} 0 0 1 ${x} ${y}` : `L${x} ${y}`
        // Quarter-circle arcs connect the tangent points of Compose's RoundRect.
        const expected = [
          `M${right - tr} ${top}`, svgArc(tr, right, top + tr),
          `L${right} ${bottom - br}`, svgArc(br, right - br, bottom),
          `L${left + bl} ${bottom}`, svgArc(bl, left, bottom - bl),
          `L${left} ${top + tl}`, svgArc(tl, left + tl, top), 'Z'
        ].join(' ')
        comparePaths(actual, expected)
      }
    }
  })
}

test('presets use shared radii and corner styles, and rounded descriptors are immutable', () => {
  for (const [key, radius] of Object.entries(tokens).filter(([key]) => key.startsWith('--star-radius-'))) {
    const kebabName = key.slice('--star-radius-'.length)
    const name = kebabName.replace(/-([a-z])/g, (_, c) => c.toUpperCase())
    assert.equal(StarShapes[name].radius, Number.parseFloat(radius))
    assert.equal(StarShapes[name].style, tokens[`--star-shape-${kebabName}-style`])
    assert.equal(StarShapes[name].style, name === 'pill' ? 'circular' : 'continuous')
    assert.ok(Object.isFrozen(StarShapes[name]))
  }
  const corners = { topStart: 8, topEnd: 16, bottomEnd: 4, bottomStart: 0 }
  const uneven = StarShapes.uneven(corners)
  corners.topStart = 42
  assert.equal(uneven.radius.topStart, 8)
  assert.ok(Object.isFrozen(uneven))
  assert.ok(Object.isFrozen(uneven.radius))
  assert.deepEqual(StarShapes.rectangle, StarShapes.rounded(0))
  assert.equal(StarShapes.capsule().style, 'continuous')
  assert.equal(StarShapes.capsule('circular').style, 'circular')
})

test('dimensions must be finite and positive, including after Float conversion', () => {
  for (const invalid of [NaN, Infinity, -Infinity, 0, -2, Number.MIN_VALUE, Number.MAX_VALUE]) {
    assert.equal(starShapePath(invalid, 80, StarShapes.card), '')
    assert.equal(starShapePath(80, invalid, StarShapes.card), '')
  }
})

test('circular shapes use exact CSS-compatible quarter-circle arcs, not splines', () => {
  const path = starShapePath(72, 24, StarShapes.pill)
  const commands = parsePath(path)
  assert.deepEqual(commands.filter(c => c.kind === 'A').map(c => c.coordinates), [
    [12, 12, 0, 0, 1, 72, 12],
    [12, 12, 0, 0, 1, 60, 24],
    [12, 12, 0, 0, 1, 0, 12],
    [12, 12, 0, 0, 1, 12, 0]
  ])
  assert.equal(commands.filter(c => c.kind === 'C').length, 0)
  assert.equal(parsePath(starShapePath(24, 24, StarShapes.capsule())).filter(c => c.kind === 'A').length, 4)
  assert.equal(parsePath(starShapePath(72, 24, StarShapes.capsule())).filter(c => c.kind === 'C').length, 12)
})

test('invalid radii produce finite clamped paths and Infinity requests maximum radius', () => {
  assert.equal(starShapePath(40, 20, StarShapes.rounded(NaN)), starShapePath(40, 20, StarShapes.rectangle))
  assert.equal(starShapePath(40, 20, StarShapes.rounded(-9)), starShapePath(40, 20, StarShapes.rectangle))
  assert.equal(starShapePath(40, 20, StarShapes.rounded(Infinity)), starShapePath(40, 20, StarShapes.capsule()))
})
