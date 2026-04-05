---
phase: 03-tournaments-participants
verified: 2026-04-05T23:00:00Z
status: passed
score: 18/18 must-haves verified
re_verification:
  previous_status: gaps_found
  previous_score: 16/18
  gaps_closed:
    - "TournamentsPage skill count column header now has seeded translation (admin.tournaments.skillCount EN+DE in V7)"
    - "TournamentsPage participant count column header now has seeded translation (admin.tournaments.participantCount EN+DE in V7)"
    - "Inline user creation dialog button now has seeded translation (admin.tournaments.createAndAssign EN+DE in V7)"
  gaps_remaining: []
  regressions: []
human_verification:
  - test: "Navigate to /admin/tournaments and verify skill count and participant count column headers display translated text"
    expected: "Column headers show 'Skills' and 'Participants' (EN) or 'Faehigkeiten' and 'Teilnehmer' (DE) — not raw key strings"
    why_human: "Requires running app + DB with Flyway V7 migration applied to visually confirm key resolution"
  - test: "Open a DRAFT tournament in edit mode, click 'New User' button and verify the dialog button label"
    expected: "Button shows 'Create & Assign' (EN) or 'Erstellen & Zuweisen' (DE) — not raw key admin.tournaments.createAndAssign"
    why_human: "Requires running app to visually confirm i18n key resolves after V7 migration"
  - test: "Full participant workflow: create a skill, assign proficiency to a user, open a tournament using that skill, search for the user in the AutoComplete"
    expected: "Dropdown shows user photo, skill name (translated via skill.{id}.name key), and rating number"
    why_human: "Data-flow through skill rating requires live DB state with skills, users, and proficiency records"
  - test: "Status lifecycle: create tournament -> Start -> Complete; verify participant actions are blocked in Active/Complete"
    expected: "ACTIVE: frozen banner shown, search UI hidden, remove buttons hidden, 'Complete Tournament' and 'Revert to Draft' buttons visible. COMPLETE: gray banner shown, no status buttons."
    why_human: "Multi-step conditional UI requires running app navigation"
---

# Phase 03: Tournaments & Participants Verification Report

**Phase Goal:** Admins can create tournaments, associate skills, assign participants with a rich search UI, and manage tournament lifecycle status
**Verified:** 2026-04-05T23:00:00Z
**Status:** passed
**Re-verification:** Yes — after gap closure (03-03 V7 patch migration)

---

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | POST /api/tournaments creates tournament with name, picture, skills | VERIFIED | TournamentController.create() with multipart, TournamentService.create() stores file + resolves skillIds |
| 2 | GET /api/tournaments returns list with status, skill count, participant count | VERIFIED | TournamentController.findAll() -> TournamentService.findAll() -> tournamentMapper.toListResponse() sets participantCount and skillCount |
| 3 | GET /api/tournaments/{id} returns single tournament with skills and participants | VERIFIED | TournamentController.findById() -> TournamentService.findById() with EntityGraph eager-fetch |
| 4 | DELETE /api/tournaments/{id} removes tournament and cascades | VERIFIED | TournamentController.delete() -> TournamentService.delete(); V5 has ON DELETE CASCADE on tournament_skill and tournament_participant |
| 5 | PATCH /api/tournaments/{id}/status transitions with validation | VERIFIED | TournamentService.updateStatus() switch-based guard: DRAFT->ACTIVE only, ACTIVE->DRAFT or COMPLETE, COMPLETE blocked |
| 6 | POST /api/tournaments/{id}/participants adds participant, blocked when not DRAFT | VERIFIED | TournamentParticipantService.addParticipant() checks TournamentStatus.DRAFT at line 45 |
| 7 | DELETE /api/tournaments/{id}/participants/{pid} removes participant, blocked when not DRAFT | VERIFIED | TournamentParticipantService.removeParticipant() checks DRAFT status at line 65 |
| 8 | GET /api/tournaments/{id}/participants/search returns users with skill ratings | VERIFIED | TournamentParticipantController.searchUsers() -> participantService.searchUsersForTournament() with JPQL nickname join |
| 9 | Admin sees Tournaments link in sidebar navigation | VERIFIED | AdminLayout.vue line 42: to="/admin/tournaments"; V6 seeds admin.nav.tournaments EN+DE |
| 10 | Admin can view tournament list with status badges, skill count column header, participant count column header | VERIFIED | TournamentsPage.vue DataTable lines 106-107 use $t('admin.tournaments.skillCount') and $t('admin.tournaments.participantCount'); V7 seeds both keys EN+DE |
| 11 | Admin can create tournament with name, picture, skill multi-select | VERIFIED | TournamentFormPage.vue: InputText for name, FileUpload, MultiSelect; createTournament() on save |
| 12 | Admin can edit tournament metadata with participant section below | VERIFIED | TournamentFormPage.vue: isEdit computed, onMounted loads data, participant section gated by v-if="isEdit" |
| 13 | AutoComplete search shows image + skill ratings per D-01 | VERIFIED | TournamentFormPage.vue lines 346-384: AutoComplete :delay="300" :minLength="1", custom #option template with pictureUrl and skillRatings; opacity-40 for already-assigned users |
| 14 | Selecting already-assigned user opens duplicate dialog per D-02 | VERIFIED | onUserSelected() calls isParticipantAssigned(); if true, showDuplicateDialog=true; Dialog with Insert as Double, Move, Cancel |
| 15 | Admin can create user inline and auto-assign per D-04/D-05/D-06 | VERIFIED | createAndAssign() calls createUser() then addParticipant(); button at line 448 uses $t('admin.tournaments.createAndAssign'); V7 seeds that key EN+DE |
| 16 | Admin can remove participant from card grid when DRAFT per D-03 | VERIFIED | Card grid with remove button gated by v-if="tournament?.status === 'DRAFT'"; onRemoveParticipant calls removeParticipant() API |
| 17 | Frozen banner shown when Active or Complete per D-10 | VERIFIED | TournamentFormPage.vue: bg-yellow-50 banner for ACTIVE (line 332), bg-gray-100 banner for COMPLETE (line 337) |
| 18 | Status transition buttons per D-09/D-11 | VERIFIED | Start Tournament (DRAFT only), Complete Tournament (ACTIVE only), Revert to Draft (ACTIVE only); changeStatus() calls updateTournamentStatus() |

**Score:** 18/18 truths verified

---

### Required Artifacts

| Artifact | Expected | Status | Details |
|----------|----------|--------|---------|
| `backend/src/main/resources/db/migration/V5__create_tournament_tables.sql` | tournament, tournament_skill, tournament_participant tables | VERIFIED | All 3 tables present; ON DELETE CASCADE on FK references |
| `backend/src/main/resources/db/migration/V6__seed_tournament_translation_keys.sql` | Tournament i18n keys EN+DE | VERIFIED | 25 key pairs for nav, form labels, status labels, action labels |
| `backend/src/main/resources/db/migration/V7__patch_missing_tournament_i18n_keys.sql` | Three missing i18n key pairs EN+DE | VERIFIED | 6 INSERT rows: admin.tournaments.skillCount, participantCount, createAndAssign for EN and DE |
| `backend/src/main/java/com/schnitzeltourney/entity/TournamentStatus.java` | DRAFT, ACTIVE, COMPLETE enum | VERIFIED | All 3 values present |
| `backend/src/main/java/com/schnitzeltourney/entity/Tournament.java` | Tournament entity | VERIFIED | ManyToMany skills, OneToMany participants, EnumType.STRING status |
| `backend/src/main/java/com/schnitzeltourney/entity/TournamentParticipant.java` | TournamentParticipant entity | VERIFIED | ManyToOne Tournament and User, seedPosition field |
| `backend/src/main/java/com/schnitzeltourney/repository/TournamentRepository.java` | JPA repository with EntityGraph | VERIFIED | findWithDetailsById uses @EntityGraph(attributePaths = {"skills", "participants", "participants.user"}) |
| `backend/src/main/java/com/schnitzeltourney/repository/TournamentParticipantRepository.java` | Participant repository | VERIFIED | findByTournamentId present |
| `backend/src/main/java/com/schnitzeltourney/repository/UserRepository.java` | searchByNameOrNickname JPQL | VERIFIED | JPQL with LEFT JOIN u.nicknames for name+nickname matching |
| `backend/src/main/java/com/schnitzeltourney/dto/TournamentResponse.java` | DTO with id, name, status, skillIds, participants, counts | VERIFIED | All fields present including participantCount, skillCount |
| `backend/src/main/java/com/schnitzeltourney/dto/UserSearchResult.java` | DTO with skillRatings | VERIFIED | Inner SkillRating class with skillId, skillNameKey, rating |
| `backend/src/main/java/com/schnitzeltourney/mapper/TournamentMapper.java` | MapStruct mapper | VERIFIED | toListResponse, toDetailResponse, toEntity, updateEntity |
| `backend/src/main/java/com/schnitzeltourney/service/TournamentService.java` | Service with CRUD + status transitions | VERIFIED | All methods wired; status switch guard present |
| `backend/src/main/java/com/schnitzeltourney/service/TournamentParticipantService.java` | Service with Draft guard + user search | VERIFIED | addParticipant and removeParticipant check DRAFT at lines 45 and 65 |
| `backend/src/main/java/com/schnitzeltourney/controller/TournamentController.java` | REST controller: findAll, findById, create, update, delete, updateStatus | VERIFIED | All 6 endpoints present |
| `backend/src/main/java/com/schnitzeltourney/controller/TournamentParticipantController.java` | Participant endpoints: list, add, remove, search | VERIFIED | All 4 endpoints present |
| `frontend/src/api/tournaments.ts` | TypeScript API client | VERIFIED | 13 exports (10 functions + 3 interfaces) |
| `frontend/src/router/index.ts` | 3 tournament routes | VERIFIED | tournaments, tournaments/new, tournaments/:id/edit all at lines 18-20 |
| `frontend/src/layouts/AdminLayout.vue` | Tournaments nav link | VERIFIED | RouterLink to="/admin/tournaments" at line 42 |
| `frontend/src/pages/admin/TournamentsPage.vue` | Tournament list page with DataTable | VERIFIED | DataTable with status badges, search, picture, sortable name, skill/participant count columns |
| `frontend/src/pages/admin/TournamentFormPage.vue` | Form + participant management | VERIFIED | All D-01 through D-11 features present and wired |

---

### Key Link Verification

| From | To | Via | Status | Details |
|------|----|-----|--------|---------|
| `TournamentController` | `TournamentService` | constructor injection | WIRED | `private final TournamentService tournamentService` (@RequiredArgsConstructor) |
| `TournamentService` | `TournamentRepository` | JPA repository | WIRED | `tournamentRepository.save()` called in create, update, updateStatus |
| `TournamentParticipantService` | `tournament.getStatus()` | Draft status guard | WIRED | `tournament.getStatus() != TournamentStatus.DRAFT` check at lines 45 and 65 |
| `TournamentFormPage.vue` | `/api/tournaments` | fetch calls in tournaments.ts | WIRED | createTournament(), updateTournament(), getTournament() imported and called |
| `AdminLayout.vue` | `/admin/tournaments` | RouterLink | WIRED | to="/admin/tournaments" at line 42 |
| `router/index.ts` | `TournamentsPage.vue` | route definition | WIRED | `{ path: 'tournaments', component: () => import('@/pages/admin/TournamentsPage.vue') }` |
| `V7__patch_missing_tournament_i18n_keys.sql` | `text_constant` table | Flyway migration auto-run | WIRED | INSERT INTO text_constant with all 3 key pairs; Flyway runs on startup |

---

### Data-Flow Trace (Level 4)

| Artifact | Data Variable | Source | Produces Real Data | Status |
|----------|---------------|--------|--------------------|--------|
| `TournamentsPage.vue` | `tournaments` | getTournaments() -> fetch('/api/tournaments') -> TournamentService.findAll() -> tournamentRepository.findAll() | Yes — DB query via Spring Data | FLOWING |
| `TournamentFormPage.vue` | `tournament` | getTournament(id) -> fetch('/api/tournaments/{id}') -> TournamentService.findById() -> tournamentRepository.findWithDetailsById() | Yes — EntityGraph DB query | FLOWING |
| `TournamentFormPage.vue` | `participants` | Loaded from tournament.participants on edit mount; updated on add/remove | Yes — populated from TournamentResponse.participants array | FLOWING |
| `TournamentFormPage.vue` | `filteredUsers` | searchUsersForTournament() -> participantService.searchUsersForTournament() -> userRepository.searchByNameOrNickname() | Yes — JPQL query with nickname join | FLOWING |
| `TournamentFormPage.vue` | `skills` (MultiSelect options) | getSkills() -> /api/skills -> SkillService.findAll() -> skillRepository.findAll() | Yes — DB query; nameKey set as "skill.{id}.name" | FLOWING |

---

### Behavioral Spot-Checks

Step 7b: SKIPPED — tests require a running Docker stack (backend + MariaDB). No runnable entry points available without `docker compose up`.

---

### Requirements Coverage

| Requirement | Source Plan | Description | Status | Evidence |
|-------------|-------------|-------------|--------|----------|
| TOURN-01 | 03-01, 03-02 | Admin can create tournaments with name and picture | SATISFIED | POST /api/tournaments (multipart) + TournamentFormPage.vue create flow |
| TOURN-02 | 03-01, 03-02 | Admin can assign skills to a tournament | SATISFIED | MultiSelect in TournamentFormPage.vue; TournamentService.create() resolves skillIds from SkillRepository |
| TOURN-03 | 03-01, 03-02 | Admin can load existing tournaments | SATISFIED | GET /api/tournaments (list) + GET /api/tournaments/{id} (detail); TournamentsPage.vue calls getTournaments() on mount |
| TOURN-04 | 03-01, 03-02 | Admin can delete tournaments | SATISFIED | DELETE /api/tournaments/{id} with cascade; TournamentsPage.vue confirm dialog calls deleteTournament() |
| TOURN-05 | 03-01, 03-02 | Tournament has status lifecycle (Draft -> Active -> Complete) | SATISFIED | TournamentStatus enum; TournamentService.updateStatus() switch guard; status buttons in TournamentFormPage.vue |
| PART-01 | 03-01, 03-02 | Admin can assign users via searchable dropdown with image preview | SATISFIED | AutoComplete in TournamentFormPage.vue with custom option template showing pictureUrl and skill ratings |
| PART-02 | 03-01, 03-02 | Admin can create new users inline during assignment | SATISFIED | Dialog in TournamentFormPage.vue calls createUser() then addParticipant(); button label seeded via V7 |
| PART-03 | 03-01, 03-02 | Admin can remove participants before bracket generation | SATISFIED | Remove button gated by tournament.status === 'DRAFT'; removeParticipant() API called; backend enforces DRAFT guard |

All 8 phase requirements satisfied. No orphaned requirements.

---

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
|------|------|---------|----------|--------|
| `TournamentParticipantService.java` | 119 | `skillNameKey` constructed as `"skill." + usp.getSkill().getId() + ".name"` (ID-based) | Info | Not a bug — matches SkillService pattern. Skills registered via admin UI create matching text_constant rows. Works correctly when skills created through the system. |

No blockers. No warnings. The three previously-flagged missing i18n key warnings are resolved by V7.

---

### Human Verification Required

#### 1. Column Header Translation Display

**Test:** Navigate to `/admin/tournaments` in the running application (with Flyway V7 applied)
**Expected:** Skill count and participant count columns display "Skills" and "Participants" (or "Faehigkeiten" and "Teilnehmer" in DE) — not raw key strings
**Why human:** Requires running app with DB to confirm vue-i18n resolves V7-seeded keys correctly

#### 2. Create & Assign Button Label

**Test:** Open any DRAFT tournament in edit mode, click "New User" button
**Expected:** Dialog button shows "Create & Assign" (EN) or "Erstellen & Zuweisen" (DE) — not raw key `admin.tournaments.createAndAssign`
**Why human:** Requires running app to confirm i18n key resolution after V7 migration

#### 3. AutoComplete User Search with Skill Ratings

**Test:** Create a skill via `/admin/skills`, assign proficiency to a user, then search for that user in a tournament's participant AutoComplete
**Expected:** Dropdown shows user photo, skill name (translated via skill.{id}.name key), and rating number
**Why human:** Requires live DB state with skills, users, and proficiency records

#### 4. Full Status Lifecycle

**Test:** Create tournament -> Start -> Complete; verify participant actions are blocked in Active/Complete
**Expected:** ACTIVE: frozen banner shown, search UI hidden, remove buttons hidden, "Complete Tournament" and "Revert to Draft" buttons visible. COMPLETE: gray banner shown, no status buttons.
**Why human:** Multi-step conditional UI requires running app navigation

---

### Gaps Summary

No gaps. All 18 truths verified. The three i18n seed data gaps from initial verification (score 16/18) are fully resolved by the V7 Flyway patch migration:

- `admin.tournaments.skillCount` — EN="Skills", DE="Faehigkeiten" (V7 lines 7-8)
- `admin.tournaments.participantCount` — EN="Participants", DE="Teilnehmer" (V7 lines 9-10)
- `admin.tournaments.createAndAssign` — EN="Create & Assign", DE="Erstellen & Zuweisen" (V7 lines 11-12)

No regressions detected. The V7 migration file is the only change from 03-03 and it does not touch any existing file.

---

_Verified: 2026-04-05T23:00:00Z_
_Verifier: Claude (gsd-verifier)_
