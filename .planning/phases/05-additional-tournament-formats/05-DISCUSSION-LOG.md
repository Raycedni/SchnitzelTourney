# Phase 5: Additional Tournament Formats - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-04-05
**Phase:** 05-additional-tournament-formats
**Areas discussed:** Format Strategy Architecture, Double Elimination UX, Round Robin Display, Format Selection UI
**Mode:** --auto (all decisions auto-selected using recommended defaults)

---

## Format Strategy Architecture

| Option | Description | Selected |
|--------|-------------|----------|
| Parallel Strategy Pattern | FormatStrategy interface + factory mirroring seeding pattern | ✓ |
| Extend existing BracketGenerationService with switch/case | Less abstraction, harder to maintain |  |

**User's choice:** [auto] Parallel Strategy Pattern (recommended default)
**Notes:** Mirrors the proven seeding strategy pattern already in the codebase.

| Option | Description | Selected |
|--------|-------------|----------|
| Reuse BracketMatch with discriminator column | Minimal schema changes, one table for all formats | ✓ |
| Separate entity per format | More normalized but many more tables/migrations |  |

**User's choice:** [auto] Reuse BracketMatch with discriminator (recommended default)

---

## Double Elimination UX

| Option | Description | Selected |
|--------|-------------|----------|
| Side-by-side bracket trees | Winners top/left, losers below/right, Grand Final connecting | ✓ |
| Tabbed view | Separate tabs for winners/losers bracket |  |
| Single tree with color coding | One tree with visual differentiation |  |

**User's choice:** [auto] Side-by-side bracket trees (recommended default)

| Option | Description | Selected |
|--------|-------------|----------|
| Configurable bracket reset | Admin toggles during tournament setup | ✓ |
| Always bracket reset | Standard double elimination rules |  |
| Never bracket reset | Simplified, one Grand Final only |  |

**User's choice:** [auto] Configurable bracket reset (recommended default)

---

## Round Robin Display

| Option | Description | Selected |
|--------|-------------|----------|
| Standings table + match matrix | W/L/D columns with points, plus head-to-head grid | ✓ |
| Standings table only | Simpler, no matrix view |  |
| Schedule view | Match-by-match chronological list |  |

**User's choice:** [auto] Standings table + match matrix (recommended default)

| Option | Description | Selected |
|--------|-------------|----------|
| Points-based (3/1/0) with H2H tiebreaker | Standard tournament ranking | ✓ |
| Win percentage | Simpler, no draws |  |

**User's choice:** [auto] Points-based with tiebreakers (recommended default)

---

## Format Selection UI

| Option | Description | Selected |
|--------|-------------|----------|
| Dropdown above seeding strategy | Format choice may constrain seeding options | ✓ |
| Radio buttons/cards | More visual but takes more space |  |

**User's choice:** [auto] Dropdown above seeding strategy (recommended default)

| Option | Description | Selected |
|--------|-------------|----------|
| Inline collapsible section | Conditional format-specific settings below selector | ✓ |
| Config modal/dialog | Separate dialog for format settings |  |

**User's choice:** [auto] Inline collapsible section (recommended default)

---

## Claude's Discretion

- SVG layout algorithms for each new format
- API endpoint structure for format-specific operations
- Migration numbering, match scheduling, placement calculation
- Format-specific edge cases (draws, byes in non-elimination formats)

## Deferred Ideas

None
