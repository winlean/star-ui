import assert from 'node:assert/strict'
import { readFile, readdir } from 'node:fs/promises'
import { createHash } from 'node:crypto'
import { fileURLToPath } from 'node:url'
import { createServer } from 'vite'
import { createSSRApp } from 'vue'
import { renderToString } from 'vue/server-renderer'
import * as starUi from '@star/ui'
import { resolveStarAdaptiveLayout, starAdaptiveLayouts, starTokens } from '@star/ui/tokens'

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
  assert.ok(html.includes('role="tablist"'))
  assert.ok(html.includes('连续曲率与普通圆弧'))
  assert.ok(html.includes('真实 DOM 裁剪与边框'))
  assert.ok(html.includes('role="progressbar"'))
  assert.ok(html.includes('role="alertdialog"'))
  assert.ok(!html.includes('star-player-bar'))
  assert.ok(html.includes('data-star-width-class="compact"'), 'Adaptive scaffold has a deterministic server-rendered size class')
  for (const id of ['shapes', 'fields', 'selection', 'dialogs', 'primitives', 'settings', 'scaffold', 'adaptive', 'application-shell', 'collections', 'images-theme', 'states', 'details']) {
    assert.ok(html.includes(`id="${id}"`), `Missing showcase section ${id}`)
    assert.ok(html.includes(`href="#${id}"`), `Missing navigation link ${id}`)
  }
  console.log(`Rendered all ${names.length} exported Vue components and checked the showcase navigation.`)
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
const generatedFonts = new URL('../../web/src/generated/fonts/', import.meta.url)
const originalResources = new URL('../../compose/src/commonMain/composeResources/', import.meta.url)
const digest = bytes => createHash('sha256').update(bytes).digest('hex')
assert.equal(starTokens.fontFamily, 'HarmonyOS Sans SC')
assert.ok(markup.includes(starTokens.fontFamily))
assert.ok(markup.includes('HarmonyOS Sans 字体许可'))
assert.ok(css.includes('@font-face'))
assert.ok(css.includes('--star-font-family:'))
assert.ok(css.includes('HarmonyOS Sans SC'))
for (const face of starTokens.fontFaces) {
  const original = await readFile(new URL(`font/${face.fileName}`, originalResources))
  const generated = await readFile(new URL(face.fileName, generatedFonts))
  assert.equal(digest(generated), digest(original), 'Web must receive the unmodified font')
  const stem = face.fileName.replace(/\.ttf$/, '')
  const builtName = assets.find(name => name.startsWith(`${stem}-`) && name.endsWith('.ttf'))
  assert.ok(builtName, `Font did not reach production assets: ${face.fileName}`)
  assert.ok(css.includes(builtName), `Font asset is not referenced by CSS: ${builtName}`)
  assert.equal(digest(await readFile(new URL(builtName, assetsDir))), digest(original))
}
const fontLicense = await readFile(new URL('files/harmonyos_sans_license.txt', originalResources))
assert.equal(digest(await readFile(new URL('LICENSE.txt', generatedFonts))), digest(fontLicense))
const builtLicense = assets.find(name => name.startsWith('LICENSE-') && name.endsWith('.txt'))
assert.ok(builtLicense, 'Font license must be available as a standalone website asset')
assert.equal(digest(await readFile(new URL(builtLicense, assetsDir))), digest(fontLicense))
console.log('Verified shared font family, byte-identical font assets and retained license.')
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
