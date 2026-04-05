export interface TournamentResponse {
  id: number
  name: string
  picturePath: string | null
  pictureUrl: string | null
  status: 'DRAFT' | 'ACTIVE' | 'COMPLETE'
  skillIds: number[]
  participants: TournamentParticipantResponse[]
  participantCount: number
  skillCount: number
  createdAt: string
}

export interface TournamentParticipantResponse {
  id: number
  userId: number
  userName: string
  userPictureUrl: string | null
  seedPosition: number | null
}

export interface UserSearchResult {
  id: number
  name: string
  pictureUrl: string | null
  skillRatings: { skillId: number; skillNameKey: string; rating: number }[]
}

export async function getTournaments(search?: string): Promise<TournamentResponse[]> {
  const params = search ? `?search=${encodeURIComponent(search)}` : ''
  const res = await fetch(`/api/tournaments${params}`)
  if (!res.ok) throw new Error(`Failed to fetch tournaments: ${res.status}`)
  return res.json()
}

export async function getTournament(id: number): Promise<TournamentResponse> {
  const res = await fetch(`/api/tournaments/${id}`)
  if (!res.ok) throw new Error(`Tournament not found: ${res.status}`)
  return res.json()
}

export async function createTournament(
  data: { name: string; skillIds: number[] },
  picture?: File
): Promise<TournamentResponse> {
  const formData = new FormData()
  formData.append('tournament', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  if (picture) formData.append('picture', picture)
  const res = await fetch('/api/tournaments', { method: 'POST', body: formData })
  if (!res.ok) throw new Error(`Failed to create tournament: ${res.status}`)
  return res.json()
}

export async function updateTournament(
  id: number,
  data: { name: string; skillIds: number[] },
  picture?: File
): Promise<TournamentResponse> {
  const formData = new FormData()
  formData.append('tournament', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  if (picture) formData.append('picture', picture)
  const res = await fetch(`/api/tournaments/${id}`, { method: 'PUT', body: formData })
  if (!res.ok) throw new Error(`Failed to update tournament: ${res.status}`)
  return res.json()
}

export async function deleteTournament(id: number): Promise<void> {
  const res = await fetch(`/api/tournaments/${id}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(`Failed to delete tournament: ${res.status}`)
}

export async function updateTournamentStatus(
  id: number,
  status: 'DRAFT' | 'ACTIVE' | 'COMPLETE'
): Promise<TournamentResponse> {
  const res = await fetch(`/api/tournaments/${id}/status`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status })
  })
  if (!res.ok) throw new Error(`Failed to update status: ${res.status}`)
  return res.json()
}

export async function getParticipants(tournamentId: number): Promise<TournamentParticipantResponse[]> {
  const res = await fetch(`/api/tournaments/${tournamentId}/participants`)
  if (!res.ok) throw new Error(`Failed to fetch participants: ${res.status}`)
  return res.json()
}

export async function addParticipant(tournamentId: number, userId: number): Promise<TournamentParticipantResponse> {
  const res = await fetch(`/api/tournaments/${tournamentId}/participants`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ userId })
  })
  if (!res.ok) throw new Error(`Failed to add participant: ${res.status}`)
  return res.json()
}

export async function removeParticipant(tournamentId: number, participantId: number): Promise<void> {
  const res = await fetch(`/api/tournaments/${tournamentId}/participants/${participantId}`, { method: 'DELETE' })
  if (!res.ok) throw new Error(`Failed to remove participant: ${res.status}`)
}

export async function searchUsersForTournament(tournamentId: number, query: string): Promise<UserSearchResult[]> {
  const res = await fetch(`/api/tournaments/${tournamentId}/participants/search?query=${encodeURIComponent(query)}`)
  if (!res.ok) throw new Error(`Search failed: ${res.status}`)
  return res.json()
}
