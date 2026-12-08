<script setup lang="ts">
import { provideStarTheme, type StarBaseColors, type StarThemeMode } from '../theme'

const props = withDefaults(defineProps<{
  colors?: Partial<StarBaseColors>
  mode?: StarThemeMode
  as?: string
}>(), {
  as: 'div'
})

const { style } = provideStarTheme(() => props.colors, () => props.mode)
</script>

<template>
  <component :is="as" class="star-theme" :style="style"><slot /></component>
</template>
