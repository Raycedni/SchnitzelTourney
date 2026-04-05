---
phase: 03-tournaments-participants
plan: 01
subsystem: api
tags: [spring-boot, jpa, mapstruct, flyway, tournament, rest-api]

requires:
  - phase: 02-entity-management-i18n
    provides: User, Skill, UserSkillProficiency entities, FileStorageService, MapStruct mapper patterns

provides:
  - Tournament CRUD REST API with multipart picture upload
  - Tournament status lifecycle (Draft -> Active -> Complete)
  - Tournament participant management with Draft-only guard
  - User search by name and nicknames with skill ratings
  - Tournament, tournament_skill, tournament_participant DB tables
  - Tournament i18n translation keys for EN and DE

affects: [03-02-frontend-tournament-pages, 04-brackets]

tech-stack:
  added: []
  patterns: [EntityGraph eager fetching for detail views, JPQL nickname search, status transition validation]

key-files:
  created:
    - backend/src/main/resources/db/migration/V5__create_tournament_tables.sql
    - backend/src/main/resources/db/migration/V6__seed_tournament_translation_keys.sql
    - backend/src/main/java/com/schnitzeltourney/entity/Tournament.java
    - backend/src/main/java/com/schnitzeltourney/entity/TournamentParticipant.java
    - backend/src/main/java/com/schnitzeltourney/entity/TournamentStatus.java
    - backend/src/main/java/com/schnitzeltourney/repository/TournamentRepository.java
    - backend/src/main/java/com/schnitzeltourney/repository/TournamentParticipantRepository.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentCreateRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentUpdateRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentStatusRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentParticipantRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentParticipantResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/UserSearchResult.java
    - backend/src/main/java/com/schnitzeltourney/mapper/TournamentMapper.java
    - backend/src/main/java/com/schnitzeltourney/mapper/TournamentParticipantMapper.java
    - backend/src/main/java/com/schnitzeltourney/service/TournamentService.java
    - backend/src/main/java/com/schnitzeltourney/service/TournamentParticipantService.java
    - backend/src/main/java/com/schnitzeltourney/controller/TournamentController.java
    - backend/src/main/java/com/schnitzeltourney/controller/TournamentParticipantController.java
  modified:
    - backend/src/main/java/com/schnitzeltourney/repository/UserRepository.java
    - backend/src/main/java/com/schnitzeltourney/repository/UserSkillProficiencyRepository.java

key-decisions:
  - "No unique constraint on tournament_participant (tournament_id, user_id) per D-02 -- duplicate participants intentionally allowed"
  - "EntityGraph used for findWithDetailsById to eager-fetch skills and participants in single query"
  - "User search via JPQL LEFT JOIN on nicknames collection for name+nickname matching"
  - "Participant search endpoint nested under tournament participants path for tournament-context skill ratings"
  - "TODO Phase 4 comment added for Active->Draft bracket existence check per D-11"

patterns-established:
  - "EntityGraph detail fetch: @EntityGraph(attributePaths) for avoiding N+1 on detail views"
  - "Status transition validation: switch-based guard in service layer"
  - "Draft-only modification guard: status check before participant mutations"

requirements-completed: [TOURN-01, TOURN-02, TOURN-03, TOURN-04, TOURN-05, PART-01, PART-02, PART-03]

duration: 6min
completed: 2026-04-05
---

# Phase 03 Plan 01: Tournament Backend API Summary

**Complete REST API for tournament CRUD with status lifecycle, participant management with Draft-only guard, and enriched user search with skill ratings**

## Performance

- **Duration:** 6 min
- **Started:** 2026-04-05T19:59:58Z
- **Completed:** 2026-04-05T20:05:51Z
- **Tasks:** 2/2
- **Files modified:** 22

## Accomplishments

### Task 1: Flyway migrations, entities, repositories, DTOs, and MapStruct mappers
- Created V5 migration with 3 tables: tournament, tournament_skill, tournament_participant (no unique constraint on participant per D-02)
- Created V6 migration seeding 28+ tournament i18n keys for both EN and DE
- Tournament entity with ManyToMany skills, OneToMany participants, status enum with EnumType.STRING
- TournamentParticipant entity with ManyToOne to both Tournament and User
- TournamentRepository with EntityGraph-based findWithDetailsById for eager loading
- Enhanced UserRepository with JPQL searchByNameOrNickname joining nicknames collection
- Enhanced UserSkillProficiencyRepository with findByUserIdInAndSkillIdIn for batch skill lookup
- 7 DTOs including UserSearchResult with inner SkillRating class
- TournamentMapper with list vs detail response (detail includes participant mapping via uses=TournamentParticipantMapper)
- **Commit:** 39d82ea

### Task 2: Service layer with business logic and REST controllers
- TournamentService with full CRUD, multipart picture upload/replacement, skill ID resolution
- Status lifecycle validation: Draft->Active (allowed), Active->Draft (allowed with TODO for Phase 4 bracket check), Active->Complete (allowed), Complete->any (blocked)
- TournamentParticipantService with Draft-only guard on add/remove, no duplicate prevention per D-02
- searchUsersForTournament returns users with skill ratings for tournament-associated skills, capped at 10 results
- TournamentController following UserController multipart pattern with PATCH status endpoint
- TournamentParticipantController with nested /search endpoint for tournament-context user search
- **Commit:** 96a4c6b

## Deviations from Plan

None - plan executed exactly as written.

## Known Stubs

None - all endpoints are fully wired with data sources.

## Self-Check: PASSED

All 9 key files verified present. Both commit hashes (39d82ea, 96a4c6b) verified in git log.
