<script setup lang="ts">
import { onMounted } from 'vue'
import { useLocaleStore } from '@/stores/locale'
import { useI18n } from 'vue-i18n'

const localeStore = useLocaleStore()
const { t } = useI18n()

onMounted(() => {
  localeStore.loadAvailableLocales()
})

function onLocaleChange(event: Event) {
  const target = event.target as HTMLSelectElement
  localeStore.switchLocale(target.value)
}
</script>

<template>
  <div class="flex">
    <aside class="flex flex-col w-64 min-h-screen bg-gray-800 text-white p-4">
      <div class="mb-6">
        <h1 class="text-xl font-bold">{{ $t('app.title') }}</h1>
      </div>

      <nav class="flex-1 space-y-1">
        <RouterLink
          to="/admin/users"
          class="block py-2 px-4 rounded hover:bg-gray-700 transition-colors"
          active-class="bg-gray-700"
        >
          {{ $t('admin.nav.users') }}
        </RouterLink>
        <RouterLink
          to="/admin/skills"
          class="block py-2 px-4 rounded hover:bg-gray-700 transition-colors"
          active-class="bg-gray-700"
        >
          {{ $t('admin.nav.skills') }}
        </RouterLink>
        <RouterLink
          to="/admin/tournaments"
          class="block py-2 px-4 rounded hover:bg-gray-700 transition-colors"
          active-class="bg-gray-700"
        >
          {{ $t('admin.nav.tournaments') }}
        </RouterLink>
        <RouterLink
          to="/admin/records"
          class="block py-2 px-4 rounded hover:bg-gray-700 transition-colors"
          active-class="bg-gray-700"
        >
          {{ $t('admin.nav.records') }}
        </RouterLink>
        <RouterLink
          to="/admin/languages"
          class="block py-2 px-4 rounded hover:bg-gray-700 transition-colors"
          active-class="bg-gray-700"
        >
          {{ $t('admin.nav.languages') }}
        </RouterLink>
        <RouterLink
          to="/admin/translations"
          class="block py-2 px-4 rounded hover:bg-gray-700 transition-colors"
          active-class="bg-gray-700"
        >
          {{ $t('admin.nav.translations') }}
        </RouterLink>
      </nav>

      <div class="mt-auto space-y-4">
        <div>
          <label for="locale-select" class="block text-sm text-gray-400 mb-1">
            {{ $t('admin.nav.language') }}
          </label>
          <select
            id="locale-select"
            :value="localeStore.currentLocale"
            class="w-full bg-gray-700 text-white rounded px-3 py-2 text-sm"
            @change="onLocaleChange"
          >
            <option v-for="locale in localeStore.availableLocales" :key="locale" :value="locale">
              {{ locale.toUpperCase() }}
            </option>
          </select>
        </div>

        <RouterLink
          to="/login"
          class="block py-2 px-4 rounded hover:bg-gray-700 transition-colors text-gray-400 text-sm"
        >
          {{ $t('auth.login') }}
        </RouterLink>
      </div>
    </aside>

    <main class="flex-1 p-6 bg-gray-50 min-h-screen">
      <RouterView />
    </main>
  </div>
</template>
