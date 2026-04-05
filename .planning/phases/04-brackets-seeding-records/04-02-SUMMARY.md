---
phase: 04-brackets-seeding-records
plan: 02
subsystem: backend-business-logic
tags: [seeding, bracket-generation, match-progression, records, strategy-pattern]
dependency_graph:
  requires: ["04-01 entities/repos/DTOs/mappers"]
  provides: ["seeding strategies", "bracket generation algorithm", "match progression", "record generation", "bracket REST API", "records REST API"]
  affects: ["TournamentService (bracket check on status revert)"]
tech_stack:
  added: []
  patterns: ["Strategy Pattern for seeding", "Factory Pattern for strategy selection", "recursive halving bracket algorithm"]
key_files:
  created:
    - backend/src/main/java/com/schnitzeltourney/seeding/SeedingStrategyInterface.java
    - backend/src/main/java/com/schnitzeltourney/seeding/SeedingStrategyFactory.java
    - backend/src/main/java/com/schnitzeltourney/seeding/RandomSeedingStrategy.java
    - backend/src/main/java/com/schnitzeltourney/seeding/SkillBasedSeedingStrategy.java
    - backend/src/main/java/com/schnitzeltourney/seeding/StreakBasedSeedingStrategy.java
    - backend/src/main/java/com/schnitzeltourney/service/BracketGenerationService.java
    - backend/src/main/java/com/schnitzeltourney/service/BracketService.java
    - backend/src/main/java/com/schnitzeltourney/service/RecordService.java
    - backend/src/main/java/com/schnitzeltourney/controller/BracketController.java
    - backend/src/main/java/com/schnitzeltourney/controller/RecordController.java
  modified:
    - backend/src/main/java/com/schnitzeltourney/service/TournamentService.java
decisions:
  - "Top-down save order for bracket matches to satisfy FK constraints (final match saved first)"
  - "Placement calculation uses elimination-round sorting: later elimination = better placement"
  - "Streak score = sum(wins - losses) over last 5 records; cold-start falls back to avg skill rating"
metrics:
  duration: "4min"
  completed: "2026-04-05"
---

# Phase 04 Plan 02: Backend Business Logic Summary

Strategy Pattern seeding (Random, Skill-based, Streak-based with cold-start fallback), bracket generation with recursive halving and BYE auto-resolution, match progression with winner advancement, tournament completion with placement records, and full REST API for brackets and records.

## What Was Built

### Task 1: Seeding Strategy Pattern and Bracket Generation Algorithm (a97d514)

Created the `com.schnitzeltourney.seeding` package with Strategy Pattern implementation:

- **SeedingStrategyInterface** -- defines `getType()` and `seed()` contract
- **SeedingStrategyFactory** -- Spring-injected list of strategies, lookup by enum type
- **RandomSeedingStrategy** -- `Collections.shuffle()` with sequential seed positions
- **SkillBasedSeedingStrategy** -- averages `UserSkillProficiency` ratings across tournament skills, sorts descending; users with no ratings default to 0
- **StreakBasedSeedingStrategy** -- sum of (wins - losses) over last 5 `TournamentRecord` entries; cold-start users with no records fall back to average skill rating (SEED-06, D-08)

**BracketGenerationService** implements the full bracket generation algorithm:
- Power-of-2 bracket sizing via `Integer.highestOneBit`
- Recursive halving algorithm for standard seeding matchup placement
- Round 1 match creation with BYE detection (seed position > participant count)
- Higher rounds built bottom-up with `nextMatch` and `nextMatchSlot` references
- Top-down persistence order for FK constraint satisfaction
- BYE auto-resolution: winner set and advanced to parent match slot

### Task 2: Services and REST Controllers (b1e5529)

**BracketService** -- core tournament engine service:
- `generateBracket()`: validates DRAFT status, calls generation service, transitions to ACTIVE
- `getBracket()`: retrieves and maps bracket matches
- `deleteBracket()`: validates no records exist, deletes matches, reverts to DRAFT
- `recordMatchResult()`: validates winner, sets scores, advances to next match; auto-completes if final match with AUTO_COMPLETE mode
- `completeTournament()`: validates all matches resolved, calculates placements by elimination round, generates TournamentRecord entries

**RecordService** -- leaderboard and records queries:
- `getLeaderboard()`: aggregated stats via JPQL constructor expression
- `getUserRecords()` and `getTournamentRecords()`: filtered record lists

**BracketController** (5 endpoints under `/api/tournaments/{tournamentId}`):
- POST `/bracket` (201), GET `/bracket`, DELETE `/bracket` (204)
- PATCH `/matches/{matchId}`, POST `/complete`

**RecordController** (3 endpoints under `/api/records`):
- GET `/` (leaderboard), GET `/users/{userId}`, GET `/tournaments/{tournamentId}`

**TournamentService** modification: replaced Phase 4 TODO with bracket existence check -- Active-to-Draft revert now throws 400 if bracket matches exist.

## Deviations from Plan

None -- plan executed exactly as written.

## Decisions Made

1. **Top-down save order** -- Final match saved first so child matches can reference it via `next_match_id` FK. This avoids a two-pass save approach.
2. **Placement by elimination round** -- Participants eliminated in the same round share the same base placement (e.g., both semi-final losers get placement 3). Winner gets placement 1 with 0 losses.
3. **Cold-start streak score** -- Falls back to average skill proficiency rating rather than a fixed default, giving meaningful differentiation for new players with skill data.

## Known Stubs

None -- all services and controllers are fully wired with real data sources and logic.

## Self-Check: PASSED

All 10 created files verified. Both commits (a97d514, b1e5529) confirmed in git log.
