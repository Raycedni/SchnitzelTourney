import { test, expect, type Page, type APIRequestContext } from '@playwright/test'

const API = 'http://localhost/api'

// Helper: create a user via multipart API and return its ID
async function createUser(request: APIRequestContext, name: string): Promise<number> {
  const res = await request.post(`${API}/users`, {
    multipart: {
      user: {
        name: 'user.json',
        mimeType: 'application/json',
        buffer: Buffer.from(JSON.stringify({ name, nicknames: [name] })),
      },
    },
  })
  expect(res.ok(), `createUser failed: ${res.status()} ${await res.text()}`).toBeTruthy()
  const body = await res.json()
  return body.id
}

// Helper: create a tournament via multipart API
async function createTournament(
  request: APIRequestContext,
  name: string,
  seedingStrategy = 'RANDOM',
  completionMode = 'AUTO_COMPLETE',
): Promise<number> {
  const res = await request.post(`${API}/tournaments`, {
    multipart: {
      tournament: {
        name: 'tournament.json',
        mimeType: 'application/json',
        buffer: Buffer.from(JSON.stringify({ name, seedingStrategy, completionMode })),
      },
    },
  })
  expect(res.ok(), `createTournament failed: ${res.status()} ${await res.text()}`).toBeTruthy()
  const body = await res.json()
  return body.id
}

// Helper: add participant to tournament
async function addParticipant(
  request: APIRequestContext,
  tournamentId: number,
  userId: number,
): Promise<void> {
  const res = await request.post(`${API}/tournaments/${tournamentId}/participants`, {
    data: { userId },
  })
  expect(
    res.ok(),
    `addParticipant failed: ${res.status()} ${await res.text()}`,
  ).toBeTruthy()
}

// Helper: cleanup
async function deleteTournament(request: APIRequestContext, tournamentId: number): Promise<void> {
  await request.delete(`${API}/tournaments/${tournamentId}`)
}

async function deleteUser(request: APIRequestContext, userId: number): Promise<void> {
  await request.delete(`${API}/users/${userId}`)
}

test.describe('Phase 4: Brackets, Seeding & Records', () => {
  // ──────────────────────────────────────────
  // API Tests: Bracket CRUD
  // ──────────────────────────────────────────

  test.describe('Bracket API', () => {
    let userIds: number[] = []
    let tournamentId: number

    test.beforeAll(async ({ request }) => {
      for (let i = 1; i <= 4; i++) {
        userIds.push(await createUser(request, `BracketUser${i}_${Date.now()}`))
      }
      tournamentId = await createTournament(request, `BracketTest_${Date.now()}`)
      for (const uid of userIds) {
        await addParticipant(request, tournamentId, uid)
      }
    })

    test.afterAll(async ({ request }) => {
      await deleteTournament(request, tournamentId)
      for (const uid of userIds) {
        await deleteUser(request, uid)
      }
    })

    test('should generate a bracket for a tournament with 4 participants', async ({ request }) => {
      const res = await request.post(`${API}/tournaments/${tournamentId}/bracket`)
      expect(res.status()).toBe(201)
      const bracket = await res.json()
      expect(bracket.tournamentId).toBe(tournamentId)
      expect(bracket.totalRounds).toBeGreaterThanOrEqual(2)
      expect(bracket.matches.length).toBeGreaterThanOrEqual(3)
    })

    test('should get the bracket for a tournament', async ({ request }) => {
      const res = await request.get(`${API}/tournaments/${tournamentId}/bracket`)
      expect(res.ok()).toBeTruthy()
      const bracket = await res.json()
      expect(bracket.tournamentId).toBe(tournamentId)
      expect(bracket.matches).toBeDefined()
      expect(bracket.matches.length).toBeGreaterThanOrEqual(3)
    })

    test('should record a match result', async ({ request }) => {
      const bracketRes = await request.get(`${API}/tournaments/${tournamentId}/bracket`)
      const bracket = await bracketRes.json()

      const round1Match = bracket.matches.find(
        (m: any) => m.roundNumber === 1 && m.participant1 && m.participant2 && !m.isBye,
      )
      expect(round1Match).toBeDefined()

      const res = await request.patch(
        `${API}/tournaments/${tournamentId}/matches/${round1Match.id}`,
        {
          data: {
            winnerId: round1Match.participant1.id,
            participant1Score: 3,
            participant2Score: 1,
          },
        },
      )
      expect(res.ok()).toBeTruthy()
      const result = await res.json()
      expect(result.winner).toBeDefined()
      expect(result.participant1Score).toBe(3)
      expect(result.participant2Score).toBe(1)
    })

    test('should delete a bracket', async ({ request }) => {
      const res = await request.delete(`${API}/tournaments/${tournamentId}/bracket`)
      expect(res.status()).toBe(204)

      // After deletion, GET returns 404 (no bracket exists)
      const getRes = await request.get(`${API}/tournaments/${tournamentId}/bracket`)
      expect(getRes.status()).toBe(404)
    })
  })

  // ──────────────────────────────────────────
  // API Tests: Seeding Strategies
  // ──────────────────────────────────────────

  test.describe('Seeding Strategies', () => {
    let userIds: number[] = []

    test.beforeAll(async ({ request }) => {
      for (let i = 1; i <= 4; i++) {
        userIds.push(await createUser(request, `SeedUser${i}_${Date.now()}`))
      }
    })

    test.afterAll(async ({ request }) => {
      for (const uid of userIds) {
        await deleteUser(request, uid)
      }
    })

    for (const strategy of ['RANDOM', 'SKILL_BASED', 'STREAK_BASED']) {
      test(`should create tournament with ${strategy} seeding and generate bracket`, async ({
        request,
      }) => {
        const tId = await createTournament(request, `${strategy}_Test_${Date.now()}`, strategy)
        for (const uid of userIds) {
          await addParticipant(request, tId, uid)
        }

        const res = await request.post(`${API}/tournaments/${tId}/bracket`)
        expect(res.status()).toBe(201)
        const bracket = await res.json()
        expect(bracket.matches.length).toBeGreaterThanOrEqual(3)

        await deleteTournament(request, tId)
      })
    }
  })

  // ──────────────────────────────────────────
  // API Tests: Tournament Completion & Records
  // ──────────────────────────────────────────

  test.describe('Tournament Completion & Records', () => {
    let userIds: number[] = []
    let tournamentId: number

    test.beforeAll(async ({ request }) => {
      for (let i = 1; i <= 2; i++) {
        userIds.push(await createUser(request, `RecordUser${i}_${Date.now()}`))
      }
      tournamentId = await createTournament(
        request,
        `RecordTest_${Date.now()}`,
        'RANDOM',
        'MANUAL',
      )
      for (const uid of userIds) {
        await addParticipant(request, tournamentId, uid)
      }

      // Generate bracket
      const bracketRes = await request.post(`${API}/tournaments/${tournamentId}/bracket`)
      expect(bracketRes.status()).toBe(201)

      // Record the only match result
      const bracket = await bracketRes.json()
      const match = bracket.matches.find((m: any) => m.participant1 && m.participant2)
      expect(match).toBeDefined()

      await request.patch(`${API}/tournaments/${tournamentId}/matches/${match.id}`, {
        data: { winnerId: match.participant1.id },
      })

      // Complete the tournament
      const completeRes = await request.post(`${API}/tournaments/${tournamentId}/complete`)
      expect(completeRes.ok()).toBeTruthy()
    })

    test.afterAll(async ({ request }) => {
      await deleteTournament(request, tournamentId)
      for (const uid of userIds) {
        await deleteUser(request, uid)
      }
    })

    test('should have records after tournament completion', async ({ request }) => {
      const res = await request.get(`${API}/records/tournaments/${tournamentId}`)
      expect(res.ok()).toBeTruthy()
      const records = await res.json()
      expect(records.length).toBe(2)
    })

    test('should show user records', async ({ request }) => {
      const res = await request.get(`${API}/records/users/${userIds[0]}`)
      expect(res.ok()).toBeTruthy()
      const records = await res.json()
      expect(records.length).toBeGreaterThanOrEqual(1)
      expect(records[0].placement).toBeDefined()
    })

    test('should show leaderboard', async ({ request }) => {
      const res = await request.get(`${API}/records`)
      expect(res.ok()).toBeTruthy()
      const leaderboard = await res.json()
      expect(leaderboard.length).toBeGreaterThanOrEqual(1)
      const entry = leaderboard[0]
      expect(entry.userId).toBeDefined()
      expect(entry.totalWins).toBeDefined()
      expect(entry.tournamentsPlayed).toBeDefined()
    })
  })

  // ──────────────────────────────────────────
  // API Tests: BYE Handling
  // ──────────────────────────────────────────

  test.describe('BYE Handling', () => {
    test('should handle 3 participants with BYE correctly', async ({ request }) => {
      const uids: number[] = []
      for (let i = 1; i <= 3; i++) {
        uids.push(await createUser(request, `ByeUser${i}_${Date.now()}`))
      }
      const tId = await createTournament(request, `ByeTest_${Date.now()}`)
      for (const uid of uids) {
        await addParticipant(request, tId, uid)
      }

      const res = await request.post(`${API}/tournaments/${tId}/bracket`)
      expect(res.status()).toBe(201)
      const bracket = await res.json()

      // 3 participants -> 4 slots -> 1 BYE (participant2 is null, winner auto-advanced)
      const byeMatches = bracket.matches.filter(
        (m: any) => m.roundNumber === 1 && m.participant1 && !m.participant2 && m.winner,
      )
      expect(byeMatches.length).toBeGreaterThanOrEqual(1)

      // BYE match should have auto-advanced the sole participant as winner
      const byeMatch = byeMatches[0]
      expect(byeMatch.winner.id).toBe(byeMatch.participant1.id)

      await deleteTournament(request, tId)
      for (const uid of uids) {
        await deleteUser(request, uid)
      }
    })
  })

  // ──────────────────────────────────────────
  // UI Tests: Tournament Form (Seeding/Completion fields)
  // ──────────────────────────────────────────

  test.describe('Tournament Form UI', () => {
    test('should show seeding strategy and completion mode on tournament edit form (DRAFT)', async ({
      page,
      request,
    }) => {
      // Create a tournament first (seeding fields only show in edit mode for DRAFT status)
      const tId = await createTournament(request, `FormUITest_${Date.now()}`)

      await page.goto(`/admin/tournaments/${tId}/edit`)
      await page.waitForLoadState('networkidle')

      // Look for seeding strategy UI elements (i18n: Setzstrategie / Seeding Strategy)
      const seedingLabel = page.locator('text=Setzstrategie').or(page.locator('text=Seeding Strategy'))
      await expect(seedingLabel.first()).toBeVisible({ timeout: 5000 })

      // Look for completion mode UI elements (i18n: Abschlussmodus / Completion Mode)
      const completionLabel = page.locator('text=Abschlussmodus').or(page.locator('text=Completion Mode'))
      await expect(completionLabel.first()).toBeVisible({ timeout: 5000 })

      await deleteTournament(request, tId)
    })
  })

  // ──────────────────────────────────────────
  // UI Tests: Records Page
  // ──────────────────────────────────────────

  test.describe('Records Page UI', () => {
    test('should navigate to records page', async ({ page }) => {
      await page.goto('/admin/records')
      await page.waitForLoadState('networkidle')

      // Page should load without errors
      const heading = page.locator('h1, h2, [class*="title"]').first()
      await expect(heading).toBeVisible({ timeout: 5000 })
    })

    test('should show records link in sidebar navigation', async ({ page }) => {
      await page.goto('/admin/users')
      await page.waitForLoadState('networkidle')

      // Look for Records nav link
      const recordsLink = page
        .locator('a[href*="records"]')
        .or(page.locator('text=Records').or(page.locator('text=Rekorde')))
      await expect(recordsLink.first()).toBeVisible({ timeout: 5000 })
    })
  })

  // ──────────────────────────────────────────
  // UI Tests: Bracket View Page
  // ──────────────────────────────────────────

  test.describe('Bracket View UI', () => {
    let userIds: number[] = []
    let tournamentId: number

    test.beforeAll(async ({ request }) => {
      for (let i = 1; i <= 4; i++) {
        userIds.push(await createUser(request, `UIBracket${i}_${Date.now()}`))
      }
      tournamentId = await createTournament(request, `UIBracketTest_${Date.now()}`)
      for (const uid of userIds) {
        await addParticipant(request, tournamentId, uid)
      }
      await request.post(`${API}/tournaments/${tournamentId}/bracket`)
    })

    test.afterAll(async ({ request }) => {
      await deleteTournament(request, tournamentId)
      for (const uid of userIds) {
        await deleteUser(request, uid)
      }
    })

    test('should display bracket SVG visualization', async ({ page }) => {
      await page.goto(`/admin/tournaments/${tournamentId}/bracket`)
      await page.waitForLoadState('networkidle')

      const svg = page.locator('svg')
      await expect(svg.first()).toBeVisible({ timeout: 10000 })
    })

    test('should show match nodes in the bracket', async ({ page }) => {
      await page.goto(`/admin/tournaments/${tournamentId}/bracket`)
      await page.waitForLoadState('networkidle')

      // Should have match rectangles/groups in SVG
      const matchNodes = page.locator('svg g, svg rect, svg foreignObject')
      const count = await matchNodes.count()
      expect(count).toBeGreaterThan(0)
    })
  })

  // ──────────────────────────────────────────
  // API Tests: Tournament seeding strategy field persists
  // ──────────────────────────────────────────

  test.describe('Tournament Seeding Strategy Persistence', () => {
    test('should persist seedingStrategy and completionMode on tournament', async ({ request }) => {
      const tId = await createTournament(request, `PersistTest_${Date.now()}`, 'SKILL_BASED', 'MANUAL')

      const res = await request.get(`${API}/tournaments/${tId}`)
      expect(res.ok()).toBeTruthy()
      const tournament = await res.json()
      expect(tournament.seedingStrategy).toBe('SKILL_BASED')
      expect(tournament.completionMode).toBe('MANUAL')

      await deleteTournament(request, tId)
    })
  })
})
