export interface LeaderboardEntry {
  userId: number
  userName: string
  userPictureUrl: string | null
  totalWins: number
  totalLosses: number
  tournamentsPlayed: number
  winRate: number | null
}

export interface TournamentRecordResponse {
  id: number
  tournamentId: number
  tournamentName: string
  userId: number
  userName: string
  userPictureUrl: string | null
  placement: number
  wins: number
  losses: number
  createdAt: string
}

export async function getLeaderboard(): Promise<LeaderboardEntry[]> {
  const res = await fetch('/api/records')
  if (!res.ok) throw new Error(`Failed to fetch leaderboard: ${res.status}`)
  return res.json()
}

export async function getUserRecords(userId: number): Promise<TournamentRecordResponse[]> {
  const res = await fetch(`/api/records/users/${userId}`)
  if (!res.ok) throw new Error(`Failed to fetch user records: ${res.status}`)
  return res.json()
}

export async function getTournamentRecords(tournamentId: number): Promise<TournamentRecordResponse[]> {
  const res = await fetch(`/api/records/tournaments/${tournamentId}`)
  if (!res.ok) throw new Error(`Failed to fetch tournament records: ${res.status}`)
  return res.json()
}
