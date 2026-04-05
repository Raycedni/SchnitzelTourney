---
phase: 04-brackets-seeding-records
plan: 01
subsystem: database
tags: [flyway, jpa, mapstruct, mariadb, bracket, seeding, records]

requires:
  - phase: 03-tournaments-participants
    provides: Tournament and TournamentParticipant entities, tournament schema
provides:
  - BracketMatch entity with self-referencing FK for bracket tree structure
  - TournamentRecord entity with tournament-user unique constraint
  - SeedingStrategy and CompletionMode enums on Tournament entity
  - Repositories with bracket queries and JPQL leaderboard aggregation
  - DTOs and MapStruct mappers for bracket and record responses
  - 42 i18n keys for bracket and records UI in EN and DE
affects: [04-02 bracket-generation-seeding, 04-03 match-progression-completion, 04-04 records-leaderboard-ui]

tech-stack:
  added: []
  patterns: [self-referencing FK for tree structure, JPQL constructor expression for leaderboard DTO]

key-files:
  created:
    - backend/src/main/resources/db/migration/V8__add_bracket_columns_to_tournament.sql
    - backend/src/main/resources/db/migration/V9__create_bracket_match_table.sql
    - backend/src/main/resources/db/migration/V10__create_tournament_record_table.sql
    - backend/src/main/resources/db/migration/V11__seed_bracket_records_i18n_keys.sql
    - backend/src/main/java/com/schnitzeltourney/entity/SeedingStrategy.java
    - backend/src/main/java/com/schnitzeltourney/entity/CompletionMode.java
    - backend/src/main/java/com/schnitzeltourney/entity/BracketMatch.java
    - backend/src/main/java/com/schnitzeltourney/entity/TournamentRecord.java
    - backend/src/main/java/com/schnitzeltourney/repository/BracketMatchRepository.java
    - backend/src/main/java/com/schnitzeltourney/repository/TournamentRecordRepository.java
    - backend/src/main/java/com/schnitzeltourney/dto/BracketMatchResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/BracketResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/MatchResultRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentRecordResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/LeaderboardEntry.java
    - backend/src/main/java/com/schnitzeltourney/mapper/BracketMatchMapper.java
    - backend/src/main/java/com/schnitzeltourney/mapper/TournamentRecordMapper.java
  modified:
    - backend/src/main/java/com/schnitzeltourney/entity/Tournament.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentCreateRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentUpdateRequest.java
    - backend/src/main/java/com/schnitzeltourney/mapper/TournamentMapper.java

key-decisions:
  - "JPQL constructor expression for LeaderboardEntry avoids N+1 and returns pre-aggregated results"
  - "Seeding strategy and completion mode stored as VARCHAR enum strings with defaults for backward compatibility"

patterns-established:
  - "Self-referencing FK: BracketMatch.nextMatch references BracketMatch for tree navigation"
  - "JPQL constructor expression: LeaderboardEntry DTO populated directly from aggregate query"

requirements-completed: [BRKT-03, SEED-05, REC-01, REC-02]

duration: 3min
completed: 2026-04-05
---

# Phase 4 Plan 1: Data Layer Summary

**Flyway migrations V8-V11 with JPA entities, repositories, DTOs, and MapStruct mappers for bracket tree structure, tournament records, and leaderboard aggregation**

## Performance

- **Duration:** 3 min
- **Started:** 2026-04-05T21:20:33Z
- **Completed:** 2026-04-05T21:23:26Z
- **Tasks:** 2
- **Files modified:** 22

## Accomplishments
- 4 Flyway migrations establishing bracket_match table (self-referencing FK), tournament_record table (unique constraint), tournament seeding/completion columns, and 84 i18n value rows (42 keys x 2 languages)
- BracketMatch and TournamentRecord JPA entities with SeedingStrategy and CompletionMode enums added to Tournament entity
- Repositories with bracket query methods and JPQL leaderboard aggregation returning pre-built LeaderboardEntry DTOs
- 5 new DTOs, 2 new MapStruct mappers, and updated Tournament mapper/DTOs for seeding and completion mode fields

## Task Commits

Each task was committed atomically:

1. **Task 1: Flyway migrations V8-V11** - `6076321` (feat)
2. **Task 2: JPA entities, enums, repositories, DTOs, and mappers** - `687e03a` (feat)

## Files Created/Modified
- `V8__add_bracket_columns_to_tournament.sql` - Adds seeding_strategy and completion_mode columns to tournament table
- `V9__create_bracket_match_table.sql` - Creates bracket_match table with self-referencing next_match_id FK
- `V10__create_tournament_record_table.sql` - Creates tournament_record table with tournament-user unique constraint
- `V11__seed_bracket_records_i18n_keys.sql` - Seeds 42 i18n keys for brackets and records UI in EN and DE
- `SeedingStrategy.java` - Enum: RANDOM, SKILL_BASED, STREAK_BASED
- `CompletionMode.java` - Enum: AUTO_COMPLETE, MANUAL
- `BracketMatch.java` - JPA entity for bracket matches with self-referencing nextMatch FK
- `TournamentRecord.java` - JPA entity for tournament records with unique (tournament, user) constraint
- `Tournament.java` - Modified to add seedingStrategy and completionMode fields
- `BracketMatchRepository.java` - Repository with bracket query methods
- `TournamentRecordRepository.java` - Repository with JPQL leaderboard query
- `BracketMatchResponse.java` - DTO for bracket match API responses
- `BracketResponse.java` - DTO wrapping bracket data with total rounds
- `MatchResultRequest.java` - Request DTO with @NotNull winnerId
- `TournamentRecordResponse.java` - DTO for tournament record API responses
- `LeaderboardEntry.java` - DTO for leaderboard aggregation results
- `BracketMatchMapper.java` - MapStruct mapper using TournamentParticipantMapper
- `TournamentRecordMapper.java` - MapStruct mapper with picture URL generation
- `TournamentMapper.java` - Updated with seedingStrategy/completionMode mappings
- `TournamentResponse.java` - Added seedingStrategy and completionMode fields
- `TournamentCreateRequest.java` - Added seedingStrategy and completionMode fields
- `TournamentUpdateRequest.java` - Added seedingStrategy and completionMode fields

## Decisions Made
- Used JPQL constructor expression for LeaderboardEntry to avoid N+1 queries and return pre-aggregated results directly from the database
- Seeding strategy and completion mode stored as VARCHAR(20) with enum string defaults for backward compatibility with existing tournament data

## Deviations from Plan
None - plan executed exactly as written.

## Issues Encountered
None

## User Setup Required
None - no external service configuration required.

## Next Phase Readiness
- Data layer complete, ready for bracket generation service (Plan 02) and match progression (Plan 03)
- All DTOs and mappers ready for controller layer implementation
- i18n keys seeded for frontend UI development

## Self-Check: PASSED

All 17 created files verified present. Both commit hashes (6076321, 687e03a) confirmed in git log.

---
*Phase: 04-brackets-seeding-records*
*Completed: 2026-04-05*
