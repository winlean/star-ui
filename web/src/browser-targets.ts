import { browserslist } from '../package.json'

// The package's Browserslist floors also drive both Vite builds and the glass renderer.
export const minimum = Object.fromEntries(browserslist.map(query => query.split(' >= ')))
export const browserTargets = Object.entries(minimum).map(([engine, version]) =>
  `${engine === 'ios_saf' ? 'ios' : engine}${version}`)
