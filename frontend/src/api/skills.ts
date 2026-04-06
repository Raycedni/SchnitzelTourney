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

// Skill Proficiency API (by-skill management)

import type { UserSkillProficiencyResponse } from '@/api/users'
export type { UserSkillProficiencyResponse }

export async function getSkillProficiencies(skillId: number): Promise<UserSkillProficiencyResponse[]> {
  const res = await fetch(`/api/skills/${skillId}/proficiencies`)
  if (!res.ok) throw new Error(`Failed to fetch skill proficiencies: ${res.status}`)
  return res.json()
}

export async function assignSkillProficiency(skillId: number, userId: number, rating: number): Promise<UserSkillProficiencyResponse> {
  const res = await fetch(`/api/skills/${skillId}/proficiencies`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ userId, rating })
  })
  if (!res.ok) throw new Error(`Failed to assign skill proficiency: ${res.status}`)
  return res.json()
}

export async function removeSkillProficiency(skillId: number, userId: number): Promise<void> {
  const res = await fetch(`/api/skills/${skillId}/proficiencies/${userId}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(`Failed to remove skill proficiency: ${res.status}`)
}
