import assert from 'node:assert/strict'
import { readFile, readdir } from 'node:fs/promises'
import { createHash } from 'node:crypto'
import { fileURLToPath } from 'node:url'
import { createServer, resolveConfig } from 'vite'
import { createSSRApp } from 'vue'
import { renderToString } from 'vue/server-renderer'
import * as starUi from '@star/ui'
import { resolveStarAdaptiveLayout, starAdaptiveLayouts, starTokens } from '@star/ui/tokens'

const library = JSON.parse(await readFile(new URL('../../web/package.json', import.meta.url), 'utf8'))
const site = JSON.parse(await readFile(new URL('../package.json', import.meta.url), 'utf8'))
assert.equal(library.peerDependencies.vue, site.dependencies.vue)
assert.equal(library.peerDependencies.vue, library.devDependencies.vue)
const targets = ['chrome143', 'edge143', 'firefox146', 'safari26.4', 'ios26.4']
for (const dir of ['../../web/', '../']) {
  const root = fileURLToPath(new URL(dir, import.meta.url))
  const { build } = await resolveConfig({ root }, 'build')
  assert.deepEqual(build.target, targets, `JavaScript browser targets in ${dir}`)
  assert.deepEqual(build.cssTarget, targets, `CSS browser targets in ${dir}`)
}
console.log('Verified Vue, JS and CSS minimum versions for the library and gallery.')

const { compact, medium, expanded } = starAdaptiveLayouts
for (const [width, profile] of [
  [0, compact],
  [medium.minWidth - 0.01, compact],
  [medium.minWidth, medium],
  [expanded.minWidth - 0.01, medium],
  [expanded.minWidth, expanded],
  [expanded.contentMaxWidth * 2, expanded]
]) {
  assert.deepEqual(resolveStarAdaptiveLayout(width), profile, `Adaptive layout at width ${width}`)
}
assert.deepEqual([compact.navigation, medium.navigation, expanded.navigation], ['bottom', 'rail', 'sidebar'])
assert.deepEqual([medium.minWidth, expanded.minWidth], [starTokens.breakpoint.medium, starTokens.breakpoint.expanded])
assert.deepEqual([compact.gutter, medium.gutter, expanded.gutter], [starTokens.layout.gutterCompact, starTokens.layout.gutterMedium, starTokens.layout.gutterExpanded])
assert.deepEqual([compact.toolbarHeight, medium.toolbarHeight, expanded.toolbarHeight], [starTokens.size.toolbarCompact, starTokens.size.toolbar, starTokens.size.toolbar])
assert.equal(compact.navigationHeight, starTokens.size.bottomNavigationHeight)
assert.equal(medium.navigationWidth, starTokens.layout.railWidth)
assert.equal(expanded.navigationWidth, starTokens.layout.sidebarWidth)
for (const [profile, gridMinWidth, gridGap] of [[compact, starTokens.layout.gridMinCompact, starTokens.layout.gridGapCompact], [medium, starTokens.layout.gridMin, starTokens.layout.gridGap], [expanded, starTokens.layout.gridMin, starTokens.layout.gridGap]]) {
  assert.equal(profile.gridMinWidth, gridMinWidth)
  assert.equal(profile.gridGap, gridGap)
  assert.equal(profile.contentMaxWidth, starTokens.layout.contentMaxWidth)
}
console.log('Verified all adaptive profiles, exact transitions and token-derived dimensions.')

const siteRoot = fileURLToPath(new URL('../', import.meta.url))
const componentDir = new URL('../../web/src/components/', import.meta.url)
const names = (await readdir(componentDir)).filter(name => name.endsWith('.vue')).map(name => name.slice(0, -4)).sort()
assert.deepEqual(Object.entries(starUi).filter(([name, value]) => name.startsWith('Star') && value && typeof value === 'object' && ('setup' in value || 'render' in value)).map(([name]) => name).sort(), names)
for (const [name, shape] of Object.entries(starTokens.shape)) {
  assert.deepEqual(starUi.StarShapes[name], shape)
  assert.equal(shape.radius, Number.parseFloat(starTokens.radius[name]))
  assert.ok(starUi.StarShapes.path(200, 100, shape).startsWith('M'))
}
assert.equal(typeof starUi.vStarShape, 'object')

const vite = await createServer({
  root: siteRoot,
  appType: 'custom',
  server: { middlewareMode: true, hmr: false, watch: null }
})

let markup
try {
  const { default: App } = await vite.ssrLoadModule('/src/App.vue')
  const context = {}
  const app = createSSRApp(App)
  app.config.warnHandler = message => { throw new Error(message) }
  const html = await renderToString(app, context)
  markup = html + Object.values(context.teleports ?? {}).join('')
  const markers = {
    StarAlertDialog: 'star-dialog--alert',
    StarCheckboxItem: 'star-setting-item',
    StarSwitchItem: 'star-setting-item',
    StarBottomNav: 'star-bottom-nav',
    StarContentState: 'star-content-state',
    StarScrollArea: 'star-scroll-area',
    StarTextField: 'star-field__input',
    StarSearchField: 'star-search-field'
  }
  for (const name of names) {
    if (name === 'StarToast') {
      const examples = await readFile(new URL('../src/components/StateExamples.vue', import.meta.url), 'utf8')
      assert.match(examples, /<StarToast\b/, 'StarToast is mounted client-side to avoid body Teleport hydration conflicts')
      continue
    }
    const marker = markers[name] ?? name.replace(/([a-z])([A-Z])/g, '$1-$2').toLowerCase()
    assert.match(markup, new RegExp(`\\b${marker}\\b`), `${name} has no rendered example`)
  }
  assert.ok(html.includes(`${names.length} 个组件`))
  assert.ok(html.includes('data-star-material="classic"'))
  assert.ok(html.includes('aria-label="主题材质"') && html.includes('液态玻璃'))
  assert.ok(html.includes('role="tablist"'))
  assert.ok(html.includes('连续曲率与普通圆弧'))
  assert.ok(html.includes('真实 DOM 裁剪与边框'))
  assert.ok(html.includes('role="progressbar"'))
  assert.ok(html.includes('role="alertdialog"'))
  assert.ok(!html.includes('star-player-bar'))
  assert.ok(html.includes('data-star-width-class="compact"'), 'Adaptive scaffold has a deterministic server-rendered size class')
  for (const id of ['material', 'shapes', 'fields', 'selection', 'dialogs', 'primitives', 'settings', 'language-settings', 'scaffold', 'adaptive', 'application-shell', 'project-detail', 'collections', 'images-theme', 'states', 'details']) {
    assert.ok(html.includes(`id="${id}"`), `Missing showcase section ${id}`)
    assert.ok(html.includes(`href="#${id}"`), `Missing navigation link ${id}`)
  }
  console.log(`Rendered all ${names.length} exported Vue components and checked the showcase navigation.`)

  const { default: Gallery } = await vite.ssrLoadModule('/src/gallery/Gallery.vue')
  const { galleryPath, navigation, pages, paths } = await vite.ssrLoadModule('/src/gallery/pages.ts')
  const source = await readFile(new URL('../../compose/src/commonTest/kotlin/com/zxhhyj/ui/examples/GalleryPages.kt', import.meta.url), 'utf8')
  const entries = Array.from(source.matchAll(/^\s*(\w+)\(\s*"([^"]+)",\s*"([^"]*)"(?:,\s*(\w+))?\s*\)[,;]/gm))
  const reference = entries.map(([, name, title, caption, parent]) => {
    const path = parent ? (parent === 'Overview' ? name : `${parent}/${name}`).toLowerCase() : ''
    return { path, title, caption }
  })
  assert.deepEqual(paths, reference.map(({ path }) => path), 'Keep the same routes and transition order as the Compose gallery')
  assert.deepEqual(navigation.map(({ id }) => id), ['', 'settings', 'details'])
  for (const path of ['#material', '#project-detail', '#language-settings', '#constructor']) assert.equal(galleryPath(path), undefined)
  for (const { path, title, caption } of reference) {
    assert.equal(galleryPath(`#${path}`), path)
    assert.equal(pages[path].caption, caption)
    const page = createSSRApp(Gallery, { initialPath: path })
    page.config.warnHandler = message => { throw new Error(`${path}: ${message}`) }
    const html = await renderToString(page)
    assert.ok(html.includes('data-star-material="liquid-glass"'))
    assert.ok(html.includes('<main ') && html.includes(`aria-label="${title}"`), path)
    assert.equal(html.includes('aria-label="Back"'), Boolean(path))
    assert.equal(html.includes('class="star-bottom-nav"'), !path.includes('/'), 'On phones only top-level destinations have bottom navigation')
    if (!path) {
      const buttons = html.replace(/<!--.*?-->/g, '')
      const overlays = [...buttons.matchAll(/>(Alert|Dialog|Sheet)<\/button>/g)].map(match => match[1])
      assert.deepEqual(overlays, ['Dialog', 'Sheet'], 'The overview has one dialog entry and one bottom sheet')
      assert.ok(!html.includes('role="alertdialog"'), 'The overview must not mount a duplicate alert')
    }
    for (const child of paths.filter(p => p && (p.includes('/') ? p.split('/')[0] : '') === path)) {
      assert.ok(html.includes(`data-page="${child}"`), `Missing link to ${child}`)
    }
  }
  console.log(`Rendered all ${paths.length} Vue gallery pages and verified deep links against Compose.`)
} finally {
  await vite.close()
}

const adaptiveCss = await readFile(new URL('../../web/src/generated/adaptive.css', import.meta.url), 'utf8')
for (const profile of Object.values(starAdaptiveLayouts)) {
  const selector = `[data-star-width-class="${profile.widthClass}"]`
  const ruleStart = adaptiveCss.indexOf(selector)
  assert.ok(ruleStart >= 0, `No CSS scope for ${profile.widthClass}`)
  const declarations = adaptiveCss.slice(ruleStart, adaptiveCss.indexOf('}', ruleStart))
  const style = starTokens.text[profile.pageTitleRole]
  for (const [property, value] of [
    ['gutter', `${profile.gutter}px`],
    ['toolbar-height', `${profile.toolbarHeight}px`],
    ['navigation-width', `${profile.navigationWidth}px`],
    ['navigation-height', `${profile.navigationHeight}px`],
    ['grid-min-width', `${profile.gridMinWidth}px`],
    ['grid-gap', `${profile.gridGap}px`],
    ['content-max-width', `${profile.contentMaxWidth}px`],
    ['page-title-size', `${style.size}px`],
    ['page-title-weight', String(style.weight)]
  ]) {
    assert.ok(declarations.includes(`--star-adaptive-${property}: ${value};`), `Adaptive CSS mismatch: ${profile.widthClass}/${property}`)
  }
  if (profile.minWidth > 0) assert.ok(adaptiveCss.includes(`@media (min-width: ${profile.minWidth}px)`))
}

const assetsDir = new URL('../dist/assets/', import.meta.url)
const assets = await readdir(assetsDir)
const css = (await Promise.all(assets.filter(name => name.endsWith('.css')).map(name => readFile(new URL(name, assetsDir), 'utf8')))).join('\n')
const digest = bytes => createHash('sha256').update(bytes).digest('hex')
assert.equal(starTokens.fontFamily, undefined)
assert.equal(starTokens.fontFaces, undefined)
assert.doesNotMatch(css, /@font-face|--star-font-family:/)
assert.ok(!assets.some(name => /\.(ttf|otf|woff2?)$/.test(name)))
console.log('Verified that font selection and loading remain with the host application.')
assert.match(css, /data-star-material=["']?liquid-glass/)
assert.match(css, /backdrop-filter:/)
for (const key of ['surfaceAlpha', 'tintAlpha', 'shineAlpha', 'rimAlpha', 'shadeAlpha']) {
  assert.ok(starTokens.glass[key] > 0 && starTokens.glass[key] < 1)
  assert.ok(css.includes(`--star-glass-${key.replace('Alpha', '-alpha')}:`))
}
const shapeLicense = assets.find(name => name.startsWith('kyant0-shapes-LICENSE-') && name.endsWith('.txt'))
assert.ok(shapeLicense, 'The deployed shape port must retain the Kyant license')
assert.equal(digest(await readFile(new URL(shapeLicense, assetsDir))), digest(await readFile(new URL('../../compose/licenses/kyant0-shapes-LICENSE.txt', import.meta.url))))
assert.ok(markup.includes('data-star-shape-fallback'))
assert.ok(css.includes('data-star-shape'))
assert.ok(css.includes('clip-path:var(--star-shape-clip)') || css.includes('clip-path: var(--star-shape-clip)'))
console.log('Verified shared shape presets, SSR fallback and deployed shape styles.')
const definitions = new Set(Array.from((css + markup).matchAll(/(--star-[\w-]+)\s*:/g), match => match[1]))
const missing = [...new Set(Array.from(css.matchAll(/var\((--star-[\w-]+)(\s*,)?/g)).filter(match => !match[2]).map(match => match[1]))].filter(name => !definitions.has(name))
assert.deepEqual(missing, [], 'Unresolved stylesheet tokens')
assert.doesNotMatch(css, /star-nav-item--selected(?::before|:before)/)
assert.doesNotMatch(css, /star-player-bar/)
console.log('Built CSS has all referenced Star UI tokens and no removed player/indicator styles.')
