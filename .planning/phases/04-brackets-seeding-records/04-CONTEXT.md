# Phase 4: Brackets, Seeding & Records - Context

**Gathered:** 2026-04-05
**Status:** Ready for planning

<domain>
## Phase Boundary

Admins can generate seeded single-elimination brackets from assigned participants, run matches to completion with animated visual feedback via an interactive SVG bracket tree, and view historical tournament records per player. Includes three seeding strategies (random, skill-based, streak-based) as OOP Strategy Pattern, BYE handling for non-power-of-2 counts, match winner selection with optional score recording, configurable tournament completion mode, and a records/leaderboard system.

</domain>

<decisions>
## Implementation Decisions

### Bracket Visualization
- **D-01:** Custom SVG component built from scratch (no external bracket library). Full control over styling, click behavior, and Tailwind integration. Extensible for Phase 5's additional formats.
- **D-02:** SVG renders match nodes as `<rect>` + `<text>` groups with connector `<line>` elements. Each match is a clickable SVG `<g>` group.
- **D-03:** Match cards display participant name + small circular avatar alongside each name.
- **D-04:** Mobile handling via horizontal scroll + pinch zoom. Bracket renders at full size in a scrollable/zoomable viewport container.

### BYE Distribution & Seeding
- **D-05:** BYEs distributed evenly across the bracket for non-power-of-2 participant counts. Structural placement (spread across bracket positions) rather than seed-based allocation.
- **D-06:** Seeding strategy is a field on the tournament form (tournament metadata), set during creation/editing in Draft status. Options: Random, Skill-based, Streak-based.
- **D-07:** Skill-based seeding option is disabled (grayed out) with tooltip when tournament has no associated skills. Streak-based always available.
- **D-08:** Streak-based seeding cold start: fall back to skill-based seeding for players without tournament history. Uses their UserSkillProficiency rating as fallback data.

### Match Progression
- **D-09:** Winner selection via match detail panel. Click a match node in the SVG to open a side panel/dialog showing both participants with "Select Winner" buttons.
- **D-10:** Match detail panel includes optional score input fields (e.g., 3-1) alongside winner selection. Score is optional — admin can skip.
- **D-11:** Animated advancement feedback. Brief animation showing winner "moving" to the next round, connector line lights up. Completed match gets visual indicator (green border/checkmark), loser is dimmed.
- **D-12:** Tournament completion mode is a tournament setting (configurable in tournament form):
  - "Auto-complete": Tournament automatically moves to COMPLETE status when final match winner is set. Shows celebration overlay with winner name + placement summary. Records generated automatically.
  - "Manual complete": After final match, admin clicks "Complete Tournament" button to finalize. Allows reviewing results before locking. Records generated on completion.

### Records
- **D-13:** Records accessible from two locations: dedicated top-level Records page in sidebar navigation + a records tab on each user profile in the admin area.
- **D-14:** Each record entry shows: tournament name + date, final placement (1st, 2nd, etc.), win/loss count for that tournament, and expandable score details per match (if scores were recorded).
- **D-15:** Global Records page includes a leaderboard with stats — users ranked by total wins, tournaments played, or win rate. Aggregation logic on the backend.

### Claude's Discretion
- SVG layout algorithm details (node spacing, connector line paths, viewBox calculations)
- Match detail panel implementation (PrimeVue Dialog vs custom side panel)
- Leaderboard sorting options and default sort order
- Score input field design (two number inputs, or a single formatted input)
- Animation library choice (CSS transitions, GSAP, or native SVG animations)
- Flyway migration numbering (continues from V7)
- API endpoint naming and DTO structure for brackets, matches, and records
- Placement calculation algorithm (how to derive 1st, 2nd, 3rd, etc. from bracket results)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — BRKT-01..06, SEED-01..06, REC-01..03 requirement definitions

### Prior Phase Context
- `.planning/phases/03-tournaments-participants/03-CONTEXT.md` — Tournament entity design, participant assignment, status lifecycle (D-09..D-11), duplicate participants (D-02)
- `.planning/phases/02-entity-management-i18n/02-CONTEXT.md` — Entity patterns (User, Skill, UserSkillProficiency), image storage, PrimeVue setup, API client patterns

### Stack & Architecture
- `.planning/research/STACK.md` — Technology versions, library choices
- `.planning/research/ARCHITECTURE.md` — Component boundaries, data flow

### Existing Entities (source of truth)
- `backend/src/main/java/com/schnitzeltourney/entity/Tournament.java` — Tournament entity with status, skills, participants
- `backend/src/main/java/com/schnitzeltourney/entity/TournamentParticipant.java` — Participant with seedPosition field
- `backend/src/main/java/com/schnitzeltourney/entity/TournamentStatus.java` — DRAFT, ACTIVE, COMPLETE enum
- `backend/src/main/java/com/schnitzeltourney/entity/UserSkillProficiency.java` — Skill ratings for skill-based seeding

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `Tournament.java` entity — status enum, skills ManyToMany, participants OneToMany already in place
- `TournamentParticipant.java` — has `seedPosition` field ready for seeding assignment
- `TournamentStatus.java` — DRAFT/ACTIVE/COMPLETE enum, Phase 3 status transition logic in service layer
- `UserSkillProficiency.java` — join entity with user_id, skill_id, rating (needed for skill-based and streak-fallback seeding)
- `TournamentController.java` / `TournamentParticipantController.java` — existing REST patterns to follow
- `tournaments.ts` API client — existing fetch-based client to extend for bracket/match/record endpoints
- PrimeVue Dialog, DataTable components available (unstyled mode + Tailwind)
- `FileController.java` + `/api/files/{id}` — image serving for avatars in bracket display
- `AdminLayout.vue` — existing layout for mounting new pages

### Established Patterns
- Lombok + JPA entities with @PrePersist/@PreUpdate timestamps
- MapStruct for DTO-entity mapping
- PrimeVue unstyled mode + Tailwind CSS
- Native fetch API clients with typed TypeScript interfaces
- Flyway SQL migrations (currently at V7), `ddl-auto: validate`
- Phase 3: status transition validation in service layer

### Integration Points
- New `BracketMatch` (or similar) entity with `next_match_id` self-referencing FK per BRKT-03
- New `TournamentRecord` entity for placement tracking per REC-01/02
- Tournament entity needs new fields: `seeding_strategy` (enum), `completion_mode` (enum)
- Frontend router needs bracket view route (likely under tournament detail) and Records top-level route
- Sidebar navigation needs Records entry
- User profile page needs Records tab

</code_context>

<specifics>
## Specific Ideas

- BYE handling uses even distribution (not top-seed favoring) — fits the casual tournament nature of the app
- Streak-based seeding cascades to skill-based for cold-start players — uses existing UserSkillProficiency data rather than inventing a separate fallback
- Match detail panel over direct-click winner selection — more deliberate, supports optional score recording, prevents misclicks on mobile
- Animated advancement (connector line lights up, winner moves to next round) — adds polish to the core interaction
- Tournament completion as a configurable setting (auto vs manual) — admin chooses per tournament
- Celebration overlay on auto-complete shows winner name + placement summary
- Records leaderboard with ranking aggregation — gives competitive flavor to the casual tournament app
- Score details are expandable per match within a tournament record entry — progressive disclosure

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope

</deferred>

---

*Phase: 04-brackets-seeding-records*
*Context gathered: 2026-04-05*
