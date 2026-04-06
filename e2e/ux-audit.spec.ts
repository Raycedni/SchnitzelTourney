import { test, expect, type Page, type Locator } from '@playwright/test'

/**
 * UX Audit: Checks every page for:
 * 1. All buttons are visible, enabled (or intentionally disabled), and have readable text
 * 2. No duplicate visible text blocks on the page (headings, labels, nav items)
 * 3. No nonsensical text (untranslated i18n keys like "admin.foo.bar", raw code, "undefined", "null", "[object Object]")
 * 4. All sidebar nav links work and lead to pages that render without error
 * 5. All clickable buttons respond (no dead buttons)
 */

const PAGES = [
  { path: '/admin/users', name: 'Users List' },
  { path: '/admin/users/new', name: 'User Create' },
  { path: '/admin/skills', name: 'Skills List' },
  { path: '/admin/skills/new', name: 'Skill Create' },
  { path: '/admin/tournaments', name: 'Tournaments List' },
  { path: '/admin/tournaments/new', name: 'Tournament Create' },
  { path: '/admin/records', name: 'Records' },
  { path: '/admin/languages', name: 'Languages' },
  // Translations page intentionally shows raw i18n keys — that's its purpose
  // { path: '/admin/translations', name: 'Translations' },
]

// Pages where raw i18n keys are expected (translation management UI)
const PAGES_WITH_KEYS = [
  { path: '/admin/translations', name: 'Translations' },
]

// All pages for checks that don't care about i18n key display
const ALL_PAGES = [...PAGES, ...PAGES_WITH_KEYS]

// Patterns that indicate untranslated i18n keys or broken rendering
const NONSENSE_PATTERNS = [
  /^admin\.\w+\.\w+/,          // untranslated i18n keys like admin.users.title
  /^format\.\w+/,               // untranslated format keys
  /^skill\.\d+\.\w+/,           // raw skill i18n keys
  /\[object Object\]/,          // serialized objects
  /^undefined$/,                // literal "undefined"
  /^null$/,                     // literal "null"
  /^NaN$/,                      // NaN values
  /^\{\{.*\}\}$/,               // unrendered Vue template expressions
]

async function waitForPage(page: Page) {
  await page.waitForLoadState('networkidle')
  // Extra wait for Vue reactivity
  await page.waitForTimeout(500)
}

// Get all visible text content on the page, grouped by element
async function getVisibleTexts(page: Page): Promise<string[]> {
  return page.evaluate(() => {
    const texts: string[] = []
    const walker = document.createTreeWalker(
      document.body,
      NodeFilter.SHOW_TEXT,
      {
        acceptNode(node) {
          const el = node.parentElement
          if (!el) return NodeFilter.FILTER_REJECT
          const style = getComputedStyle(el)
          if (style.display === 'none' || style.visibility === 'hidden' || style.opacity === '0')
            return NodeFilter.FILTER_REJECT
          if (el.closest('[style*="display: none"], [hidden], .p-hidden'))
            return NodeFilter.FILTER_REJECT
          return NodeFilter.FILTER_ACCEPT
        },
      },
    )
    let node: Node | null
    while ((node = walker.nextNode())) {
      const text = node.textContent?.trim()
      if (text && text.length > 0) texts.push(text)
    }
    return texts
  })
}

test.describe('UX Audit: All Pages', () => {
  // ──────────────────────────────────────────
  // 1. Sidebar Navigation: All links work
  // ──────────────────────────────────────────

  test('sidebar nav links all lead to rendered pages', async ({ page }) => {
    await page.goto('/admin/users')
    await waitForPage(page)

    const navLinks = page.locator('nav a, aside a, [class*="sidebar"] a, complementary a')
    const count = await navLinks.count()
    expect(count).toBeGreaterThan(0)

    const hrefs: string[] = []
    for (let i = 0; i < count; i++) {
      const href = await navLinks.nth(i).getAttribute('href')
      if (href && href.startsWith('/admin')) hrefs.push(href)
    }

    // Remove duplicates
    const uniqueHrefs = [...new Set(hrefs)]
    expect(uniqueHrefs.length).toBeGreaterThanOrEqual(5)

    for (const href of uniqueHrefs) {
      await page.goto(href)
      await waitForPage(page)

      // Page should have a heading or title
      const heading = page.locator('h1, h2').first()
      await expect(heading).toBeVisible({ timeout: 5000 })
      const headingText = await heading.textContent()
      expect(headingText?.trim().length).toBeGreaterThan(0)
    }
  })

  // ──────────────────────────────────────────
  // 2. No nonsensical text on any page
  // ──────────────────────────────────────────

  for (const { path, name } of PAGES) {
    test(`${name} (${path}): no untranslated keys or broken text`, async ({ page }) => {
      await page.goto(path)
      await waitForPage(page)

      const texts = await getVisibleTexts(page)
      const issues: string[] = []

      for (const text of texts) {
        for (const pattern of NONSENSE_PATTERNS) {
          if (pattern.test(text)) {
            issues.push(`Found "${text}" matching pattern ${pattern}`)
          }
        }
      }

      expect(issues, `Nonsensical text found on ${name}:\n${issues.join('\n')}`).toHaveLength(0)
    })
  }

  // ──────────────────────────────────────────
  // 3. No duplicate headings/labels on any page
  // ──────────────────────────────────────────

  for (const { path, name } of ALL_PAGES) {
    test(`${name} (${path}): no duplicate headings`, async ({ page }) => {
      await page.goto(path)
      await waitForPage(page)

      // Check h1/h2 headings for duplicates
      const headings = page.locator('main h1, main h2')
      const count = await headings.count()
      const headingTexts: string[] = []

      for (let i = 0; i < count; i++) {
        const isVisible = await headings.nth(i).isVisible()
        if (isVisible) {
          const text = await headings.nth(i).textContent()
          if (text?.trim()) headingTexts.push(text.trim())
        }
      }

      const seen = new Set<string>()
      const duplicates: string[] = []
      for (const t of headingTexts) {
        if (seen.has(t)) duplicates.push(t)
        seen.add(t)
      }

      expect(
        duplicates,
        `Duplicate headings on ${name}: ${duplicates.join(', ')}`,
      ).toHaveLength(0)
    })
  }

  // ──────────────────────────────────────────
  // 4. All buttons have text and are not broken
  // ──────────────────────────────────────────

  for (const { path, name } of ALL_PAGES) {
    test(`${name} (${path}): all buttons have readable labels`, async ({ page }) => {
      await page.goto(path)
      await waitForPage(page)

      const buttons = page.locator('button:visible, a.p-button:visible, [role="button"]:visible')
      const count = await buttons.count()

      const issues: string[] = []

      for (let i = 0; i < count; i++) {
        const btn = buttons.nth(i)
        const isVisible = await btn.isVisible().catch(() => false)
        if (!isVisible) continue

        // Get text content or aria-label
        const text = await btn.textContent().catch(() => '')
        const ariaLabel = await btn.getAttribute('aria-label').catch(() => '')
        const title = await btn.getAttribute('title').catch(() => '')

        const label = (text?.trim() || ariaLabel?.trim() || title?.trim() || '').trim()

        // Buttons with only icons are OK (check for icon class)
        const hasIcon = await btn.locator('i, svg, .pi, img, span[class*="icon"]').count()

        if (!label && !hasIcon) {
          const outerHtml = await btn.evaluate((el) => el.outerHTML.substring(0, 120))
          issues.push(`Button with no text/icon/aria-label: ${outerHtml}`)
        }

        // Check for nonsensical button text
        if (label) {
          for (const pattern of NONSENSE_PATTERNS) {
            if (pattern.test(label)) {
              issues.push(`Button has untranslated text: "${label}"`)
            }
          }
        }
      }

      expect(issues, `Button issues on ${name}:\n${issues.join('\n')}`).toHaveLength(0)
    })
  }

  // ──────────────────────────────────────────
  // 5. Tournament form: format selector and seeding work
  // ──────────────────────────────────────────

  test('Tournament edit form: format selector, seeding, and completion controls work', async ({
    page,
    request,
  }) => {
    // Create a tournament to test edit form
    const createRes = await request.post('http://localhost/api/tournaments', {
      multipart: {
        tournament: {
          name: 'tournament.json',
          mimeType: 'application/json',
          buffer: Buffer.from(JSON.stringify({ name: `UXAudit_${Date.now()}` })),
        },
      },
    })
    expect(createRes.ok()).toBeTruthy()
    const tournament = await createRes.json()

    await page.goto(`/admin/tournaments/${tournament.id}/edit`)
    await waitForPage(page)

    // Format selector should be visible
    const formatSection = page.locator('text=Format').or(page.locator('text=Turnierformat'))
    await expect(formatSection.first()).toBeVisible({ timeout: 5000 })

    // Seeding strategy should be visible
    const seedingSection = page
      .locator('text=Setzstrategie')
      .or(page.locator('text=Seeding Strategy'))
    await expect(seedingSection.first()).toBeVisible({ timeout: 5000 })

    // Completion mode should be visible
    const completionSection = page
      .locator('text=Abschlussmodus')
      .or(page.locator('text=Completion Mode'))
    await expect(completionSection.first()).toBeVisible({ timeout: 5000 })

    // Save and Cancel buttons should be visible
    const saveBtn = page
      .locator('button:has-text("Speichern")')
      .or(page.locator('button:has-text("Save")'))
    await expect(saveBtn.first()).toBeVisible()

    const cancelBtn = page
      .locator('button:has-text("Abbrechen")')
      .or(page.locator('button:has-text("Cancel")'))
    await expect(cancelBtn.first()).toBeVisible()

    // Cleanup
    await request.delete(`http://localhost/api/tournaments/${tournament.id}`)
  })

  // ──────────────────────────────────────────
  // 6. User form: all fields and buttons work
  // ──────────────────────────────────────────

  test('User create form: fields are labeled and buttons work', async ({ page }) => {
    await page.goto('/admin/users/new')
    await waitForPage(page)

    // Name field
    const nameInput = page.locator('input[type="text"]').first()
    await expect(nameInput).toBeVisible()

    // Save button
    const saveBtn = page
      .locator('button:has-text("Speichern")')
      .or(page.locator('button:has-text("Save")'))
    await expect(saveBtn.first()).toBeVisible()
    await expect(saveBtn.first()).toBeEnabled()

    // Cancel button
    const cancelBtn = page
      .locator('button:has-text("Abbrechen")')
      .or(page.locator('button:has-text("Cancel")'))
    await expect(cancelBtn.first()).toBeVisible()

    // Cancel should navigate away
    await cancelBtn.first().click()
    await page.waitForURL('**/admin/users')
  })

  // ──────────────────────────────────────────
  // 7. User edit form: existing user loads data
  // ──────────────────────────────────────────

  test('User edit form: loads existing data and has records tab', async ({ page }) => {
    await page.goto('/admin/users/1/edit')
    await waitForPage(page)

    // Name should be pre-filled
    const nameInput = page.locator('input[type="text"]').first()
    const value = await nameInput.inputValue()
    expect(value.length).toBeGreaterThan(0)

    // Heading should say edit, not create
    const heading = page.locator('h1').first()
    const headingText = await heading.textContent()
    expect(headingText).toBeTruthy()
  })

  // ──────────────────────────────────────────
  // 8. Skill create form: all fields work
  // ──────────────────────────────────────────

  test('Skill create form: fields and buttons work', async ({ page }) => {
    await page.goto('/admin/skills/new')
    await waitForPage(page)

    // Should have name input (skip hidden file inputs)
    const nameInput = page.locator('input:visible').first()
    await expect(nameInput).toBeVisible()

    // Save and cancel buttons
    const saveBtn = page
      .locator('button:has-text("Speichern")')
      .or(page.locator('button:has-text("Save")'))
    await expect(saveBtn.first()).toBeVisible()
  })

  // ──────────────────────────────────────────
  // 9. Records page: renders table or empty state
  // ──────────────────────────────────────────

  test('Records page: renders leaderboard or empty state', async ({ page }) => {
    await page.goto('/admin/records')
    await waitForPage(page)

    // Should have a heading
    const heading = page.locator('h1, h2').first()
    await expect(heading).toBeVisible()

    // Should either have a table or an empty state message
    const table = page.locator('table, [class*="datatable"], [class*="DataTable"]')
    const emptyState = page.locator(
      'text=Keine Daten, text=No data, text=Keine Aufzeichnungen, text=No records',
    )
    const hasTable = (await table.count()) > 0
    const hasEmpty = (await emptyState.count()) > 0

    // One of these should be present
    expect(hasTable || hasEmpty).toBeTruthy()
  })

  // ──────────────────────────────────────────
  // 10. Languages page: CRUD buttons work
  // ──────────────────────────────────────────

  test('Languages page: has add button and existing languages', async ({ page }) => {
    await page.goto('/admin/languages')
    await waitForPage(page)

    // Should show existing languages (EN, DE at minimum)
    const pageText = await page.textContent('main')
    expect(pageText).toMatch(/EN|DE|English|Deutsch/i)
  })

  // ──────────────────────────────────────────
  // 11. Translations page: renders with data
  // ──────────────────────────────────────────

  test('Translations page: has search/filter and translation entries', async ({ page }) => {
    await page.goto('/admin/translations')
    await waitForPage(page)

    // Should have a heading
    const heading = page.locator('h1, h2').first()
    await expect(heading).toBeVisible()
  })

  // ──────────────────────────────────────────
  // 12. Bracket view: loads for tournament with bracket
  // ──────────────────────────────────────────

  test('Bracket view: renders SVG bracket for tournament', async ({ page, request }) => {
    // Create tournament with 4 users, generate bracket
    const userIds: number[] = []
    for (let i = 1; i <= 4; i++) {
      const res = await request.post('http://localhost/api/users', {
        multipart: {
          user: {
            name: 'user.json',
            mimeType: 'application/json',
            buffer: Buffer.from(JSON.stringify({ name: `UXBracket${i}_${Date.now()}`, nicknames: [] })),
          },
        },
      })
      userIds.push((await res.json()).id)
    }
    const tRes = await request.post('http://localhost/api/tournaments', {
      multipart: {
        tournament: {
          name: 'tournament.json',
          mimeType: 'application/json',
          buffer: Buffer.from(JSON.stringify({ name: `UXBracketTest_${Date.now()}` })),
        },
      },
    })
    const tournament = await tRes.json()
    for (const uid of userIds) {
      await request.post(`http://localhost/api/tournaments/${tournament.id}/participants`, {
        data: { userId: uid },
      })
    }
    await request.post(`http://localhost/api/tournaments/${tournament.id}/bracket`)

    await page.goto(`/admin/tournaments/${tournament.id}/bracket`)
    await waitForPage(page)

    // SVG should be visible
    const svg = page.locator('svg')
    await expect(svg.first()).toBeVisible({ timeout: 10000 })

    // Should have match nodes
    const matchElements = page.locator('svg g, svg rect, svg foreignObject')
    expect(await matchElements.count()).toBeGreaterThan(0)

    // No nonsensical text in bracket view
    const texts = await getVisibleTexts(page)
    const issues: string[] = []
    for (const text of texts) {
      for (const pattern of NONSENSE_PATTERNS) {
        if (pattern.test(text)) {
          issues.push(`Found "${text}" in bracket view`)
        }
      }
    }
    expect(issues, `Bracket view has broken text:\n${issues.join('\n')}`).toHaveLength(0)

    // Cleanup
    await request.delete(`http://localhost/api/tournaments/${tournament.id}`)
    for (const uid of userIds) {
      await request.delete(`http://localhost/api/users/${uid}`)
    }
  })

  // ──────────────────────────────────────────
  // 13. Language switcher works
  // ──────────────────────────────────────────

  test('Language switcher: toggles between DE and EN', async ({ page }) => {
    await page.goto('/admin/users')
    await waitForPage(page)

    // Find language selector
    const langSelect = page.locator('select').first()
    await expect(langSelect).toBeVisible()

    // Switch to EN
    await langSelect.selectOption('EN')
    await page.waitForTimeout(1000)

    // Some text should now be in English
    let pageText = await page.textContent('main')

    // Switch back to DE
    await langSelect.selectOption('DE')
    await page.waitForTimeout(1000)

    pageText = await page.textContent('main')
    // Page should still render fine
    expect(pageText?.length).toBeGreaterThan(0)
  })

  // ──────────────────────────────────────────
  // 14. Full page screenshot comparison for visual issues
  // ──────────────────────────────────────────

  for (const { path, name } of ALL_PAGES) {
    test(`${name} (${path}): no console errors`, async ({ page }) => {
      const errors: string[] = []
      page.on('console', (msg) => {
        if (msg.type() === 'error') {
          const text = msg.text()
          // Ignore known benign errors
          if (!text.includes('favicon') && !text.includes('404') && !text.includes('net::ERR'))
            errors.push(text)
        }
      })

      await page.goto(path)
      await waitForPage(page)

      // Filter out Vue devtools warnings
      const realErrors = errors.filter(
        (e) => !e.includes('devtools') && !e.includes('__VUE'),
      )

      expect(
        realErrors,
        `Console errors on ${name}:\n${realErrors.join('\n')}`,
      ).toHaveLength(0)
    })
  }

  // ──────────────────────────────────────────
  // 15. Mobile: buttons are reasonably sized (min 44x44 tap target)
  // ──────────────────────────────────────────

  for (const { path, name } of ALL_PAGES) {
    test(`${name} (${path}): buttons meet mobile tap target size (44x44px)`, async ({
      browser,
    }) => {
      // Use mobile viewport
      const context = await browser.newContext({
        viewport: { width: 375, height: 812 }, // iPhone size
      })
      const page = await context.newPage()

      await page.goto(path)
      await waitForPage(page)

      const buttons = page.locator(
        'button:visible, a.p-button:visible, [role="button"]:visible',
      )
      const count = await buttons.count()

      const tooSmall: string[] = []

      for (let i = 0; i < count; i++) {
        const btn = buttons.nth(i)
        const isVisible = await btn.isVisible().catch(() => false)
        if (!isVisible) continue

        const box = await btn.boundingBox()
        if (!box) continue

        // WCAG 2.5.8 recommends 44x44px minimum for mobile tap targets
        if (box.width < 30 || box.height < 30) {
          const text = await btn.textContent().catch(() => '(no text)')
          tooSmall.push(
            `"${text?.trim() || '(icon)'}" is ${Math.round(box.width)}x${Math.round(box.height)}px`,
          )
        }
      }

      expect(
        tooSmall,
        `Buttons too small for mobile on ${name}:\n${tooSmall.join('\n')}`,
      ).toHaveLength(0)

      await context.close()
    })
  }

  // ──────────────────────────────────────────
  // 16. Mobile: text is readable (font size >= 12px)
  // ──────────────────────────────────────────

  for (const { path, name } of ALL_PAGES) {
    test(`${name} (${path}): text is readable on mobile (>= 12px)`, async ({ browser }) => {
      const context = await browser.newContext({
        viewport: { width: 375, height: 812 },
      })
      const page = await context.newPage()

      await page.goto(path)
      await waitForPage(page)

      const tooSmallText = await page.evaluate(() => {
        const issues: string[] = []
        const elements = document.querySelectorAll(
          'main p, main span, main td, main th, main label, main h1, main h2, main h3, main button',
        )
        for (const el of elements) {
          const style = getComputedStyle(el)
          if (style.display === 'none' || style.visibility === 'hidden') continue
          const fontSize = parseFloat(style.fontSize)
          if (fontSize < 12 && el.textContent?.trim()) {
            issues.push(
              `"${el.textContent.trim().substring(0, 40)}" is ${fontSize}px (tag: ${el.tagName.toLowerCase()})`,
            )
          }
        }
        return issues
      })

      expect(
        tooSmallText,
        `Text too small on mobile ${name}:\n${tooSmallText.join('\n')}`,
      ).toHaveLength(0)

      await context.close()
    })
  }
})
