// Only geometry, tint and highlights are rasterised here. SVG displaces the browser's live
// backdrop in both directions, so a moving image never needs to be copied into a canvas.
export type Ink = readonly [number, number, number, number]
export type Drop = {
  x: number; y: number; w: number; h: number; ink: Ink
  lightX: number; lightY: number; held: boolean
}

const sat = (t: number) => Math.min(1, Math.max(0, t))
const smooth = (t: number) => t <= 0 ? 0 : t >= 1 ? 1 : t * t * (3 - 2 * t)
const axis = (v: number, half: number) => v - Math.max(-half, Math.min(half, v))
const mix = (a: number, b: number, t: number) => a + (b - a) * t

function distance(a: Drop, x: number, y: number) {
  const r = Math.min(a.w, a.h)
  const dx = axis(x - a.x, a.w - r), dy = axis(y - a.y, a.h - r)
  return Math.sqrt(dx * dx + dy * dy) - r
}

function gap(a: Drop, b: Drop) {
  return Math.max(Math.abs(a.x - b.x) - a.w - b.w, Math.abs(a.y - b.y) - a.h - b.h)
}

// Three rays across the facing arc. Do not include labels or the reflected button itself.
function mirror(b: Drop, x: number, y: number, nx: number, ny: number, reach: number, depth: number) {
  const u = x + nx * depth, v = y + ny * depth, s = reach * .62
  const k = reach * .55
  return .4 * smooth(.5 - distance(b, u, v) / k)
    + .3 * smooth(.5 - distance(b, u + ny * s, v - nx * s) / k)
    + .3 * smooth(.5 - distance(b, u - ny * s, v + nx * s) / k)
}

/** Signed-distance smooth union. Use the same gradient for the silhouette, light, refraction and mirror. */
export function paintField(drops: Drop[], face: ImageData, field: ImageData | undefined, scale: number, bendScale: number) {
  const { width, height, data } = face
  const map = field?.data
  // Both layers can retain pixels from the last frame, even outside the new silhouette.
  data.fill(0)
  map?.fill(0)
  const pairs = drops.map(a => drops.map(b => {
    const space = gap(a, b)
    return { k: Math.max(.001, 6 * (1 - smooth((space - 3) / 3))), join: 1 - smooth((space - 1.5) / 1.5) }
  }))
  // Limit each scanline to the original shadow bounds. All drops still participate
  // in the nearest-pair search: even a drop outside this row can reflect into it.
  const margin = 19
  const spans = drops.map(a => {
    const r = Math.min(a.w, a.h)
    return { r, x: a.x, y: a.y, w: a.w - r, h: a.h - r, dy: 0, dy2: 0,
      start: Math.max(0, Math.floor((a.x - a.w - margin) * scale)),
      end: Math.min(width, Math.ceil((a.x + a.w + margin) * scale)) }
  })
  for (let j = 0; j < height; j++) {
    const y = (j + .5) / scale
    let start = width, end = 0
    for (let n = 0; n < drops.length; n++) {
      const span = spans[n]
      span.dy = axis(y - span.y, span.h)
      span.dy2 = span.dy * span.dy
      if (Math.abs(span.dy) <= span.r + margin) {
        start = Math.min(start, span.start)
        end = Math.max(end, span.end)
      }
    }
    for (let i = start; i < end; i++) {
      const x = (i + .5) / scale
      let ai = 0, bi = 0, da = Infinity, db = Infinity
      for (let n = 0; n < drops.length; n++) {
        const span = spans[n], dx = axis(x - span.x, span.w)
        const d = Math.sqrt(dx * dx + span.dy2) - span.r
        if (d < da) { db = da; bi = ai; da = d; ai = n }
        else if (d < db) { db = d; bi = n }
      }
      if (da > margin) continue
      const a = drops[ai], b = drops[bi], { k, join } = pairs[ai][bi]
      const h = Math.max(0, .5 + .5 * (da - db) / k)
      const d = da - k * h * h
      const sa = spans[ai], sb = spans[bi], r = mix(sa.r, sb.r, h)
      const wa = (1 - h) / Math.max(.001, da + sa.r)
      let nx = axis(x - a.x, sa.w) * wa, ny = sa.dy * wa
      if (h) {
        const wb = h / Math.max(.001, db + sb.r)
        nx += axis(x - b.x, sb.w) * wb
        ny += sb.dy * wb
      }
      const length = Math.max(.16, Math.sqrt(nx * nx + ny * ny))
      nx /= length; ny /= length
      const idx = (j * width + i) * 4
      const edge = smooth(.5 - d * scale * .75)
      let shadow = 0
      if (edge < 1) {
        const sd = Math.max(0, d - ny * 2)
        // Beyond 12px shadow alpha is below half a byte and rounds to zero.
        if (!edge && sd >= 12) continue
        shadow = .095 * Math.exp(-sd * sd * .028) + .054 * Math.exp(-sd * .85)
        if (!edge) { data[idx + 3] = shadow * 255; continue }
      }
      // A flat gradient inside the bridge is not another reflective edge.
      const z = Math.max(0, -d) / Math.max(.22, length), reach = Math.min(96, Math.max(24, 1.1 * a.h))
      const t = smooth(.5 + (da - db) / (k * (1 + 3 * join)))
      const alpha = mix(a.ink[3], b.ink[3], t)
      const band = sat(1 - z / (.58 * Math.min(reach, r)))
      const line = 1 - smooth(z / 1.5)
      const reflect = Math.max(line, .7 * band * smooth(z / 1.8)) * sat((1 - alpha) * 2.5) * (1 - 2 * t) ** 2
      if (map) {
        const q = sat(1 - z / (r * .62)), bend = (1 - Math.sqrt(1 - q * q)) * r * .71
        const depth = .13 * (1 - 2 * h)
        // RG: inward normal displacement. B: outward, defocused reflection. A: shared coverage.
        map[idx] = 127.5 - 255 * mix(nx, (x - a.x) / a.w, depth) * bend / bendScale
        map[idx + 1] = 127.5 - 255 * mix(ny, (y - a.y) / a.h, depth) * bend / bendScale
        map[idx + 2] = reflect * 168
        map[idx + 3] = edge * 255
      }
      const proximity = db < reach * 1.3 && reflect > 0
        ? mirror(b, x, y, nx, ny, reach, z + reach * band * .78) * reflect * b.ink[3] : 0
      const gloss = Math.abs(.60 * nx + .80 * ny) ** 5
      const shade = (.16 - .11 * gloss) * Math.exp(-z / 3.6)
      let light = (.16 + .76 * gloss) * line + (.08 + .27 * gloss) * Math.exp(-z / 2.9)
      if (a.held) light += .40 * (1 - t) * (1 - smooth(Math.hypot(x - a.lightX, y - a.lightY) / (r * 2.3)))
      if (b.held && join) {
        const point = t ? .40 * t * (1 - smooth(Math.hypot(x - b.lightX, y - b.lightY) / (r * 2.3))) : 0
        light += point + .028 * join * Math.exp((da - db) / r)
      }
      light = sat(light)
      const cover = edge * (1 - (1 - alpha) * (1 - proximity) * (1 - light) * (1 - shade)) + (1 - edge) * shadow
      for (let c = 0; c < 3; c++) {
        const ink = mix(a.ink[c] * a.ink[3], b.ink[c] * b.ink[3], t)
        const tinted = mix(ink, b.ink[c], proximity) * (1 - shade)
        data[idx + c] = mix(tinted, 255, light) * edge / Math.max(.0001, cover)
      }
      data[idx + 3] = 255 * cover
    }
  }
}
