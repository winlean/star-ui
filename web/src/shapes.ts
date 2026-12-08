// Adapted from Kyant0/Shapes (Apache-2.0); see kyant0-shapes-LICENSE.txt.
import { starTokens } from './generated/tokens'

export type StarCornerStyle = 'continuous' | 'circular'
export type StarCornerRadii = Readonly<{
  topStart: number
  topEnd: number
  bottomEnd: number
  bottomStart: number
}>
export type StarShape = Readonly<{ radius: number | StarCornerRadii; style: StarCornerStyle }>

function rounded(radius: number, style: StarCornerStyle = 'continuous'): StarShape {
  return Object.freeze({ radius, style })
}

function uneven(corners: StarCornerRadii, style: StarCornerStyle = 'continuous'): StarShape {
  return Object.freeze({ radius: Object.freeze({ ...corners }), style })
}

function capsule(style: StarCornerStyle = 'continuous'): StarShape {
  return rounded(Infinity, style)
}

const extendedFraction = 2 / 3
const arcFraction = 0.5
const theta = (1 - arcFraction) * Math.PI / 4
const { sqrt, cbrt, acos } = Math
const cos = Math.cos(theta)
const sin = Math.sin(theta)
const cot = 1 / Math.tan(theta)
const cos2 = cos * cos
const sin2 = sin * sin
const cos3 = cos2 * cos
const sin3 = sin2 * sin
const SQRT_2 = Math.SQRT2
const FRAC_1_SQRT_2 = Math.SQRT1_2

const k0 = 27 * (SQRT_2 - 6 * cos + 6 * SQRT_2 * cos2 - 4 * cos3) * cot +
  2 * sin * (-9 + 2 * (SQRT_2 - 2 * sin) * sin3 + 2 * SQRT_2 * cos * (9 + sin2) - 2 * cos2 * (9 + 2 * sin2))
const k1 = -81 * (-2 + SQRT_2 + 4 * (-1 + SQRT_2) * cos + 2 * (-2 + SQRT_2) * cos2) * cot -
  4 * sin * (-9 + 9 * SQRT_2 + SQRT_2 * sin3 + (-2 + SQRT_2) * cos * (9 + sin2))
const k2 = 9 * (9 * (-4 + 3 * SQRT_2 + (-6 + 4 * SQRT_2) * cos) * cot + (-6 + 4 * SQRT_2) * sin)
const k3 = 27 * (10 - 7 * SQRT_2) * cot

function solveCubicSingle(a: number, b: number, c: number, d: number): number {
  const f = ((3 * c / a) - (b * b) / (a * a)) / 3
  const g = ((2 * b * b * b) / (a * a * a) - (9 * b * c) / (a * a) + (27 * d) / a) / 27
  const h = g * g / 4 + f * f * f / 27
  const sqrtH = sqrt(h)
  return cbrt(-g / 2 + sqrtH) + cbrt(-g / 2 - sqrtH) - b / (3 * a)
}

function solveDepressedQuarticSingle(p: number, q: number, r: number): number {
  const b = -p / 2
  const c = -r
  const d = r * p / 2 - q * q / 8
  const f = (3 * c - b * b) / 3
  const g = (2 * b * b * b - 9 * b * c + 27 * d) / 27
  const r2 = sqrt(-f * f * f / 27)
  const phi = acos(-g / (2 * r2))
  const y = 2 * sqrt(-f / 3) * Math.cos(phi / 3)
  const z = y - b / 3
  const u = sqrt(2 * z - p)
  return (u - sqrt(u * u - 4 * (z + q / (2 * u)))) / 2
}

function cornerSide(t: number) {
  const k = extendedFraction * t
  const kappa = solveCubicSingle(k3, k2, k1 + 8 * (-k) * sin3 * sin, k0)
  const x3 = FRAC_1_SQRT_2 + (-FRAC_1_SQRT_2 + sin) / kappa
  const y3 = 1 - FRAC_1_SQRT_2 + (FRAC_1_SQRT_2 - cos) / kappa
  const x2 = x3 - y3 * cot
  const x1 = x2 - 1.5 * kappa * y3 * y3 / sin3
  return { kappa, x0: -k, x1, x2, x3, y3 }
}

function buildCornerBezierPoints(tH: number, tV: number): number[] {
  const { kappa: kappa3, x0, x1, x2, x3, y3 } = cornerSide(tH)
  const { kappa: kappa6, x0: x0p, x1: x1p, x2: x2p, x3: x3p, y3: y3p } = cornerSide(tV)
  const x6 = 1 - y3p
  const y6 = 1 - x3p
  const y7 = 1 - x2p
  const y8 = 1 - x1p
  const y9 = 1 - x0p
  const a = 1.5 * kappa3
  const g = cos2 - sin2
  const x36 = x6 - x3
  const y36 = y6 - y3
  const c = -(cos * y36 - sin * x36)
  let lambda3: number, lambda6: number
  if (tH === tV) {
    lambda3 = lambda6 = (-g + sqrt(g * g - 4 * a * c)) / (2 * a)
  } else {
    const b = 1.5 * kappa6
    const d = sin * y36 - cos * x36
    const p = 2 * (d / b)
    const q = g * g * g / (a * b * b)
    const r = (a * d * d + c * g * g) / (a * b * b)
    lambda6 = solveDepressedQuarticSingle(p, q, r)
    lambda3 = (-d - b * lambda6 * lambda6) / g
  }
  const x4 = x3 + lambda3 * cos
  const y4 = y3 + lambda3 * sin
  const x5 = x6 - lambda6 * sin
  const y5 = y6 - lambda6 * cos
  return [x0, 0, x1, 0, x2, 0, x3, y3, x4, y4, x5, y5, x6, y6, 1, y7, 1, y8, 1, y9]
}

const cornerCache = [
  [buildCornerBezierPoints(0, 0), buildCornerBezierPoints(0, 1)],
  [buildCornerBezierPoints(1, 0), buildCornerBezierPoints(1, 1)]
]

function getCornerBezierPoints(tH: number, tV: number): number[] {
  if ((tH === 0 || tH === 1) && (tV === 0 || tV === 1)) return cornerCache[tH][tV]
  return buildCornerBezierPoints(tH, tV)
}

function clamp(value: number, max: number): number {
  return Math.min(Math.max(0, value), max)
}

function continuousPath(width: number, height: number, radii: number[]): string {
  const pointsByRadius = new Map<number, number[]>()
  const commands: string[] = []
  for (let i = 0; i < 4; i++) {
    const radius = radii[i]
    let p = pointsByRadius.get(radius)
    if (!p) {
      const tH = clamp((width * 0.5 - radius) / radius, 1)
      const tV = clamp((height * 0.5 - radius) / radius, 1)
      p = getCornerBezierPoints(tH, tV)
      pointsByRadius.set(radius, p)
    }
    const right = i < 2
    const bottom = i === 1 || i === 2
    const reverse = i % 2 === 1
    const x = right ? width - radius : radius
    const y = bottom ? height : 0
    // Compose stores paths as Float; retain its coordinate rounding and reversed traversal.
    const point = (index: number) => {
      const px = p[2 * index] * radius
      const py = p[2 * index + 1] * radius
      return `${Math.fround(x + (right ? px : -px))} ${Math.fround(y + (bottom ? -py : py))}`
    }
    const start = reverse ? 9 : 0
    const step = reverse ? -1 : 1
    commands.push(`${i === 0 ? 'M' : 'L'}${point(start)}`)
    for (let j = 1; j < 10; j += 3) {
      commands.push(`C${point(start + j * step)} ${point(start + (j + 1) * step)} ${point(start + (j + 2) * step)}`)
    }
  }
  return `${commands.join(' ')} Z`
}

function circularPath(width: number, height: number, [tr, br, bl, tl]: number[]): string {
  const arc = (radius: number, x: number, y: number) =>
    radius === 0 ? `L${x} ${y}` : `A${radius} ${radius} 0 0 1 ${x} ${y}`
  return [
    `M${width - tr} 0`, arc(tr, width, tr),
    `L${width} ${height - br}`, arc(br, width - br, height),
    `L${bl} ${height}`, arc(bl, 0, height - bl),
    `L0 ${tl}`, arc(tl, tl, 0), 'Z'
  ].join(' ')
}

export function starShapePath(width: number, height: number, shape: StarShape, direction: 'ltr' | 'rtl' = 'ltr'): string {
  width = Math.fround(width)
  height = Math.fround(height)
  if (!Number.isFinite(width) || !Number.isFinite(height) || width <= 0 || height <= 0) return ''
  const maxRadius = Math.fround(Math.min(width, height) * 0.5)
  const radius = (value: number) => clamp(Number.isNaN(value) ? 0 : Math.fround(value), maxRadius)
  const r = shape.radius
  const radii = typeof r === 'number' ? Array<number>(4).fill(radius(r)) : direction === 'rtl'
    ? [r.topStart, r.bottomStart, r.bottomEnd, r.topEnd].map(radius)
    : [r.topEnd, r.bottomEnd, r.bottomStart, r.topStart].map(radius)
  if (radii.every(r => r === 0)) return `M${width} 0 L${width} ${height} L0 ${height} L0 0 Z`
  if (shape.style === 'circular' || (width === height && radii.every(r => r >= maxRadius))) {
    return circularPath(width, height, radii)
  }
  return continuousPath(width, height, radii)
}

const tokenShape = (name: keyof typeof starTokens.shape) => {
  const { radius, style } = starTokens.shape[name]
  return rounded(radius, style)
}

export const StarShapes = Object.freeze({
  card: tokenShape('card'),
  button: tokenShape('button'),
  input: tokenShape('input'),
  segmentTrack: tokenShape('segmentTrack'),
  segment: tokenShape('segment'),
  iconBadge: tokenShape('iconBadge'),
  navigationItem: tokenShape('navigationItem'),
  navigationRailItem: tokenShape('navigationRailItem'),
  brand: tokenShape('brand'),
  pill: tokenShape('pill'),
  rectangle: rounded(0),
  rounded,
  uneven,
  capsule,
  path: starShapePath
})
