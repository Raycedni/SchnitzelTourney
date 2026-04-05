# Phase 4: Brackets, Seeding & Records - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-04-05
**Phase:** 04-brackets-seeding-records
**Areas discussed:** Bracket visualization, BYE distribution & seeding UX, Match progression UX, Records display

---

## Bracket Visualization

### Rendering approach

| Option | Description | Selected |
|--------|-------------|----------|
| SVG (Recommended) | Vector-based, scales cleanly, native click targets, easy Tailwind styling | ✓ |
| HTML/CSS grid | Pure divs with CSS grid/flexbox, easier PrimeVue integration, CSS border connectors | |
| Canvas | Pixel-based drawing, best for 100+ participants, requires custom hit-testing | |

**User's choice:** SVG
**Notes:** None

### Library vs custom

| Option | Description | Selected |
|--------|-------------|----------|
| Custom SVG component (Recommended) | Full control over styling and behavior, no external dependency, extensible for Phase 5 | ✓ |
| Use a bracket library | Faster setup, less control, may conflict with PrimeVue unstyled mode | |
| You decide | Claude picks | |

**User's choice:** Custom SVG component
**Notes:** None

### Mobile handling

| Option | Description | Selected |
|--------|-------------|----------|
| Horizontal scroll + pinch zoom | Full-size bracket in scrollable/zoomable viewport, natural touch interaction | ✓ |
| Round-by-round navigation | One round at a time on small screens, prev/next navigation | |
| You decide | Claude picks | |

**User's choice:** Horizontal scroll + pinch zoom
**Notes:** None

### Match card content

| Option | Description | Selected |
|--------|-------------|----------|
| Name + small avatar | Circular avatar next to name, visually rich, takes more space | ✓ |
| Name only | Clean/compact, avatars visible elsewhere | |
| You decide | Claude picks | |

**User's choice:** Name + small avatar
**Notes:** None

---

## BYE Distribution & Seeding UX

### BYE distribution algorithm

| Option | Description | Selected |
|--------|-------------|----------|
| Top seeds get BYEs (Recommended) | Standard tournament convention, higher-seeded players get first-round BYEs | |
| Evenly distributed | BYEs spread across bracket structurally, ignores seed position | ✓ |
| You decide | Claude picks | |

**User's choice:** Evenly distributed
**Notes:** User chose even distribution over the recommended top-seed approach — fits casual tournament nature

### Streak-based cold start fallback

| Option | Description | Selected |
|--------|-------------|----------|
| Treat as middle seed | Neutral seed position, predictable | |
| Treat as random | Randomly placed among unseeded slots | |
| Use skill rating as fallback | Fall back to skill-based seeding using UserSkillProficiency | ✓ |
| You decide | Claude picks | |

**User's choice:** Use skill rating as fallback
**Notes:** None

### Seeding strategy selection UX

| Option | Description | Selected |
|--------|-------------|----------|
| Dropdown on bracket generation dialog | Strategy selection grouped with generate action | |
| Tournament settings field | Seeding strategy as tournament metadata, set in Draft status | ✓ |
| You decide | Claude picks | |

**User's choice:** Tournament settings field
**Notes:** None

### Skill-based seeding validation

| Option | Description | Selected |
|--------|-------------|----------|
| Yes, disable with tooltip (Recommended) | Grayed out with explanation tooltip when no skills associated | ✓ |
| Yes, hide entirely | Only show valid strategies | |
| You decide | Claude picks | |

**User's choice:** Disable with tooltip
**Notes:** None

---

## Match Progression UX

### Winner selection method

| Option | Description | Selected |
|--------|-------------|----------|
| Click participant name in bracket | Direct click on name/avatar, one click, needs confirmation | |
| Match detail panel | Click match node opens side panel/dialog with "Select Winner" buttons | ✓ |
| You decide | Claude picks | |

**User's choice:** Match detail panel
**Notes:** None

### Score recording

| Option | Description | Selected |
|--------|-------------|----------|
| Winner only (Recommended) | Just pick winner, no scores, simple for v1 | |
| Winner + optional score | Score input fields alongside winner selection, optional | ✓ |
| You decide | Claude picks | |

**User's choice:** Winner + optional score
**Notes:** User opted for richer data despite added complexity

### Advancement feedback

| Option | Description | Selected |
|--------|-------------|----------|
| Instant update + highlight | Immediate update, green border, checkmark, no animation | |
| Animated advancement | Brief animation, connector lights up, more polished | ✓ |
| You decide | Claude picks | |

**User's choice:** Animated advancement
**Notes:** None

### Tournament completion

| Option | Description | Selected |
|--------|-------------|----------|
| Auto-complete with celebration | Auto COMPLETE status, celebration overlay, records generated | ✓ (both) |
| Manual completion button | Admin clicks to finalize, review before locking | ✓ (both) |
| You decide | Claude picks | |

**User's choice:** Both — implemented as a tournament setting that determines behavior
**Notes:** User explicitly requested both options with a tournament-level setting to choose between them

---

## Records Display

### Navigation placement

| Option | Description | Selected |
|--------|-------------|----------|
| Dedicated Records page in sidebar | Top-level nav, global view, search/filter by user | ✓ (both) |
| Tab on user profile | Per-user records within admin user view | ✓ (both) |
| Both | Dedicated page + user profile tab | ✓ |

**User's choice:** Both
**Notes:** None

### Record entry information

| Option | Description | Selected |
|--------|-------------|----------|
| Tournament name + date | Which tournament and when | ✓ |
| Final placement (1st, 2nd, etc.) | Finishing position | ✓ |
| Win/loss count | Match record for that tournament | ✓ |
| Score details per match | Individual match scores, expandable | ✓ |

**User's choice:** All four options selected
**Notes:** None

### Global Records page format

| Option | Description | Selected |
|--------|-------------|----------|
| Searchable list only | Table of results, filterable, no ranking | |
| Leaderboard with stats | Ranked table by wins/tournaments/win rate, aggregation logic | ✓ |
| You decide | Claude picks | |

**User's choice:** Leaderboard with stats
**Notes:** None

---

## Claude's Discretion

- SVG layout algorithm details (node spacing, connector paths, viewBox)
- Match detail panel implementation (PrimeVue Dialog vs custom side panel)
- Leaderboard sorting options and default sort
- Score input field design
- Animation approach (CSS transitions, GSAP, or native SVG)
- Flyway migration numbering (continues from V7)
- API endpoint naming and DTO structure
- Placement calculation algorithm

## Deferred Ideas

None — discussion stayed within phase scope
