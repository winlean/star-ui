<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { StarShapes } from '../shapes'
import { vStarShape } from '../shape-directive'
import { useScopedStarThemeStyle, useStarColorScheme, useStarMaterial } from '../theme'

const props = withDefaults(defineProps<{
  duration?: number
}>(), {
  duration: 1500
})

const queue: { id: number; message: string }[] = []
const current = ref<{ id: number; message: string } | null>(null)
const mounted = ref(false)
const themeStyle = useScopedStarThemeStyle()
const material = useStarMaterial()
const scheme = useStarColorScheme()
let id = 0
let timer: ReturnType<typeof setTimeout> | undefined

function showNext() {
  current.value = queue.shift() ?? null
  if (!current.value) return
  timer = setTimeout(showNext, Math.max(0, props.duration))
}

function post(message: string) {
  queue.push({ id: ++id, message })
  if (!current.value) showNext()
}

onMounted(() => { mounted.value = true })
onBeforeUnmount(() => clearTimeout(timer))
defineExpose({ post })
</script>

<template>
  <Teleport v-if="mounted" to="body">
    <div class="star-toast" :style="themeStyle" :data-star-material="material" :data-star-dark="scheme.isDark || undefined" role="status" aria-live="polite" aria-atomic="true">
      <Transition name="star-toast-fade">
        <div v-if="current" :key="current.id" class="star-toast__message" v-star-shape="StarShapes.card">{{ current.message }}</div>
      </Transition>
    </div>
  </Teleport>
</template>
