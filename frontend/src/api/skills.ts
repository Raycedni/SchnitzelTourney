export interface SkillResponse {
  id: number
  picturePath: string | null
  pictureUrl: string | null
  nameKey: string
  descriptionKey: string
  createdAt: string
}

export interface SkillData {
  names: Record<string, string>
  descriptions: Record<string, string>
}

export async function getSkills(): Promise<SkillResponse[]> {
  const res = await fetch('/api/skills')
  if (!res.ok) throw new Error(`Failed to fetch skills: ${res.status}`)
  return res.json()
}

export async function getSkill(id: number): Promise<SkillResponse> {
  const res = await fetch(`/api/skills/${id}`)
  if (!res.ok) throw new Error(`Skill not found: ${res.status}`)
  return res.json()
}

export async function createSkill(data: SkillData, picture?: File): Promise<SkillResponse> {
  const formData = new FormData()
  formData.append('skill', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  if (picture) formData.append('picture', picture)
  const res = await fetch('/api/skills', { method: 'POST', body: formData })
  if (!res.ok) throw new Error(`Failed to create skill: ${res.status}`)
  return res.json()
}

export async function updateSkill(id: number, data: SkillData, picture?: File): Promise<SkillResponse> {
  const formData = new FormData()
  formData.append('skill', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  if (picture) formData.append('picture', picture)
  const res = await fetch(`/api/skills/${id}`, { method: 'PUT', body: formData })
  if (!res.ok) throw new Error(`Failed to update skill: ${res.status}`)
  return res.json()
}

export async function deleteSkill(id: number): Promise<void> {
  const res = await fetch(`/api/skills/${id}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(`Failed to delete skill: ${res.status}`)
}
