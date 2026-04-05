# Roadmap: SchnitzelTourney

## Overview

SchnitzelTourney goes from zero to a working tournament bracket application in five phases. First, we stand up the Docker infrastructure and database. Then we build out all supporting entities (users, skills, translations, auth scaffolding) so the data layer is complete. Next, we add tournament management and participant assignment -- the admin workflow for setting up a tournament. Phase 4 builds the core bracket engine with single elimination, seeding strategies, match progression, visual display, and tournament records. Phase 5 adds additional tournament formats (Double Elimination, Consolation Bracket, Round Robin, King of the Hill, Stepladder) via OOP Strategy Pattern.

## Phases

**Phase Numbering:**
- Integer phases (1, 2, 3): Planned milestone work
- Decimal phases (2.1, 2.2): Urgent insertions (marked with INSERTED)

Decimal phases appear between their surrounding integers in numeric order.

- [ ] **Phase 1: Foundation & Infrastructure** - Docker Compose environment with MariaDB, Spring Boot backend, Vue/Nginx frontend, and Flyway migrations
- [ ] **Phase 2: Entity Management & i18n** - User, skill, language, and translation CRUD with auth scaffolding
- [ ] **Phase 3: Tournaments & Participants** - Tournament lifecycle management and participant assignment workflow
- [ ] **Phase 4: Brackets, Seeding & Records** - Bracket generation, seeding strategies, match progression, visual display, and tournament records
- [ ] **Phase 5: Additional Tournament Formats** - Double elimination, consolation bracket, round robin, king of the hill, stepladder via OOP strategy pattern

## Phase Details

### Phase 1: Foundation & Infrastructure
**Goal**: A running multi-container environment where backend connects to MariaDB, migrations execute on startup, and the frontend is accessible from any device on the LAN
**Depends on**: Nothing (first phase)
**Requirements**: INFRA-01, INFRA-02, INFRA-03, INFRA-04, INFRA-05, INFRA-06
**Success Criteria** (what must be TRUE):
  1. Running `docker compose up` starts all three services (backend, frontend, MariaDB) and the app is reachable in a browser
  2. MariaDB data persists across container restarts (volume-backed)
  3. Backend waits for MariaDB health before starting, and Flyway migrations run automatically on first boot
  4. A user on another device on the same LAN can access the frontend by navigating to the host IP and port
**Plans**: 3 plans

Plans:
- [x] 01-01-PLAN.md -- Backend scaffold with Spring Boot, Maven, Flyway, and Docker Compose with MariaDB healthcheck
- [x] 01-02-PLAN.md -- Frontend scaffold with Vue 3, Vite, Tailwind CSS v4, Nginx config, and Dockerfile
- [x] 01-03-PLAN.md -- LAN access documentation and full Docker stack end-to-end verification

### Phase 2: Entity Management & i18n
**Goal**: Admins can manage users, skills, languages, and translations through the API and frontend, with a non-enforced auth scaffold in place
**Depends on**: Phase 1
**Requirements**: USER-01, USER-02, USER-03, USER-04, USER-05, SKILL-01, SKILL-02, SKILL-03, I18N-01, I18N-02, I18N-03, I18N-04, I18N-05, I18N-06, AUTH-01, AUTH-02, AUTH-03
**Success Criteria** (what must be TRUE):
  1. Admin can create a user with name and picture, assign nicknames and skill ratings, then see that user in a searchable list with image preview
  2. Admin can create a skill with a localized name, picture, and description, and the skill's text follows the translation key system
  3. Admin can add a new language, create text constants for it, and switch the frontend language without a page reload
  4. A login page exists and a login API endpoint responds, but accessing admin features does not require authentication
  5. All UI labels throughout the app load from the translation API (no hardcoded display strings)
**Plans**: 5 plans
**UI hint**: yes

Plans:
- [x] 02-01-PLAN.md -- Backend data layer: Maven deps, Flyway migrations, JPA entities, repositories, configs, file storage
- [x] 02-02-PLAN.md -- Frontend scaffolding: Vue Router, Pinia, vue-i18n, PrimeVue, AdminLayout, page stubs
- [x] 02-03-PLAN.md -- Backend API: DTOs, MapStruct mappers, services, REST controllers for all entities
- [x] 02-04-PLAN.md -- Frontend CRUD pages: Users, Skills, Languages, Translations, Login with PrimeVue components
- [ ] 02-05-PLAN.md -- Gap closure: seed 16 missing translation keys, dynamic language switcher

### Phase 3: Tournaments & Participants
**Goal**: Admins can create tournaments, associate skills, assign participants with a rich search UI, and manage tournament lifecycle status
**Depends on**: Phase 2
**Requirements**: TOURN-01, TOURN-02, TOURN-03, TOURN-04, TOURN-05, PART-01, PART-02, PART-03
**Success Criteria** (what must be TRUE):
  1. Admin can create a tournament with name and picture, assign relevant skills, then load or delete that tournament
  2. Admin can assign participants to a tournament using a searchable dropdown that shows user images, and can create a new user inline during assignment
  3. Admin can remove a participant from a tournament before brackets are generated
  4. Tournament moves through Draft, Active, and Complete statuses with appropriate restrictions at each stage
**Plans**: 3 plans
**UI hint**: yes

Plans:
- [x] 03-01-PLAN.md -- Backend data layer: Flyway migrations (schema + i18n keys), JPA entities, repositories, DTOs, MapStruct mappers, services, REST controllers for tournaments and participants
- [x] 03-02-PLAN.md -- Frontend tournament pages: API client, routes, sidebar nav, TournamentsPage list, TournamentFormPage with participant management (search, inline creation, duplicate handling, status controls)
- [x] 03-03-PLAN.md -- Gap closure: V7 Flyway patch for 3 missing i18n keys (skillCount, participantCount, createAndAssign)

### Phase 4: Brackets, Seeding & Records
**Goal**: Admins can generate seeded brackets, run matches to completion with visual feedback, and view historical tournament records per player
**Depends on**: Phase 3
**Requirements**: BRKT-01, BRKT-02, BRKT-03, BRKT-04, BRKT-05, BRKT-06, SEED-01, SEED-02, SEED-03, SEED-04, SEED-05, SEED-06, REC-01, REC-02, REC-03
**Success Criteria** (what must be TRUE):
  1. Admin can select a seeding strategy (random, skill-based, or streak-based) and generate a single-elimination bracket that correctly handles non-power-of-2 participant counts with BYEs
  2. Admin can click a match winner and see them automatically advance to the next round in the bracket tree
  3. The bracket displays visually as an interactive tree (SVG or canvas) that is readable on both desktop and mobile
  4. After a tournament completes, the system records each participant's placement, and a records view shows any user's tournament history and placements
  5. Streak-based seeding uses win/loss history from previous tournaments, with a sensible fallback when a player has no history
**Plans**: 4 plans
**UI hint**: yes

Plans:
- [x] 04-01-PLAN.md -- Backend data layer: Flyway migrations (V8-V11), JPA entities (BracketMatch, TournamentRecord), enums, repositories, DTOs, MapStruct mappers
- [x] 04-02-PLAN.md -- Backend business logic: seeding strategies (Strategy Pattern), bracket generation algorithm, match progression, record generation, REST controllers
- [x] 04-03-PLAN.md -- Frontend bracket UI: API client extensions, tournament form seeding/completion controls, BracketViewPage with custom SVG bracket tree, match detail panel
- [x] 04-04-PLAN.md -- Frontend records: RecordsPage with leaderboard, user records tab, PlacementBadge, sidebar navigation

### Phase 5: Additional Tournament Formats
**Goal**: Admins can select from multiple tournament formats (Double Elimination, Consolation Bracket, Round Robin, King of the Hill, Stepladder) in addition to Single Elimination, each with appropriate visual display
**Depends on**: Phase 4
**Requirements**: FMT-01, FMT-02, FMT-03, FMT-04, FMT-05, FMT-06, FMT-07, FMT-08
**Success Criteria** (what must be TRUE):
  1. Admin can select any of the 6 tournament formats when creating a bracket
  2. Double elimination correctly manages Winners and Losers brackets with Grand Final
  3. Round robin generates a complete schedule and ranks by points
  4. King of the Hill and Stepladder formats produce correct match sequences
  5. Visual display adapts appropriately for each format type (tree, standings table, linear progression)
**Plans**: 4 plans
**UI hint**: yes

Plans:
- [ ] 05-01-PLAN.md -- Backend data layer: Flyway migrations (V12-V13), enums (TournamentFormat, BracketSide), entity modifications, DTO/mapper extensions, FormatStrategy interface + factory, SingleEliminationFormat extraction, service refactoring
- [ ] 05-02-PLAN.md -- Backend format strategies: Consolation, KotH, Stepladder (simple) + Double Elimination, Round Robin (complex) with BracketService standings
- [ ] 05-03-PLAN.md -- Frontend API types, format selector on TournamentFormPage, MatchDetailPanel draw support
- [ ] 05-04-PLAN.md -- Frontend visualization components: DoubleElimBracket, ConsolationBracket, RoundRobinDisplay, LinearBracket + BracketViewPage format routing

## Progress

**Execution Order:**
Phases execute in numeric order: 1 -> 2 -> 3 -> 4 -> 5

| Phase | Plans Complete | Status | Completed |
|-------|----------------|--------|-----------|
| 1. Foundation & Infrastructure | 0/3 | Planning complete | - |
| 2. Entity Management & i18n | 0/5 | Gap closure planned | - |
| 3. Tournaments & Participants | 0/3 | Gap closure planned | - |
| 4. Brackets, Seeding & Records | 1/4 | In Progress|  |
| 5. Additional Tournament Formats | 0/4 | Planning complete | - |
