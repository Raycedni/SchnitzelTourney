---
phase: 05-additional-tournament-formats
plan: 01
subsystem: api
tags: [strategy-pattern, tournament-format, flyway, mapstruct, spring]

requires:
  - phase: 04-bracket-records
    provides: BracketMatch entity, BracketService, BracketGenerationService, placement logic

provides:
  - FormatStrategy interface for pluggable tournament format implementations
  - FormatStrategyFactory for Spring auto-wired format resolution
  - SingleEliminationFormat extracted from inline service logic
  - TournamentFormat and BracketSide enums
  - Schema columns for format, bracket_reset, bracket_side, loser routing
  - Extended DTOs and mappers for multi-format support

affects: [05-02, 05-03, 05-04, frontend-bracket-ui]

tech-stack:
  added: []
  patterns: [FormatStrategy pattern mirroring SeedingStrategy, factory-based strategy resolution]

key-files:
  created:
    - backend/src/main/java/com/schnitzeltourney/format/FormatStrategy.java
    - backend/src/main/java/com/schnitzeltourney/format/FormatStrategyFactory.java
    - backend/src/main/java/com/schnitzeltourney/format/SingleEliminationFormat.java
    - backend/src/main/java/com/schnitzeltourney/entity/TournamentFormat.java
    - backend/src/main/java/com/schnitzeltourney/entity/BracketSide.java
    - backend/src/main/java/com/schnitzeltourney/dto/StandingsEntry.java
    - backend/src/main/resources/db/migration/V12__add_format_columns.sql
    - backend/src/main/resources/db/migration/V13__seed_format_i18n_keys.sql
  modified:
    - backend/src/main/java/com/schnitzeltourney/entity/Tournament.java
    - backend/src/main/java/com/schnitzeltourney/entity/BracketMatch.java
    - backend/src/main/java/com/schnitzeltourney/dto/BracketResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/BracketMatchResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/MatchResultRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentCreateRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentUpdateRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentResponse.java
    - backend/src/main/java/com/schnitzeltourney/mapper/BracketMatchMapper.java
    - backend/src/main/java/com/schnitzeltourney/mapper/TournamentMapper.java
    - backend/src/main/java/com/schnitzeltourney/service/BracketGenerationService.java
    - backend/src/main/java/com/schnitzeltourney/service/BracketService.java

key-decisions:
  - "FormatStrategy interface mirrors SeedingStrategyInterface for consistency"
  - "SingleEliminationFormat returns matches in top-down save order, does not persist"
  - "BracketService delegates all format-specific logic to FormatStrategy"
  - "MatchResultRequest winnerId made nullable to support draw-capable formats"

patterns-established:
  - "FormatStrategy: interface + factory + Spring auto-wiring for tournament formats"
  - "Format-agnostic services: BracketGenerationService and BracketService delegate to strategies"

requirements-completed: [FMT-01, FMT-07]

duration: 4min
completed: 2026-04-06
---

# Phase 05 Plan 01: Format Strategy Foundation Summary

**Strategy pattern infrastructure for multi-format tournaments with SingleEliminationFormat extraction preserving existing behavior**

## What Was Done

### Task 1: Flyway migrations, enums, and entity/DTO/mapper modifications
- Created V12 migration adding `format` and `bracket_reset_enabled` to tournament table, `bracket_side`, `loser_next_match_id`, and `loser_next_match_slot` to bracket_match table
- Created V13 migration seeding 50+ i18n keys for format names, labels, standings terms, and bracket-specific vocabulary (EN/DE)
- Added `TournamentFormat` enum (SINGLE_ELIMINATION, DOUBLE_ELIMINATION, CONSOLATION, ROUND_ROBIN, KING_OF_THE_HILL, STEPLADDER)
- Added `BracketSide` enum (MAIN, WINNERS, LOSERS, CONSOLATION, GRAND_FINAL)
- Extended Tournament entity with format and bracketResetEnabled fields
- Extended BracketMatch entity with bracketSide, loserNextMatch, and loserNextMatchSlot fields
- Removed @NotNull from MatchResultRequest.winnerId to support draws
- Extended BracketMatchResponse with bracketSide, isDraw, loserNextMatchId, loserNextMatchSlot
- Extended BracketResponse with format and standings (List of StandingsEntry)
- Created StandingsEntry DTO for round-robin standings
- Extended TournamentCreate/Update/Response DTOs with format and bracketResetEnabled
- Updated BracketMatchMapper with isDraw expression and loser routing mappings
- Updated TournamentMapper with format and bracketResetEnabled in all mapping methods

### Task 2: FormatStrategy interface, factory, SingleEliminationFormat, and service refactoring
- Created FormatStrategy interface with generateMatches, advanceWinner, handleLoser, isComplete, calculatePlacements, supportsDraw
- Created FormatStrategyFactory mirroring SeedingStrategyFactory pattern
- Extracted SingleEliminationFormat from BracketGenerationService: calculateBracketSize, generateMatchups, match tree construction, BYE resolution, placement calculation
- Refactored BracketGenerationService to be format-agnostic: seeds via SeedingStrategyFactory, generates via FormatStrategyFactory
- Refactored BracketService: nullable winnerId handling, format-aware advancement via advanceWinner/handleLoser, format-aware completion via isComplete, format-aware placements via calculatePlacements
- BracketService.getBracket now fetches Tournament to set format on response
- Removed private calculatePlacements and findUserByIdInParticipants from BracketService

## Deviations from Plan

None - plan executed exactly as written.

## Commits

| Task | Commit | Description |
|------|--------|-------------|
| 1 | f250383 | Schema migrations, enums, entity/DTO/mapper extensions |
| 2 | c1bb405 | FormatStrategy pattern, SingleEliminationFormat extraction, service refactoring |

## Known Stubs

None - all data paths are fully wired. Format defaults to SINGLE_ELIMINATION, bracketSide defaults to MAIN, ensuring backward compatibility.

## Verification Notes

Maven compilation could not be verified in this environment (no JDK/Maven/Docker available in WSL). All code follows established project patterns exactly (entity annotations, mapper expressions, factory pattern). Compilation should be verified when the full build environment is available.
