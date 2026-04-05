<script setup lang="ts">
import { onMounted } from 'vue'
import { useLocaleStore } from '@/stores/locale'
import Toast from 'primevue/toast'

const localeStore = useLocaleStore()

onMounted(async () => {
  await localeStore.loadLocale(localeStore.currentLocale)
})
</script>

<template>
  <Toast />
  <RouterView />
</template>
