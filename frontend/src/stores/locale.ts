import { defineStore } from 'pinia'
import { ref } from 'vue'
import i18n from '@/i18n'
import { fetchTranslations } from '@/api/translations'

export const useLocaleStore = defineStore('locale', () => {
  const currentLocale = ref('de')
  const availableLocales = ref<string[]>(['de', 'en'])
  const loaded = ref(false)

  async function loadLocale(locale: string) {
    const messages = await fetchTranslations(locale)
    i18n.global.setLocaleMessage(locale, messages)
    i18n.global.locale.value = locale
    currentLocale.value = locale
    loaded.value = true
  }

  async function switchLocale(locale: string) {
    await loadLocale(locale)
  }

  return { currentLocale, availableLocales, loaded, loadLocale, switchLocale }
})
