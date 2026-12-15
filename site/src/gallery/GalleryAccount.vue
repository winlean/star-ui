<script setup lang="ts">
import { onDeactivated, ref } from 'vue'
import { StarChoiceRow, StarGroup, StarPasswordField, StarSwitchItem, StarTextField } from '@star/ui'

const name = ref(''), password = ref('example-secret'), revealed = ref(false)
const notifications = ref(true), choice = ref('automatic')
const choices = [{ value: 'automatic', label: 'Automatic' }, { value: 'manual', label: 'Manual' }]
// Unlike the other demo inputs the secret is not saveable across navigation.
onDeactivated(() => { password.value = 'example-secret'; revealed.value = false })
</script>

<template>
  <h2 class="gallery-caption">Account settings</h2>
  <StarGroup class="gallery-form">
    <StarTextField v-model="name" label="Name" placeholder="Display name" />
    <StarPasswordField v-model="password" v-model:revealed="revealed" label="Password" autocomplete="off" />
    <StarTextField label="Invalid field" model-value="" error="A value is required" @beforeinput.prevent />
    <StarChoiceRow v-model="choice" :items="choices" aria-label="Mode" />
  </StarGroup>
  <h2 class="gallery-caption">Preferences</h2>
  <StarGroup><StarSwitchItem v-model="notifications" title="Notifications" subtitle="Enable system alerts" /></StarGroup>
</template>
