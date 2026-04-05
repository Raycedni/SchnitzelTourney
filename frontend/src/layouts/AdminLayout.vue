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
    <aside class="flex flex-col w-64 min-h-screen bg-st-black border-r border-st-border p-4">
      <div class="mb-8">
        <h1 class="text-xl font-bold st-gradient-text">{{ $t('app.title') }}</h1>
      </div>

      <nav class="flex-1 space-y-1">
        <RouterLink
          to="/admin/users"
          class="block py-2.5 px-4 rounded-lg text-st-text-muted hover:text-st-gold hover:bg-st-surface transition-all duration-200"
          active-class="!bg-st-surface !text-st-gold border-l-2 border-st-gold"
        >
          {{ $t('admin.nav.users') }}
        </RouterLink>
        <RouterLink
          to="/admin/skills"
          class="block py-2.5 px-4 rounded-lg text-st-text-muted hover:text-st-gold hover:bg-st-surface transition-all duration-200"
          active-class="!bg-st-surface !text-st-gold border-l-2 border-st-gold"
        >
          {{ $t('admin.nav.skills') }}
        </RouterLink>
        <RouterLink
          to="/admin/tournaments"
          class="block py-2.5 px-4 rounded-lg text-st-text-muted hover:text-st-gold hover:bg-st-surface transition-all duration-200"
          active-class="!bg-st-surface !text-st-gold border-l-2 border-st-gold"
        >
          {{ $t('admin.nav.tournaments') }}
        </RouterLink>
        <RouterLink
          to="/admin/records"
          class="block py-2.5 px-4 rounded-lg text-st-text-muted hover:text-st-gold hover:bg-st-surface transition-all duration-200"
          active-class="!bg-st-surface !text-st-gold border-l-2 border-st-gold"
        >
          {{ $t('admin.nav.records') }}
        </RouterLink>
        <RouterLink
          to="/admin/languages"
          class="block py-2.5 px-4 rounded-lg text-st-text-muted hover:text-st-gold hover:bg-st-surface transition-all duration-200"
          active-class="!bg-st-surface !text-st-gold border-l-2 border-st-gold"
        >
          {{ $t('admin.nav.languages') }}
        </RouterLink>
        <RouterLink
          to="/admin/translations"
          class="block py-2.5 px-4 rounded-lg text-st-text-muted hover:text-st-gold hover:bg-st-surface transition-all duration-200"
          active-class="!bg-st-surface !text-st-gold border-l-2 border-st-gold"
        >
          {{ $t('admin.nav.translations') }}
        </RouterLink>
      </nav>

      <div class="mt-auto space-y-4 border-t border-st-border pt-4">
        <div>
          <label for="locale-select" class="block text-sm text-st-text-dim mb-1">
            {{ $t('admin.nav.language') }}
          </label>
          <select
            id="locale-select"
            :value="localeStore.currentLocale"
            class="w-full bg-st-surface text-st-text border border-st-border rounded-lg px-3 py-2 text-sm focus:border-st-gold focus:outline-none"
            @change="onLocaleChange"
          >
            <option v-for="locale in localeStore.availableLocales" :key="locale" :value="locale" class="bg-st-dark">
              {{ locale.toUpperCase() }}
            </option>
          </select>
        </div>

        <RouterLink
          to="/login"
          class="block py-2 px-4 rounded-lg text-st-text-dim hover:text-st-gold transition-colors text-sm"
        >
          {{ $t('auth.login') }}
        </RouterLink>
      </div>
    </aside>

    <main class="flex-1 p-6 bg-st-dark min-h-screen">
      <RouterView />
    </main>
  </div>
</template>
