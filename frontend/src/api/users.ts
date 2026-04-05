export interface UserResponse {
  id: number
  name: string
  picturePath: string | null
  pictureUrl: string | null
  nicknames: string[]
  createdAt: string
}

export async function getUsers(search?: string): Promise<UserResponse[]> {
  const params = search ? `?search=${encodeURIComponent(search)}` : ''
  const res = await fetch(`/api/users${params}`)
  if (!res.ok) throw new Error(`Failed to fetch users: ${res.status}`)
  return res.json()
}

export async function getUser(id: number): Promise<UserResponse> {
  const res = await fetch(`/api/users/${id}`)
  if (!res.ok) throw new Error(`User not found: ${res.status}`)
  return res.json()
}

export async function createUser(data: { name: string; nicknames: string[] }, picture?: File): Promise<UserResponse> {
  const formData = new FormData()
  formData.append('user', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  if (picture) formData.append('picture', picture)
  const res = await fetch('/api/users', { method: 'POST', body: formData })
  if (!res.ok) throw new Error(`Failed to create user: ${res.status}`)
  return res.json()
}

export async function updateUser(id: number, data: { name: string; nicknames: string[] }, picture?: File): Promise<UserResponse> {
  const formData = new FormData()
  formData.append('user', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  if (picture) formData.append('picture', picture)
  const res = await fetch(`/api/users/${id}`, { method: 'PUT', body: formData })
  if (!res.ok) throw new Error(`Failed to update user: ${res.status}`)
  return res.json()
}

export async function deleteUser(id: number): Promise<void> {
  const res = await fetch(`/api/users/${id}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(`Failed to delete user: ${res.status}`)
}
