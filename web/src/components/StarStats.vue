<script setup lang="ts">
defineProps<{
  items: readonly { value: string | number; label: string }[]
}>()
</script>

<template>
  <dl class="star-stats">
    <div v-for="(item, index) in items" :key="index" class="star-stats__item">
      <dt class="star-stats__label">{{ item.label }}</dt>
      <dd class="star-stats__value">{{ item.value }}</dd>
    </div>
  </dl>
</template>
