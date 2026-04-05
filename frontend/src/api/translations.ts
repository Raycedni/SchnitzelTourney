export async function fetchTranslations(locale: string): Promise<Record<string, string>> {
  const response = await fetch(`/api/translations/${locale}`)
  if (!response.ok) {
    console.warn(`Failed to load translations for locale: ${locale}`)
    return {}
  }
  return response.json()
}
