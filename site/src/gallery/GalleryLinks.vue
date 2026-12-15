<script setup lang="ts">
import { StarGroup, StarItem } from '@star/ui'
import { pages } from './pages'
import GalleryIcon from './GalleryIcon.vue'

defineProps<{ paths: string[] }>()
const emit = defineEmits<{ navigate: [path: string] }>()
</script>

<template>
  <StarGroup dividers>
    <StarItem v-for="path in paths" :key="path" :data-page="path" :title="pages[path].title" :subtitle="pages[path].caption"
      interactive arrow @click="emit('navigate', path)">
      <template #icon><GalleryIcon :path="path" badge /></template>
    </StarItem>
  </StarGroup>
</template>
