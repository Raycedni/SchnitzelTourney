---
phase: quick
plan: 260406-gdr
subsystem: skills-proficiency-weights
tags: [backend, frontend, skills, tournaments, seeding]
dependency_graph:
  requires: [user-skill-proficiency, tournament-service, skill-based-seeding]
  provides: [by-skill-proficiency-api, tournament-skill-weights, weighted-seeding]
  affects: [UserFormPage, SkillFormPage, TournamentFormPage, SkillBasedSeedingStrategy]
tech_stack:
  added: []
  patterns: [skill-weight-validation, weighted-average-seeding]
key_files:
  created:
    - backend/src/main/java/com/schnitzeltourney/controller/SkillProficiencyController.java
    - backend/src/main/java/com/schnitzeltourney/entity/TournamentSkillWeight.java
    - backend/src/main/java/com/schnitzeltourney/repository/TournamentSkillWeightRepository.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentSkillWeightRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentSkillWeightResponse.java
    - backend/src/main/resources/db/migration/V15__create_tournament_skill_weight.sql
    - backend/src/main/resources/db/migration/V16__seed_skill_proficiency_i18n.sql
  modified:
    - backend/src/main/java/com/schnitzeltourney/dto/UserSkillProficiencyResponse.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentCreateRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentUpdateRequest.java
    - backend/src/main/java/com/schnitzeltourney/dto/TournamentResponse.java
    - backend/src/main/java/com/schnitzeltourney/service/UserSkillProficiencyService.java
    - backend/src/main/java/com/schnitzeltourney/service/TournamentService.java
    - backend/src/main/java/com/schnitzeltourney/seeding/SkillBasedSeedingStrategy.java
    - backend/src/main/java/com/schnitzeltourney/mapper/TournamentMapper.java
    - backend/src/main/java/com/schnitzeltourney/mapper/UserSkillProficiencyMapper.java
    - frontend/src/api/users.ts
    - frontend/src/api/skills.ts
    - frontend/src/api/tournaments.ts
    - frontend/src/pages/admin/UserFormPage.vue
    - frontend/src/pages/admin/SkillFormPage.vue
    - frontend/src/pages/admin/TournamentFormPage.vue
decisions:
  - Migration versioned as V15/V16 (V10-V14 already taken by prior phases)
  - SkillProficiencyController created as separate controller (different base path from UserSkillProficiencyController)
  - Weighted seeding falls back to simple average when no weights configured
metrics:
  duration: 8min
  completed: 2026-04-06
  tasks: 3
  files: 22
---

# Quick Task 260406-gdr: Skill Assignment and Tournament Skill Weights Summary

Comprehensive skill proficiency management with per-user and per-skill editing, plus percentage-based tournament skill weight configuration for weighted seeding.

## Commits

| Task | Name | Commit | Key Files |
|------|------|--------|-----------|
| 1 | Backend: by-skill proficiency endpoint + tournament skill weights | 3c41b48 | SkillProficiencyController, TournamentSkillWeight entity, V15 migration, weighted seeding |
| 2 | Frontend: skill proficiency panels on User and Skill form pages | 82e9210 | UserFormPage.vue, SkillFormPage.vue, API clients, V16 i18n migration |
| 3 | Frontend: tournament skill weight configuration | 545f51b | TournamentFormPage.vue, tournaments.ts API types |

## What Was Built

### Backend
- **By-skill proficiency API** at `/api/skills/{skillId}/proficiencies` (GET/POST/DELETE) for managing all users' ratings from the skill edit page
- **TournamentSkillWeight** entity and `tournament_skill_weight` table with FK constraints and unique (tournament_id, skill_id)
- **Skill weight validation** in TournamentService: weights must sum to exactly 100%, all skill IDs must belong to tournament
- **Weighted seeding** in SkillBasedSeedingStrategy: when weights configured, calculates `sum(rating * weight/100)` per user; falls back to simple average when no weights exist
- **UserSkillProficiencyResponse** extended with `userName` and `userPictureUrl` for by-skill display

### Frontend
- **UserFormPage skills section**: bordered card with slider + input number per assigned skill, add dropdown for unassigned skills, trash button to remove
- **SkillFormPage user ratings section**: same pattern but showing users with ratings for the skill, add dropdown filtered to unrated users
- **TournamentFormPage skill weights**: appears when 2+ skills selected and SKILL_BASED seeding chosen; auto-distributes equally; green/red total indicator; save validation prevents non-100% submission
- **API clients**: proficiency CRUD in users.ts and skills.ts; TournamentSkillWeight type in tournaments.ts

### i18n
- V16 migration seeds 10 keys for EN/DE: skill sections, user ratings, add buttons, weight labels, validation messages

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Flyway migration version conflict**
- **Found during:** Task 1
- **Issue:** Plan specified V10 for tournament_skill_weight migration, but V10-V14 already exist
- **Fix:** Used V15 for the table and V16 for i18n seeds
- **Files modified:** V15__create_tournament_skill_weight.sql, V16__seed_skill_proficiency_i18n.sql

## Known Stubs

None - all UI sections are wired to real API endpoints with full CRUD.

## Verification

- Frontend TypeScript compilation: PASSED (vue-tsc --noEmit)
- Backend compilation: NOT VERIFIED (no JDK available in this environment; Docker build required)

## Self-Check: PASSED

All 7 created files exist. All 3 commit hashes verified.
