---
phase: 02-entity-management-i18n
plan: 02
subsystem: ui
tags: [vue-router, pinia, vue-i18n, primevue, tailwindcss-primeui, spa]

requires:
  - phase: 01-project-scaffolding
    provides: "Vite + Vue 3 + Tailwind CSS v4 frontend scaffold"
  - phase: 02-entity-management-i18n/01
    provides: "Backend translation API endpoint GET /api/translations/{locale}"
provides:
  - "Vue Router with admin routes and login route"
  - "Pinia locale store loading translations from backend API"
  - "vue-i18n configured with German default, English fallback"
  - "PrimeVue in unstyled mode with Tailwind CSS integration"
  - "AdminLayout with sidebar navigation and language switcher"
  - "Login page with auth form scaffolding"
  - "Admin page stubs for Users, Skills, Languages, Translations"
affects: [02-entity-management-i18n/04, 03-tournament-management, ui]

tech-stack:
  added: [vue-router@4, pinia@2, vue-i18n@10, primevue@4, "@primevue/themes", tailwindcss-primeui]
  patterns: [locale-store-pattern, i18n-module-export, unstyled-primevue-with-tailwind]

key-files:
  created:
    - frontend/src/i18n.ts
    - frontend/src/router/index.ts
    - frontend/src/stores/locale.ts
    - frontend/src/api/translations.ts
    - frontend/src/layouts/AdminLayout.vue
    - frontend/src/pages/LoginPage.vue
    - frontend/src/pages/admin/UsersPage.vue
    - frontend/src/pages/admin/UserFormPage.vue
    - frontend/src/pages/admin/SkillsPage.vue
    - frontend/src/pages/admin/SkillFormPage.vue
    - frontend/src/pages/admin/LanguagesPage.vue
    - frontend/src/pages/admin/TranslationsPage.vue
  modified:
    - frontend/package.json
    - frontend/src/main.ts
    - frontend/src/style.css
    - frontend/src/App.vue

key-decisions:
  - "i18n instance exported from dedicated module (not inline in main.ts) for Pinia store access"
  - "PrimeVue unstyled mode with tailwindcss-primeui bridge per D-10"
  - "No route guards on any routes per D-11 (auth not enforced)"

patterns-established:
  - "Locale store pattern: import i18n module directly, use i18n.global.setLocaleMessage() (never useI18n() in stores)"
  - "Translation loading: fetch from /api/translations/{locale}, set via Pinia store action"
  - "All visible text uses $t() function keys, zero hardcoded strings"

requirements-completed: [I18N-05, I18N-06, AUTH-02]

duration: 2min
completed: 2026-04-05
---

# Phase 02 Plan 02: Frontend Foundation Summary

**Vue SPA shell with Router, Pinia, vue-i18n loading from backend API, PrimeVue unstyled mode, AdminLayout sidebar, and login page**

## Performance

- **Duration:** 2 min
- **Started:** 2026-04-05T15:49:38Z
- **Completed:** 2026-04-05T15:52:08Z
- **Tasks:** 2
- **Files modified:** 17

## Accomplishments
- Installed vue-router, pinia, vue-i18n, primevue, tailwindcss-primeui and configured app bootstrap
- Created AdminLayout with sidebar navigation (Users, Skills, Languages, Translations) and language switcher
- Login page with auth form and "Skip to Admin" bypass link
- Six admin page stubs ready for Plan 04 CRUD implementation
- TypeScript type-check passes cleanly

## Task Commits

Each task was committed atomically:

1. **Task 1: Install frontend dependencies and configure app bootstrap** - `206ea15` (feat)
2. **Task 2: Create AdminLayout, App.vue shell, login page, and admin page stubs** - `f06d1c0` (feat)

## Files Created/Modified
- `frontend/src/i18n.ts` - Exported i18n instance (locale: de, fallback: en, legacy: false)
- `frontend/src/router/index.ts` - Vue Router with all admin routes and login
- `frontend/src/stores/locale.ts` - Pinia locale store with API-backed loading
- `frontend/src/api/translations.ts` - Fetch wrapper for /api/translations/{locale}
- `frontend/src/layouts/AdminLayout.vue` - Sidebar navigation with language switcher
- `frontend/src/pages/LoginPage.vue` - Login form with skip-to-admin link
- `frontend/src/pages/admin/UsersPage.vue` - Users list stub
- `frontend/src/pages/admin/UserFormPage.vue` - User create/edit form stub
- `frontend/src/pages/admin/SkillsPage.vue` - Skills list stub
- `frontend/src/pages/admin/SkillFormPage.vue` - Skill create/edit form stub
- `frontend/src/pages/admin/LanguagesPage.vue` - Languages list stub
- `frontend/src/pages/admin/TranslationsPage.vue` - Translations list stub
- `frontend/src/main.ts` - Wired Pinia, Router, i18n, PrimeVue (unstyled)
- `frontend/src/style.css` - Added tailwindcss-primeui plugin
- `frontend/src/App.vue` - Shell with Toast and RouterView, loads translations on mount
- `frontend/package.json` - Added 6 runtime dependencies

## Decisions Made
- i18n instance exported from dedicated module so Pinia stores can import it directly (useI18n() fails outside component setup context)
- PrimeVue configured in unstyled mode with cssLayer and tailwindcss-primeui bridge per D-10
- No route guards anywhere per D-11 (auth scaffolding only)

## Deviations from Plan

None - plan executed exactly as written.

## Known Stubs

These page stubs are intentional scaffolding for Plan 04 (CRUD implementation):
- `frontend/src/pages/admin/UsersPage.vue` - Placeholder text, no DataTable yet
- `frontend/src/pages/admin/UserFormPage.vue` - Placeholder text, no form fields yet
- `frontend/src/pages/admin/SkillsPage.vue` - Placeholder text, no DataTable yet
- `frontend/src/pages/admin/SkillFormPage.vue` - Placeholder text, no form fields yet
- `frontend/src/pages/admin/LanguagesPage.vue` - Placeholder text, no DataTable yet
- `frontend/src/pages/admin/TranslationsPage.vue` - Placeholder text, no DataTable yet

All stubs use $t() translation keys and will be completed in Plan 04.

## Issues Encountered
None

## User Setup Required
None - no external service configuration required.

## Next Phase Readiness
- Frontend infrastructure complete: routing, state, i18n, component library ready
- Plan 03 (backend service/controller layer) can proceed independently
- Plan 04 (frontend CRUD pages) depends on this plan and Plan 03

## Self-Check: PASSED

---
*Phase: 02-entity-management-i18n*
*Completed: 2026-04-05*
