export interface LanguageResponse {
  id: number
  code: string
  name: string
}

export async function getLanguages(): Promise<LanguageResponse[]> {
  const res = await fetch('/api/languages')
  if (!res.ok) throw new Error(`Failed to fetch languages: ${res.status}`)
  return res.json()
}

export async function createLanguage(data: { code: string; name: string }): Promise<LanguageResponse> {
  const res = await fetch('/api/languages', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
  if (!res.ok) throw new Error(`Failed to create language: ${res.status}`)
  return res.json()
}

export async function updateLanguage(id: number, data: { code: string; name: string }): Promise<LanguageResponse> {
  const res = await fetch(`/api/languages/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
  if (!res.ok) throw new Error(`Failed to update language: ${res.status}`)
  return res.json()
}

export async function deleteLanguage(id: number): Promise<void> {
  const res = await fetch(`/api/languages/${id}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(`Failed to delete language: ${res.status}`)
}
