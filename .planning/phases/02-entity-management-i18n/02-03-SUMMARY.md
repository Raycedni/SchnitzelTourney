---
phase: 02-entity-management-i18n
plan: 03
subsystem: backend-api
tags: [dto, mapstruct, services, controllers, rest-api, i18n, file-upload]
dependency_graph:
  requires: [02-01]
  provides: [rest-api, translation-endpoint, file-serving, auth-scaffold]
  affects: [frontend-api-integration]
tech_stack:
  added: [mapstruct-mappers, spring-services, rest-controllers, springdoc-tags]
  patterns: [dto-entity-mapping, computed-response-fields, translation-key-lifecycle, multipart-upload]
key_files:
  created:
    - backend/src/main/java/com/schnitzeltourney/dto/*.java (12 files)
    - backend/src/main/java/com/schnitzeltourney/mapper/*.java (5 files)
    - backend/src/main/java/com/schnitzeltourney/service/*.java (6 files)
    - backend/src/main/java/com/schnitzeltourney/controller/*.java (8 files)
  modified: []
decisions:
  - Skill translation keys managed via find+deleteAll instead of derived deleteByKeyStartingWith (safer across JPA implementations)
  - pictureUrl computed in MapStruct mapper via @Named qualifier for User, manually set in service for Skill
  - skillNameKey set in service layer post-mapping since it depends on entity ID
metrics:
  duration: 3min
  completed: 2026-04-05
  tasks: 3
  files: 31
---

# Phase 02 Plan 03: Backend API Layer Summary

Complete REST API with 31 files: 12 DTOs, 5 MapStruct mappers, 6 services, and 8 controllers covering Language, TextConstant, Translation, User, Skill, UserSkillProficiency, Auth, and File endpoints.

## What Was Built

### Task 1: DTO Classes (12 files)
- Request/Response DTOs for all entities with Jakarta validation annotations
- `SkillCreateRequest` accepts per-locale `Map<String, String>` for names and descriptions
- `UserResponse` and `SkillResponse` include computed `pictureUrl` fields
- `LoginRequest` with username/password for auth scaffold

### Task 2: MapStruct Mappers and Services (11 files)
- 5 MapStruct mapper interfaces with `componentModel = "spring"`
- `UserMapper` uses `@Named("toPictureUrl")` qualifier for computed pictureUrl
- `SkillMapper` and `UserSkillProficiencyMapper` use `@Mapping(target = ..., ignore = true)` for fields set in service
- `SkillService` manages full translation key lifecycle: creates `skill.{id}.name` and `skill.{id}.description` for all active languages on create, upserts on update, bulk deletes on skill deletion
- `TranslationService.getTranslationsForLocale()` returns flat `Map<String, String>` for vue-i18n consumption
- `UserService` integrates FileStorageService for picture upload/update/delete

### Task 3: REST Controllers (8 files)
- Full CRUD endpoints for Languages, TextConstants, Users, Skills, UserSkillProficiency
- `TranslationController` at `GET /api/translations/{locale}` returns flat JSON for vue-i18n
- `UserController` and `SkillController` use `@RequestPart` for multipart form-data (JSON + file)
- `AuthController` scaffold at `POST /api/auth/login` returns 200 without enforcement
- `FileController` at `GET /api/files/{filename}` serves images with content type detection
- All controllers annotated with `@Tag` for Swagger UI grouping

## Decisions Made

1. **find+deleteAll over derived delete**: Used `findByKeyStartingWith` + `deleteAll` instead of `deleteByKeyStartingWith` for skill translation cleanup -- derived delete with `StartingWith` has inconsistent JPA support
2. **pictureUrl mapping strategy**: UserMapper uses MapStruct `@Named` qualifier; SkillMapper/UserSkillProficiencyMapper set computed fields in service layer post-mapping since they depend on entity ID
3. **Upsert pattern for skill translations**: Update uses findByLanguageIdAndKey with orElseGet to create-or-update translation entries

## Deviations from Plan

None - plan executed exactly as written.

## Verification

- 12 DTO files exist with validation annotations
- 5 mapper files with `componentModel = "spring"`
- 6 service files with business logic
- 8 controller files with REST endpoints
- All file counts verified via automated checks
- Maven compilation not verified (mvn not available in environment -- will compile during Docker build)

## Commits

| Task | Commit | Description |
|------|--------|-------------|
| 1 | 4e3b498 | 12 DTO classes with validation annotations |
| 2 | 5f70b8f | 5 MapStruct mappers and 6 service classes |
| 3 | 38abab8 | 8 REST controllers with full API surface |

## Self-Check: PASSED
