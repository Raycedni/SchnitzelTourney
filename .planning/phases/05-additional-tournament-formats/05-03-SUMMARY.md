---
phase: 05-additional-tournament-formats
plan: 03
subsystem: frontend
tags: [vue, primevue, typescript, tournament-format, draw-support]

requires:
  - phase: 05-additional-tournament-formats
    plan: 01
    provides: Backend format enums, extended DTOs, nullable winnerId for draws

provides:
  - Updated TypeScript API types with format, bracketSide, isDraw, standings support
  - Format selector dropdown on TournamentFormPage (6 formats)
  - Conditional bracket reset checkbox for Double Elimination
  - Draw recording in MatchDetailPanel for Round Robin format
  - StandingsEntry interface for future standings display

affects: [05-04, bracket-visualization]

tech-stack:
  added: [primevue/select, primevue/checkbox]
  patterns: [conditional format settings, prop-driven format behavior]

key-files:
  created: []
  modified:
    - frontend/src/api/tournaments.ts
    - frontend/src/pages/admin/TournamentFormPage.vue
    - frontend/src/components/bracket/MatchDetailPanel.vue
    - frontend/src/pages/admin/BracketViewPage.vue

decisions:
  - Draw button only enabled when both scores are filled and equal (prevents accidental draws)
  - MatchNode keeps existing behavior for draw matches (clickable for re-recording)

metrics:
  duration: 3min
  completed: 2026-04-06
  tasks: 2
  files: 4
---

# Phase 05 Plan 03: Frontend Format Selection and Draw Support Summary

Frontend format selection UI with conditional settings and draw recording for round robin -- extends all TypeScript API types for multi-format support.

## What Was Done

### Task 1: API Type Extensions and Format Selector
- Extended `TournamentResponse` with `format` and `bracketResetEnabled` fields
- Extended `BracketMatchResponse` with `bracketSide`, `isDraw`, `loserNextMatchId`, `loserNextMatchSlot`
- Extended `BracketResponse` with `format` and `standings` fields
- Added `StandingsEntry` interface with all 9 fields (participantId, userName, userPictureUrl, wins, losses, draws, points, scoreDifferential, rank)
- Made `winnerId` optional/nullable in `recordMatchResult` data parameter
- Added `format` and `bracketResetEnabled` to create/update function signatures
- Added PrimeVue `Select` dropdown with 6 format options on TournamentFormPage
- Added conditional `Checkbox` for bracket reset (visible only for DOUBLE_ELIMINATION)
- Format and bracketResetEnabled persisted on save via create/update API calls
- Format loaded from existing tournament data on edit

### Task 2: MatchDetailPanel Draw Support
- Added `format` prop with default `SINGLE_ELIMINATION` to MatchDetailPanel
- Added `supportsDraw` computed (true only for ROUND_ROBIN)
- Added `canRecordDraw` computed (requires equal non-null scores)
- Added "Record as Draw" button with severity warn, shown only for round robin
- Added draw state banner displaying "Draw" when `match.isDraw` is true
- Winner selection buttons disabled when draw is recorded
- Added `recordDraw` function calling `recordMatchResult` with `winnerId: null`
- BracketViewPage passes `bracket.format` to MatchDetailPanel via prop
- Updated `openMatchDetail` to allow re-opening draw matches

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 2 - Missing Functionality] BracketViewPage openMatchDetail for draws**
- **Found during:** Task 2
- **Issue:** `openMatchDetail` checked `!match.winner` which would block re-opening draw matches since draws also have no winner but should be re-recordable
- **Fix:** Changed condition to `(!match.winner || match.isDraw)` to allow opening draw matches
- **Files modified:** frontend/src/pages/admin/BracketViewPage.vue

## Commits

| Task | Commit | Description |
|------|--------|-------------|
| 1 | 93ba29c | feat(05-03): add API type extensions and format selector on TournamentFormPage |
| 2 | 90a1f6e | feat(05-03): add draw support to MatchDetailPanel for Round Robin |

## Known Stubs

None -- all data flows are wired to backend API. Translation keys (`format.label`, `format.singleElimination`, etc.) are DB-backed via vue-i18n and will need to be added to the text constants table.
