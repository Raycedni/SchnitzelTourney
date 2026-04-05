export interface TextConstantResponse {
  id: number
  languageId: number
  languageCode: string
  key: string
  value: string
}

export async function getTextConstants(languageId?: number): Promise<TextConstantResponse[]> {
  const params = languageId != null ? `?languageId=${languageId}` : ''
  const res = await fetch(`/api/text-constants${params}`)
  if (!res.ok) throw new Error(`Failed to fetch text constants: ${res.status}`)
  return res.json()
}

export async function createTextConstant(data: { languageId: number; key: string; value: string }): Promise<TextConstantResponse> {
  const res = await fetch('/api/text-constants', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
  if (!res.ok) throw new Error(`Failed to create text constant: ${res.status}`)
  return res.json()
}

export async function updateTextConstant(id: number, data: { languageId: number; key: string; value: string }): Promise<TextConstantResponse> {
  const res = await fetch(`/api/text-constants/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
  if (!res.ok) throw new Error(`Failed to update text constant: ${res.status}`)
  return res.json()
}

export async function deleteTextConstant(id: number): Promise<void> {
  const res = await fetch(`/api/text-constants/${id}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(`Failed to delete text constant: ${res.status}`)
}
