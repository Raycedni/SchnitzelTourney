---
phase: quick
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/src/main/java/com/schnitzeltourney/controller/UserSkillProficiencyController.java
  - backend/src/main/java/com/schnitzeltourney/service/UserSkillProficiencyService.java
  - backend/src/main/java/com/schnitzeltourney/entity/TournamentSkillWeight.java
  - backend/src/main/java/com/schnitzeltourney/repository/TournamentSkillWeightRepository.java
  - backend/src/main/java/com/schnitzeltourney/dto/TournamentSkillWeightRequest.java
  - backend/src/main/java/com/schnitzeltourney/dto/TournamentSkillWeightResponse.java
  - backend/src/main/java/com/schnitzeltourney/dto/TournamentCreateRequest.java
  - backend/src/main/java/com/schnitzeltourney/dto/TournamentUpdateRequest.java
  - backend/src/main/java/com/schnitzeltourney/dto/TournamentResponse.java
  - backend/src/main/java/com/schnitzeltourney/service/TournamentService.java
  - backend/src/main/java/com/schnitzeltourney/controller/TournamentController.java
  - backend/src/main/java/com/schnitzeltourney/seeding/SkillBasedSeedingStrategy.java
  - backend/src/main/resources/db/migration/V10__create_tournament_skill_weight.sql
  - frontend/src/api/users.ts
  - frontend/src/api/skills.ts
  - frontend/src/api/tournaments.ts
  - frontend/src/pages/admin/UserFormPage.vue
  - frontend/src/pages/admin/SkillFormPage.vue
  - frontend/src/pages/admin/TournamentFormPage.vue
autonomous: true
requirements: []
must_haves:
  truths:
    - "Admin can assign skill ratings to a user from the user edit page"
    - "Admin can manage all users' ratings for a skill from the skill edit page"
    - "Admin can set percentage weights for skills on a tournament (must sum to 100%)"
    - "Skill-based seeding uses configured weights instead of simple average"
  artifacts:
    - path: "backend/src/main/resources/db/migration/V10__create_tournament_skill_weight.sql"
      provides: "Tournament skill weight table"
      contains: "tournament_skill_weight"
    - path: "frontend/src/pages/admin/UserFormPage.vue"
      provides: "Skill proficiency management on user page"
    - path: "frontend/src/pages/admin/SkillFormPage.vue"
      provides: "User proficiency management on skill page"
    - path: "frontend/src/pages/admin/TournamentFormPage.vue"
      provides: "Skill weight percentage configuration"
  key_links:
    - from: "frontend/src/pages/admin/UserFormPage.vue"
      to: "/api/users/{userId}/skills"
      via: "fetch calls for CRUD proficiency"
    - from: "frontend/src/pages/admin/SkillFormPage.vue"
      to: "/api/skills/{skillId}/proficiencies"
      via: "new endpoint for by-skill proficiency management"
    - from: "frontend/src/pages/admin/TournamentFormPage.vue"
      to: "tournament skill weights API"
      via: "skillWeights field in create/update requests"
    - from: "SkillBasedSeedingStrategy"
      to: "TournamentSkillWeight"
      via: "weighted average calculation"
---

<objective>
Add comprehensive skill assignment management and tournament skill weighting.

Purpose: Users currently have no UI to assign skill proficiency ratings. This adds skill management panels on both the user edit page (manage that user's skills) and the skill edit page (manage all users for that skill), plus percentage-based skill weighting in tournament settings for skill-based seeding.

Output: Three enhanced admin pages with full skill proficiency CRUD, a new tournament_skill_weight table, and weighted seeding calculation.
</objective>

<execution_context>
@.planning/STATE.md
</execution_context>

<context>
@CLAUDE.md

Existing backend APIs:
- `GET/POST/DELETE /api/users/{userId}/skills` — UserSkillProficiencyController (exists, handles assign/remove per user)
- `UserSkillProficiencyResponse` has: id, userId, skillId, skillNameKey, rating
- `UserSkillProficiencyRequest` has: skillId, rating (0-100)
- `UserSkillProficiencyRepository` has: findByUserId, findBySkillId, findByUserIdAndSkillId
- `SkillBasedSeedingStrategy` currently calculates simple average across tournament skills

Existing frontend APIs:
- `frontend/src/api/users.ts` — UserResponse, getUsers, getUser, createUser, updateUser, deleteUser
- `frontend/src/api/skills.ts` — SkillResponse (id, pictureUrl, nameKey, descriptionKey), getSkills, getSkill
- No frontend API client for user skill proficiency endpoints yet

Key patterns:
- i18n: DB-backed translation keys via TextConstant table; skill names use keys like "skill.{id}.name"
- PrimeVue components: Slider, InputNumber, DataTable used elsewhere
- API clients: native fetch with typed interfaces (zero-dependency)
- Tournament skills: ManyToMany via tournament_skill join table; tournament_skill currently has no weight column

<interfaces>
From backend UserSkillProficiencyController:
```java
GET  /api/users/{userId}/skills → List<UserSkillProficiencyResponse>
POST /api/users/{userId}/skills → UserSkillProficiencyResponse (body: {skillId, rating})
DELETE /api/users/{userId}/skills/{skillId} → 204
```

From backend UserSkillProficiencyRepository:
```java
List<UserSkillProficiency> findBySkillId(Long skillId); // Already exists, unused
```

From TournamentCreateRequest / TournamentUpdateRequest:
```java
private String name;
private String seedingStrategy;
private String completionMode;
private String format;
private Boolean bracketResetEnabled;
private Set<Long> skillIds;
```
</interfaces>
</context>

<tasks>

<task type="auto">
  <name>Task 1: Backend — Add by-skill proficiency endpoint and tournament skill weights</name>
  <files>
    backend/src/main/java/com/schnitzeltourney/controller/UserSkillProficiencyController.java,
    backend/src/main/java/com/schnitzeltourney/service/UserSkillProficiencyService.java,
    backend/src/main/java/com/schnitzeltourney/entity/TournamentSkillWeight.java,
    backend/src/main/java/com/schnitzeltourney/repository/TournamentSkillWeightRepository.java,
    backend/src/main/java/com/schnitzeltourney/dto/TournamentSkillWeightRequest.java,
    backend/src/main/java/com/schnitzeltourney/dto/TournamentSkillWeightResponse.java,
    backend/src/main/java/com/schnitzeltourney/dto/TournamentCreateRequest.java,
    backend/src/main/java/com/schnitzeltourney/dto/TournamentUpdateRequest.java,
    backend/src/main/java/com/schnitzeltourney/dto/TournamentResponse.java,
    backend/src/main/java/com/schnitzeltourney/service/TournamentService.java,
    backend/src/main/java/com/schnitzeltourney/seeding/SkillBasedSeedingStrategy.java,
    backend/src/main/resources/db/migration/V10__create_tournament_skill_weight.sql
  </files>
  <action>
    **1. Add by-skill proficiency endpoint (for skill form page):**

    Add a new REST controller or add to existing `UserSkillProficiencyController`. Create a new endpoint group at `/api/skills/{skillId}/proficiencies`:
    - `GET /api/skills/{skillId}/proficiencies` — returns all UserSkillProficiencyResponse for that skill (use existing `findBySkillId` in repo). Each response should also include `userName` and `userPictureUrl` so the frontend can display who has what rating.
    - `POST /api/skills/{skillId}/proficiencies` — accepts `{userId, rating}` to assign/update a user's rating for this skill. Reuse the existing assign logic (upsert pattern from UserSkillProficiencyService).
    - `DELETE /api/skills/{skillId}/proficiencies/{userId}` — remove a user's proficiency for this skill.

    Update `UserSkillProficiencyResponse` to add optional `userName` (String) and `userPictureUrl` (String) fields. Populate them in the service layer when returning by-skill results. For the existing by-user endpoints, these can be null (the user context already knows who the user is).

    **2. Create tournament_skill_weight table and entity:**

    Create Flyway migration `V10__create_tournament_skill_weight.sql`:
    ```sql
    CREATE TABLE tournament_skill_weight (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        tournament_id BIGINT NOT NULL,
        skill_id BIGINT NOT NULL,
        weight INT NOT NULL DEFAULT 100,
        CONSTRAINT fk_tsw_tournament FOREIGN KEY (tournament_id) REFERENCES tournament(id) ON DELETE CASCADE,
        CONSTRAINT fk_tsw_skill FOREIGN KEY (skill_id) REFERENCES skill(id) ON DELETE CASCADE,
        UNIQUE KEY uk_tsw_tournament_skill (tournament_id, skill_id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    ```

    Create `TournamentSkillWeight` entity with fields: id, tournament (ManyToOne), skill (ManyToOne), weight (Integer). Create `TournamentSkillWeightRepository` extending JpaRepository with `findByTournamentId(Long)` and `deleteByTournamentId(Long)`.

    **3. Update Tournament DTOs and service:**

    Add to `TournamentCreateRequest` and `TournamentUpdateRequest`:
    ```java
    private List<TournamentSkillWeightRequest> skillWeights; // [{skillId, weight}]
    ```

    Create `TournamentSkillWeightRequest` DTO: `skillId` (Long, @NotNull), `weight` (Integer, @NotNull, @Min(1), @Max(100)).

    Create `TournamentSkillWeightResponse` DTO: `skillId` (Long), `weight` (Integer).

    Add to `TournamentResponse`:
    ```java
    private List<TournamentSkillWeightResponse> skillWeights;
    ```

    In `TournamentService.create()` and `TournamentService.update()`: After saving tournament and its skills, if `skillWeights` is provided, delete existing weights for the tournament, then save new TournamentSkillWeight entries. Validate that all skillIds in skillWeights are in the tournament's skillIds set. Validate that weights sum to exactly 100 (throw 400 Bad Request if not). If `skillWeights` is null/empty but skills exist, do NOT auto-create weights (frontend handles defaults).

    In the `findById` / response mapping, populate `skillWeights` from TournamentSkillWeightRepository.

    **4. Update SkillBasedSeedingStrategy to use weights:**

    Modify `calculateAverageRatings` to accept the tournament and use weights:
    - Load `TournamentSkillWeight` entries for the tournament from the repository.
    - If weights exist, calculate weighted average: `sum(rating * weight/100)` per user across skills.
    - If no weights configured, fall back to simple average (current behavior).
    - Inject `TournamentSkillWeightRepository` into the strategy class.

    **5. Add a new controller for by-skill proficiency access:**

    Create `/api/skills/{skillId}/proficiencies` endpoints in a new section of `UserSkillProficiencyController` OR a new `SkillProficiencyController`. The cleaner approach: add methods to the existing `UserSkillProficiencyService` (`findBySkillId`, `assignBySkill`, `removeBySkill`) and create a small new `@RestController` at `/api/skills/{skillId}/proficiencies` since the base path differs from the existing controller.

    Also add `GET /api/users` endpoint to the existing users API if not already returning all users (it does via `getUsers()` — confirmed). The skill form page needs a list of all users to pick from.
  </action>
  <verify>
    Build passes: `cd backend && ./mvnw compile -q` (no errors). Flyway migration applied on next startup.
  </verify>
  <done>
    - GET /api/skills/{skillId}/proficiencies returns proficiency list with userName and userPictureUrl
    - POST/DELETE on by-skill proficiency endpoints work
    - Tournament create/update accepts skillWeights array
    - TournamentResponse includes skillWeights
    - Weights validated to sum to 100
    - SkillBasedSeedingStrategy uses weights when available
  </done>
</task>

<task type="auto">
  <name>Task 2: Frontend — Skill proficiency panels on User and Skill form pages</name>
  <files>
    frontend/src/api/users.ts,
    frontend/src/api/skills.ts,
    frontend/src/pages/admin/UserFormPage.vue,
    frontend/src/pages/admin/SkillFormPage.vue
  </files>
  <action>
    **1. Add API client functions:**

    In `frontend/src/api/users.ts`, add proficiency API functions:
    ```typescript
    export interface UserSkillProficiencyResponse {
      id: number
      userId: number
      skillId: number
      skillNameKey: string
      rating: number
      userName?: string
      userPictureUrl?: string | null
    }

    export async function getUserSkillProficiencies(userId: number): Promise<UserSkillProficiencyResponse[]> {
      const res = await fetch(`/api/users/${userId}/skills`)
      if (!res.ok) throw new Error(`Failed: ${res.status}`)
      return res.json()
    }

    export async function assignUserSkillProficiency(userId: number, skillId: number, rating: number): Promise<UserSkillProficiencyResponse> {
      const res = await fetch(`/api/users/${userId}/skills`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ skillId, rating })
      })
      if (!res.ok) throw new Error(`Failed: ${res.status}`)
      return res.json()
    }

    export async function removeUserSkillProficiency(userId: number, skillId: number): Promise<void> {
      const res = await fetch(`/api/users/${userId}/skills/${skillId}`, { method: 'DELETE' })
      if (!res.ok) throw new Error(`Failed: ${res.status}`)
    }
    ```

    In `frontend/src/api/skills.ts`, add by-skill proficiency functions:
    ```typescript
    export async function getSkillProficiencies(skillId: number): Promise<UserSkillProficiencyResponse[]> { ... }
    export async function assignSkillProficiency(skillId: number, userId: number, rating: number): Promise<UserSkillProficiencyResponse> { ... }
    export async function removeSkillProficiency(skillId: number, userId: number): Promise<void> { ... }
    ```
    Import `UserSkillProficiencyResponse` from users.ts or re-export.

    **2. UserFormPage.vue — Add "Skills" section (edit mode only, below nicknames, above records):**

    Add a bordered section with header "Skills" (i18n key: `admin.users.skills`).

    Display existing proficiencies as a list/table. Each row shows:
    - Skill picture (from SkillResponse.pictureUrl, small 24x24 rounded)
    - Skill name (translated via `$t(proficiency.skillNameKey)`)
    - Rating slider (PrimeVue `Slider` or `InputNumber`, 0-100)
    - Remove button (pi-trash icon)

    When slider/input changes, call `assignUserSkillProficiency(userId, skillId, newRating)` (debounced or on blur).
    When remove clicked, call `removeUserSkillProficiency(userId, skillId)` and remove from local list.

    Below the list, add an "Add Skill" row: a PrimeVue `Select` dropdown showing all skills NOT already assigned (filter from loaded skills list), with an "Add" button. When a skill is selected and Add clicked, call `assignUserSkillProficiency(userId, selectedSkillId, 50)` (default rating 50), add to local list.

    On mount (edit mode): load all skills via `getSkills()` and user's proficiencies via `getUserSkillProficiencies(userId)`.

    **3. SkillFormPage.vue — Add "User Ratings" section (edit mode only, below translations):**

    Add a bordered section with header (i18n key: `admin.skills.userRatings`).

    Display all users who have a proficiency for this skill. Each row shows:
    - User picture (userPictureUrl, 24x24 rounded) + user name
    - Rating slider/InputNumber (0-100)
    - Remove button

    On change, call `assignSkillProficiency(skillId, userId, newRating)`.
    On remove, call `removeSkillProficiency(skillId, userId)`.

    Below the list, add "Add User" row: PrimeVue `Select` dropdown showing all users NOT already rated (load all users via `getUsers()`), "Add" button assigns default rating 50.

    On mount (edit mode): load `getSkillProficiencies(skillId)` and `getUsers()`.

    **4. Add i18n keys** — Add translation text constants via the API or hardcode initial keys. Since i18n is DB-backed, add the keys directly in the Vue templates using `$t()` and ensure the backend has corresponding entries. For now, use these keys and add them as a Flyway seed migration or insert via API during dev:
    - `admin.users.skills` = "Skills" / "Fähigkeiten"
    - `admin.users.addSkill` = "Add Skill" / "Fähigkeit hinzufügen"
    - `admin.skills.userRatings` = "User Ratings" / "Benutzerbewertungen"
    - `admin.skills.addUser` = "Add User" / "Benutzer hinzufügen"
    - `admin.skills.rating` = "Rating" / "Bewertung"

    Create a Flyway migration `V11__seed_skill_proficiency_i18n.sql` to insert these keys into text_constant for both English and German languages.
  </action>
  <verify>
    Frontend compiles: `cd frontend && npx vue-tsc --noEmit` passes. Visual check: navigate to /admin/users/{id} in edit mode shows skills section; /admin/skills/{id} shows user ratings section.
  </verify>
  <done>
    - User edit page shows "Skills" section with list of assigned skills, rating controls, add/remove
    - Skill edit page shows "User Ratings" section with list of rated users, rating controls, add/remove
    - Changes persist immediately via API calls
    - i18n keys exist for both English and German
  </done>
</task>

<task type="auto">
  <name>Task 3: Frontend — Tournament skill weight configuration</name>
  <files>
    frontend/src/api/tournaments.ts,
    frontend/src/pages/admin/TournamentFormPage.vue
  </files>
  <action>
    **1. Update tournament API types:**

    In `frontend/src/api/tournaments.ts`, add to `TournamentResponse` interface:
    ```typescript
    skillWeights?: { skillId: number; weight: number }[]
    ```

    Update the tournament create/update data type to include:
    ```typescript
    skillWeights?: { skillId: number; weight: number }[]
    ```

    **2. TournamentFormPage.vue — Add skill weight configuration:**

    Add a new section that appears when `selectedSkillIds.length > 1` (no point in weighting a single skill) and seeding strategy is `SKILL_BASED`. Place it below the seeding strategy selector.

    Section header: "Skill Weights" (i18n key: `admin.tournaments.skillWeights`).

    For each selected skill, show a row:
    - Skill name (translated via `$t(skill.nameKey)`) + skill picture
    - Weight InputNumber (1-100, suffix "%")
    - The row's percentage of total

    Below the rows, show the total percentage. Style it green when exactly 100, red when not.

    **Weight behavior:**
    - When skills are first selected (or changed), if no weights exist yet, auto-distribute equally. E.g., 2 skills = 50/50, 3 skills = 34/33/33 (ensure they sum to 100 by giving remainder to first skill).
    - When a skill is added to the MultiSelect, add it with weight 0 and show the total is invalid (forces user to redistribute).
    - When a skill is removed from the MultiSelect, remove its weight entry. If remaining weights don't sum to 100, show the red total.
    - Save button should validate weights sum to 100 before sending (show toast error if not).

    **Reactive state:**
    ```typescript
    const skillWeights = ref<Map<number, number>>(new Map())
    ```

    Watch `selectedSkillIds` to sync the weights map (add missing entries with auto-distribution, remove deselected entries).

    On mount (edit mode): populate `skillWeights` from `tournament.skillWeights`. If no weights saved but skills exist, auto-distribute.

    On save: include `skillWeights` array in the request payload. Only send skillWeights if seeding is SKILL_BASED and multiple skills selected. Convert Map to array: `[{skillId, weight}]`.

    **3. Add i18n keys** in the same V11 migration (or a V12 if Task 2's migration already written):
    - `admin.tournaments.skillWeights` = "Skill Weights" / "Fähigkeitsgewichtung"
    - `admin.tournaments.weightTotal` = "Total" / "Gesamt"
    - `admin.tournaments.weightMustBe100` = "Weights must add up to 100%" / "Gewichtungen müssen 100% ergeben"
  </action>
  <verify>
    Frontend compiles: `cd frontend && npx vue-tsc --noEmit` passes. Navigate to tournament edit page, select 2+ skills, choose SKILL_BASED seeding — weight inputs appear with auto-distributed percentages. Changing weights updates total. Save with non-100 total shows error toast.
  </verify>
  <done>
    - Tournament form shows skill weight inputs when 2+ skills selected and SKILL_BASED seeding chosen
    - Weights auto-distribute equally when skills first selected
    - Total shown with green (100%) or red (not 100%) indicator
    - Save validates weights sum to 100% before sending
    - Weights persist in database and reload on edit
  </done>
</task>

</tasks>

<verification>
1. Backend compiles: `cd backend && ./mvnw compile -q`
2. Frontend compiles: `cd frontend && npx vue-tsc --noEmit`
3. Docker compose up, navigate to:
   - /admin/users/{id} (edit) — "Skills" section visible with add/remove/rating controls
   - /admin/skills/{id} (edit) — "User Ratings" section visible with add/remove/rating controls
   - /admin/tournaments/{id} (edit, DRAFT, SKILL_BASED, 2+ skills) — weight inputs visible, sum validation works
4. Assign skills to users from user page, verify they appear on skill page (and vice versa)
5. Set weights on tournament, generate bracket — seeding uses weighted ratings
</verification>

<success_criteria>
- Skill proficiency can be managed from both user and skill edit pages
- Tournament skill weights configurable with percentage-based UI
- Weights must sum to 100% (validated both frontend and backend)
- SkillBasedSeedingStrategy uses weights when available
- All new UI sections have German and English translations
</success_criteria>

<output>
After completion, create `.planning/quick/260406-gdr-skill-assignment-needs-work-the-user-cur/260406-gdr-SUMMARY.md`
</output>
