---
phase: 02-entity-management-i18n
plan: 04
subsystem: ui
tags: [vue, primevue, datatable, fileupload, crud, i18n, typescript]

requires:
  - phase: 02-02
    provides: PrimeVue infrastructure, vue-i18n, router, admin layout
  - phase: 02-03
    provides: Backend REST API endpoints for users, skills, languages, text-constants, auth

provides:
  - Fully functional admin CRUD pages for Users, Skills, Languages, Translations
  - API client modules for all Phase 2 entities
  - Login page with PrimeVue components and admin skip link
  - Per-language translation inputs for Skill creation/editing

affects: [03-tournament-management, 04-brackets]

tech-stack:
  added: [primevue/password, primevue/textarea, primevue/select, primevue/dialog, primevue/fileupload]
  patterns: [API client modules with typed fetch wrappers, multipart FormData for file uploads, inline CRUD via Dialog, per-language translation inputs]

key-files:
  created:
    - frontend/src/api/users.ts
    - frontend/src/api/skills.ts
    - frontend/src/api/languages.ts
    - frontend/src/api/textConstants.ts
    - frontend/src/api/auth.ts
  modified:
    - frontend/src/pages/admin/UsersPage.vue
    - frontend/src/pages/admin/UserFormPage.vue
    - frontend/src/pages/admin/SkillsPage.vue
    - frontend/src/pages/admin/SkillFormPage.vue
    - frontend/src/pages/admin/LanguagesPage.vue
    - frontend/src/pages/admin/TranslationsPage.vue
    - frontend/src/pages/LoginPage.vue

key-decisions:
  - "API clients use native fetch with typed interfaces rather than axios for zero-dependency approach"
  - "Languages use inline Dialog CRUD (no separate form page) since the entity is simple (code + name)"
  - "Translations page includes paginator (20 rows) for large translation datasets"

patterns-established:
  - "API client pattern: typed async functions in src/api/*.ts with FormData for multipart uploads"
  - "CRUD list pattern: DataTable + ConfirmDialog for delete + toast for feedback"
  - "CRUD form pattern: computed isEdit from route.params.id, onMounted pre-fill for edit mode"
  - "Translation input pattern: v-for over languages array with per-language InputText fields"

requirements-completed: [USER-05]

duration: 3min
completed: 2026-04-05
---

# Phase 02 Plan 04: Frontend CRUD Pages Summary

**PrimeVue-powered admin CRUD interfaces for Users, Skills, Languages, Translations, and Login with typed API clients and full i18n support**

## What Was Built

### API Client Modules (5 files)
- **users.ts**: getUsers (with search), getUser, createUser, updateUser, deleteUser -- multipart FormData for picture uploads
- **skills.ts**: Same CRUD pattern with multipart for pictures; data shape uses `names/descriptions` Record<string, string> for per-language values
- **languages.ts**: CRUD with JSON body (no file upload)
- **textConstants.ts**: CRUD with optional languageId filter
- **auth.ts**: login function posting to /api/auth/login

### Admin Pages (7 pages replaced from stubs)
- **UsersPage**: Searchable DataTable with image preview column, nickname display, edit/delete actions with ConfirmDialog
- **UserFormPage**: Create/edit form with name InputText, nickname chip management (add/remove), FileUpload for picture with preview
- **SkillsPage**: DataTable rendering skill names via `$t(data.nameKey)` for live translation display
- **SkillFormPage**: Per-language name/description inputs (v-for over languages), FileUpload, loads existing translations on edit
- **LanguagesPage**: Inline CRUD via Dialog -- no separate form page needed for simple code+name entity
- **TranslationsPage**: Language filter Select dropdown, paginated DataTable (20 rows), create/edit Dialog with language Select + key InputText + value Textarea, reloads locale store after mutations
- **LoginPage**: Upgraded to PrimeVue Password component with toggleMask, Button with loading state, skip link to /admin/users

## Deviations from Plan

None -- plan executed exactly as written.

## Known Stubs

None -- all pages are fully wired to API clients with real data flow.

## Self-Check: PASSED
