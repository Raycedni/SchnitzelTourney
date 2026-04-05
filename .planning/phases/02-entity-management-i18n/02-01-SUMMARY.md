---
phase: 02-entity-management-i18n
plan: 01
subsystem: backend-data-layer
tags: [entities, flyway, jpa, security, file-storage, i18n]
dependency_graph:
  requires: [01-01]
  provides: [entities, repositories, security-config, file-storage, flyway-migrations]
  affects: [02-02, 02-03, 02-04]
tech_stack:
  added: [mapstruct-1.6.3, spring-security, springdoc-openapi-2.8.16, thumbnailator-0.4.21]
  patterns: [jpa-entity-timestamps, element-collection, permit-all-security, file-storage-service]
key_files:
  created:
    - backend/src/main/resources/db/migration/V2__create_core_entities.sql
    - backend/src/main/resources/db/migration/V3__seed_default_languages.sql
    - backend/src/main/java/com/schnitzeltourney/entity/Language.java
    - backend/src/main/java/com/schnitzeltourney/entity/TextConstant.java
    - backend/src/main/java/com/schnitzeltourney/entity/User.java
    - backend/src/main/java/com/schnitzeltourney/entity/Skill.java
    - backend/src/main/java/com/schnitzeltourney/entity/UserSkillProficiency.java
    - backend/src/main/java/com/schnitzeltourney/repository/LanguageRepository.java
    - backend/src/main/java/com/schnitzeltourney/repository/TextConstantRepository.java
    - backend/src/main/java/com/schnitzeltourney/repository/UserRepository.java
    - backend/src/main/java/com/schnitzeltourney/repository/SkillRepository.java
    - backend/src/main/java/com/schnitzeltourney/repository/UserSkillProficiencyRepository.java
    - backend/src/main/java/com/schnitzeltourney/config/SecurityConfig.java
    - backend/src/main/java/com/schnitzeltourney/config/OpenApiConfig.java
    - backend/src/main/java/com/schnitzeltourney/config/WebConfig.java
    - backend/src/main/java/com/schnitzeltourney/storage/FileStorageService.java
  modified:
    - backend/pom.xml
    - backend/src/main/resources/application.yml
    - backend/Dockerfile
    - docker-compose.yml
decisions:
  - MapStruct annotation processor ordering (mapstruct-processor before lombok) prevents compilation errors
  - Skill entity has no name/description columns; uses i18n translation keys via TextConstant table
  - BCrypt password encoder prepared but security permits all requests for v1
metrics:
  duration: 3min
  completed: "2026-04-05T15:48:00Z"
  tasks_completed: 2
  tasks_total: 2
  files_created: 16
  files_modified: 4
---

# Phase 02 Plan 01: Backend Data Foundation Summary

Complete backend data layer with Flyway migrations, JPA entities, repositories, security/OpenAPI/CORS configs, and file storage service with image resize.

## Tasks Completed

| Task | Name | Commit | Key Files |
|------|------|--------|-----------|
| 1 | Add Maven dependencies, Flyway migrations, and Docker uploads volume | 5da7d2b | pom.xml, V2/V3 migrations, application.yml, docker-compose.yml, Dockerfile |
| 2 | Create JPA entities, repositories, configs, and file storage service | 9789ed9 | 5 entities, 5 repositories, 3 configs, FileStorageService |

## What Was Built

### Maven Dependencies
- MapStruct 1.6.3 with annotation processor ordering (mapstruct-processor, lombok, lombok-mapstruct-binding)
- Spring Security starter for permit-all scaffolding
- SpringDoc OpenAPI 2.8.16 for Swagger UI
- Thumbnailator 0.4.21 for image resize

### Flyway Migrations
- V2: Creates 6 tables (language, text_constant, user, user_nicknames, skill, user_skill_proficiency) with foreign keys and unique constraints
- V3: Seeds German and English languages plus 37 translation keys per locale covering common.*, admin.*, auth.*, app.* namespaces

### JPA Entities
- Language: code/name with timestamp lifecycle callbacks
- TextConstant: ManyToOne to Language, backtick-escaped `key` column for SQL reserved word
- User: name, picturePath, @ElementCollection nicknames via user_nicknames table
- Skill: only picturePath (names/descriptions via i18n translation keys)
- UserSkillProficiency: ManyToOne to User and Skill, unique constraint on (user_id, skill_id)

### Repositories
- All 5 extend JpaRepository with custom query methods (findByCode, findByLanguageCode, findByKeyStartingWith, findByNameContainingIgnoreCase, findByUserIdAndSkillId, etc.)

### Configuration
- SecurityConfig: permit-all filter chain with BCrypt encoder ready for future auth
- OpenApiConfig: Swagger UI at /swagger-ui.html
- WebConfig: CORS for /api/** endpoints

### File Storage
- FileStorageService: validates image type (JPEG/PNG/WebP), enforces 2MB limit, resizes to 800x800, UUID filenames, path traversal protection
- Docker uploads volume mapped in docker-compose.yml

## Deviations from Plan

None - plan executed exactly as written.

## Known Stubs

None - all data layer components are fully implemented.

## Decisions Made

1. Annotation processor ordering: mapstruct-processor first, then lombok, then lombok-mapstruct-binding - prevents MapStruct running before Lombok generates getters
2. Skill entity deliberately has no name/description columns - these are i18n translation keys (skill.{id}.name, skill.{id}.description) stored in TextConstant
3. BCrypt password encoder bean created alongside permit-all security chain to support future auth activation without rearchitecting

## Self-Check: PASSED
