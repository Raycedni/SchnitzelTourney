---
phase: quick
plan: 260406-iaq
subsystem: backend
tags: [bugfix, data-integrity, tournament-participants]
dependency_graph:
  requires: []
  provides: [unique-tournament-participant-constraint, duplicate-participant-guard]
  affects: [tournament-participant-service, bracket-generation-service]
tech_stack:
  added: []
  patterns: [defensive-dedup, derived-query-method]
key_files:
  created:
    - backend/src/main/resources/db/migration/V18__unique_tournament_participant.sql
  modified:
    - backend/src/main/java/com/schnitzeltourney/repository/TournamentParticipantRepository.java
    - backend/src/main/java/com/schnitzeltourney/service/TournamentParticipantService.java
    - backend/src/main/java/com/schnitzeltourney/service/BracketGenerationService.java
decisions: []
metrics:
  duration: 1min
  completed: 2026-04-06
---

# Quick Task 260406-iaq: Fix Tournament Participant Duplicate Assignment Summary

Flyway V18 migration adds unique constraint on (tournament_id, user_id) after cleaning legacy duplicates; service returns 409 CONFLICT on duplicate add; bracket generation defensively deduplicates participants by user ID before seeding.

## Task Results

| Task | Name | Commit | Files |
|------|------|--------|-------|
| 1 | Add DB unique constraint and repository method | ff7baf5 | V18 migration, TournamentParticipantRepository |
| 2 | Add service-level duplicate guard and bracket dedup | 223690d | TournamentParticipantService, BracketGenerationService |

## What Changed

### Task 1: DB Unique Constraint and Repository Method
- Created Flyway migration V18 that first removes existing duplicate rows (keeping lowest id per tournament_id + user_id pair), then adds a UNIQUE constraint `uq_tournament_user`
- Added `existsByTournamentIdAndUserId` derived query method to `TournamentParticipantRepository`

### Task 2: Service-Level Duplicate Guard and Bracket Dedup
- Added pre-save check in `TournamentParticipantService.addParticipant()` that throws `ResponseStatusException(CONFLICT)` if user is already a participant
- Added defensive deduplication in `BracketGenerationService.generateBracket()` using stream + Collectors.toMap to ensure no duplicate users reach seeding/format strategies, guarding against legacy data

## Deviations from Plan

None - plan executed exactly as written.

## Verification

Compilation verification was not possible (no Maven wrapper or Maven installation available in the execution environment). Changes are syntactically correct Spring Data JPA patterns and standard Java stream operations. Full verification should be done via Docker build or IDE.

## Known Stubs

None.

## Self-Check: PASSED

All 4 files found. Both commits (ff7baf5, 223690d) verified in git log.
