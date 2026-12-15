<script setup lang="ts">
import { provideStarTheme, type StarBaseColors, type StarMaterial, type StarThemeMode } from '../theme'
import GlassLens from '../GlassLens.vue'

const props = withDefaults(defineProps<{
  colors?: Partial<StarBaseColors>
  mode?: StarThemeMode
  material?: StarMaterial
  as?: string
}>(), {
  as: 'div'
})

const { style, scheme, material: resolvedMaterial, lensId, lenses } = provideStarTheme(() => props.colors, () => props.mode, () => props.material)
</script>

<template>
  <component
    :is="as" class="star-theme" :data-star-material="resolvedMaterial"
    :data-star-dark="scheme.isDark || undefined"
    :style="[style, material === 'liquid-glass' && lenses]"
  >
    <slot />
    <GlassLens v-if="material === 'liquid-glass' && lenses" :id="lensId" />
  </component>
</template>
