<script setup lang="ts">
import { StarCard } from '@star/ui'

defineProps<{
  id: string
  title: string
  note?: string
}>()
</script>

<template>
  <section :id="id" class="scroll-mt-star-xl border-t border-star-outline/70 py-star-huge first-of-type:border-t-0">
    <div class="flex flex-col gap-star-xs">
      <h2 class="text-star-section-title text-star-on-surface">{{ title }}</h2>
      <p v-if="note" class="text-star-caption text-star-on-surface-variant">{{ note }}</p>
    </div>
    <StarCard :pad="false" class="mt-star-lg p-star-xl">
      <div class="space-y-star-lg">
        <slot />
      </div>
    </StarCard>
  </section>
</template>
