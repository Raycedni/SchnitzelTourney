# Project Research Summary

**Project:** SchnitzelTourney
**Domain:** Tournament bracket management (self-hosted, single-elimination)
**Researched:** 2026-04-05
**Confidence:** MEDIUM-HIGH

## Executive Summary

SchnitzelTourney is a self-hosted, Docker-deployed single-elimination tournament bracket application with a distinctive feature: OOP-based seeding strategies (random, skill-based, streak-based) that differentiate it from commodity bracket tools like Challonge or Toornament. The recommended build approach is a three-tier architecture -- Spring Boot 3.5.x REST API, Vue 3 SPA, MariaDB -- containerized via Docker Compose with an Nginx reverse proxy. This is a well-trodden stack with extensive documentation, and the research confirms no exotic technology choices are needed. The project's complexity lives in domain logic, not infrastructure.

The primary technical risks are concentrated in two areas: bracket generation correctness and the bracket data model. Bye placement for non-power-of-2 participant counts is the single most documented failure point in bracket software -- it must be implemented using the standard mirror/fold seeding algorithm and tested exhaustively with counts from 3 to 17. The data model must represent the bracket as a tree (matches linking to their next-round match via `next_match_id`) rather than flat rows, or winner advancement and result editing will become fragile. These two concerns must be addressed before any bracket UI work begins.

Secondary risks are manageable: Docker Compose MariaDB race conditions (solved with healthcheck + `service_healthy` condition), i18n key management discipline (solved with strict naming conventions from day one), and strategy pattern interface design (solved by keeping the interface minimal -- one method, same input/output contract for all strategies). The project is well-scoped for a v1: single elimination only, no real-time updates, no auth enforcement, no advanced analytics. This discipline should be maintained.

## Key Findings

### Recommended Stack

Spring Boot 3.5.x on Java 21 is the backend recommendation -- not 4.0 (too new, breaking Flyway/Jackson changes for zero benefit) and not Quarkus/Micronaut (optimized for serverless, irrelevant here). Vue 3 with TypeScript is the frontend choice over React (too much boilerplate for this scope) and Thymeleaf+HTMX (insufficient for interactive bracket visualization). MariaDB 11.4 LTS is a project constraint. See STACK.md for full rationale.

**Core technologies:**
- **Spring Boot 3.5.x / Java 21**: REST API framework -- battle-tested, massive ecosystem, excellent Docker/MariaDB/i18n support
- **Vue 3 + Vite + TypeScript**: SPA framework -- simplicity-to-power ratio ideal for admin-heavy tournament app with interactive bracket UI
- **MariaDB 11.4 LTS**: Database -- project constraint, paired with Flyway for schema migrations
- **Docker Compose + Nginx**: Infrastructure -- standard three-container pattern (frontend/backend/db) with Nginx as reverse proxy
- **MapStruct**: DTO-entity mapping -- compile-time code generation, catches mapping errors at build time
- **Testcontainers**: Integration testing -- real MariaDB in Docker, no H2 compatibility hacks

### Expected Features

**Must have (table stakes):**
- Tournament CRUD (create, load, delete)
- Participant management with pictures and nicknames
- Single-elimination bracket generation with BYE handling
- Match result reporting with automatic winner advancement
- Visual bracket display (the single hardest UI piece -- budget 30-40% of frontend effort)
- Tournament state machine (DRAFT -> ACTIVE -> COMPLETE)
- Participant seeding/ordering

**Should have (differentiators):**
- Multiple seeding strategies via OOP Strategy Pattern (random, skill-based, streak-based) -- this is the killer feature
- Skill management system with per-user ratings
- Cross-tournament player history and records
- Multi-language support (DE/EN) with admin-editable translation keys
- Inline participant creation during tournament assignment
- Docker one-command deployment

**Defer (v2+):**
- Double elimination, round-robin, Swiss formats
- Real-time WebSocket updates (polling is fine)
- Discord/Twitch/embed integrations
- Advanced analytics and statistics
- Full auth enforcement (scaffolding only in v1)
- Print-to-PDF bracket export

### Architecture Approach

Three-tier, container-isolated architecture: Vue 3 SPA served by Nginx (port 80) proxying API calls to Spring Boot (port 8080), which connects to MariaDB (port 3306). The bracket engine uses the Strategy Pattern internally -- an `AssignmentStrategy` interface with implementations for each seeding algorithm, invoked by a `BracketGenerator` context class. Translations are database-driven (not file-based) to support admin CRUD. The data model normalizes brackets into explicit `rounds` and `matches` tables with `next_match_id` foreign keys for tree traversal. See ARCHITECTURE.md for full data model and API resource structure.

**Major components:**
1. **REST API Layer** -- Controllers, DTOs, validation; organized around REST resources (Users, Skills, Tournaments, Brackets, Matches, Records, i18n)
2. **Strategy Engine** -- Internal OOP module: `AssignmentStrategy` interface + implementations (Random, Skill, Streak) + strategy registry
3. **Bracket Generator** -- Core domain logic: seeding, power-of-2 calculation, BYE placement, round/match generation, result advancement
4. **i18n Module** -- Database-driven translation keys served via API, consumed by vue-i18n on frontend
5. **Frontend SPA** -- Vue 3 app with bracket visualization, admin CRUD forms, searchable dropdowns, language switching

### Critical Pitfalls

1. **BYE placement for non-power-of-2 counts** -- Use mirror/fold seeding algorithm, distribute BYEs to top seeds evenly across bracket halves, test with every count from 3 to 17
2. **Bracket data model without tree structure** -- Store `next_match_id` and `bracket_position` on each match row at generation time; without this, advancement and result editing break
3. **Docker Compose MariaDB race condition** -- Use `healthcheck.sh --connect --innodb_initialized` with `start_period: 30s` and `depends_on: condition: service_healthy`
4. **Result cascade when editing completed matches** -- Changing a winner must invalidate all downstream matches; require admin confirmation before cascading
5. **Strategy pattern interface bloat** -- Keep the interface to one method (`assign(participants, context) -> seededList`); let strategies fetch their own additional data internally

## Implications for Roadmap

Based on research, suggested phase structure:

### Phase 1: Foundation and Infrastructure
**Rationale:** Everything else depends on working Docker Compose, database connectivity, and schema migrations. Pitfalls P3 (race condition) and P4 (volume loss) must be eliminated here.
**Delivers:** Working Docker Compose with all three services running, Flyway migrations executing on startup, backend skeleton with health endpoint, frontend dev server proxied through Nginx.
**Addresses:** Docker deployment (differentiator), migration safety (table stake)
**Avoids:** P3 (MariaDB race condition), P4 (volume misconfiguration), P11 (no migrations from day one)

### Phase 2: Core Data Entities
**Rationale:** Tournaments need users and skills to exist. The data model for records must be designed now even if the UI comes later (per FEATURES.md complexity hot spots). The i18n schema should be established early to avoid hardcoded strings.
**Delivers:** Full CRUD for Users (with picture URLs), Skills (with translations), Languages, and Text Constants. API endpoints tested with Testcontainers.
**Addresses:** User/participant management, skill management, i18n system foundation
**Avoids:** P5 (i18n key chaos -- establish naming convention here), P9 (auth scaffolding -- add middleware pass-through here)

### Phase 3: Tournament Management
**Rationale:** Depends on users and skills existing. Participant assignment with searchable dropdown and inline creation is a key UX feature.
**Delivers:** Tournament CRUD, participant assignment (with search/inline-create), tournament state machine (DRAFT/ACTIVE/COMPLETE).
**Addresses:** Tournament CRUD, participant assignment, tournament status tracking
**Avoids:** P10 (dropdown performance -- use URL refs for images, server-side search with debounce)

### Phase 4: Bracket Engine and Visualization
**Rationale:** This is the core domain logic and the hardest phase. Depends on all prior data entities. The bracket data model, seeding algorithm, and visual rendering are the three highest-complexity items in the project. Random and Skill-based strategies ship here; Streak deferred to Phase 5.
**Delivers:** Bracket generation with Random and Skill-based seeding, correct BYE handling, match result reporting with auto-advancement, visual bracket display (SVG/canvas).
**Addresses:** Bracket generation, BYE handling, match reporting, visual display, seeding strategies (2 of 3)
**Avoids:** P1 (BYE placement -- mirror/fold algorithm, exhaustive testing), P2 (flat match model -- use `next_match_id` tree), P6 (strategy bloat -- minimal interface), P8 (result cascade -- tree walk invalidation)

### Phase 5: Records, History, and Streak Strategy
**Rationale:** Streak-based seeding requires historical tournament data. Records tracking must be in place before the strategy can function. This phase also adds player history views.
**Delivers:** Automatic record creation on tournament completion, player history view, streak-based seeding strategy with cold-start fallback.
**Addresses:** Cross-tournament records, streak-based seeding, player history
**Avoids:** P7 (streak cold start -- fallback to random when player has < N results)

### Phase 6: Frontend Polish and i18n Completion
**Rationale:** With all backend functionality complete, this phase integrates the full i18n system into the frontend, adds language switching, and polishes the admin UI. Auth scaffolding UI (login page, not enforced) goes here.
**Delivers:** Full DE/EN language support with dynamic switching, translation key admin CRUD, auth login UI (non-enforced), responsive design pass.
**Addresses:** Multi-language support, translation CRUD, auth scaffolding UI
**Avoids:** P5 (i18n gaps -- validation check for missing translations per language)

### Phase Ordering Rationale

- **Phases 1-3 follow strict data dependencies:** Docker -> Entities -> Tournaments. No shortcuts possible.
- **Phase 4 is the biggest and riskiest phase.** It contains all three complexity hot spots (bracket rendering, BYE algorithm, strategy extensibility). It must not be split across phases because the bracket generator, seeding strategies, and match reporting are tightly coupled.
- **Phase 5 is separated from Phase 4** because streak-based seeding has a hard dependency on the records system, and records are only written when tournaments complete. Building this after Phase 4 means there is actual test data available.
- **Phase 6 is last** because i18n is a parallel concern (per the dependency graph in FEATURES.md). The backend i18n schema is set up in Phase 2, but full frontend integration and polish is deferred to avoid slowing down core feature development.

### Research Flags

Phases likely needing deeper research during planning:
- **Phase 4 (Bracket Engine):** The BYE placement algorithm and bracket visualization are the two highest-complexity items. Phase research should cover specific SVG/canvas bracket rendering libraries for Vue 3, and the exact mirror/fold seeding algorithm implementation.
- **Phase 2 (Core Data):** The i18n API contract (how frontend fetches and caches translations) needs design -- the exact endpoint shape is not fully specified.

Phases with standard patterns (skip research-phase):
- **Phase 1 (Foundation):** Docker Compose + Spring Boot + Flyway is extremely well-documented. The healthcheck pattern is spelled out in PITFALLS.md.
- **Phase 3 (Tournament Management):** Standard CRUD with searchable dropdown. No exotic patterns.
- **Phase 5 (Records):** Standard data aggregation. The streak strategy is the only non-trivial piece, and its requirements are clear.
- **Phase 6 (Polish):** vue-i18n integration is well-documented. Auth scaffolding patterns are standard.

## Confidence Assessment

| Area | Confidence | Notes |
|------|------------|-------|
| Stack | HIGH | All recommendations verified against official docs and release notes. Spring Boot 3.5.x + Java 21 is the safest choice. |
| Features | MEDIUM-HIGH | Feature landscape well-mapped from competitive analysis. MVP/differentiator split is clear. Bracket visualization complexity estimate (30-40% of frontend effort) is an informed guess. |
| Architecture | HIGH | Three-tier Docker pattern is standard. Data model follows established tournament schema patterns from multiple sources. Strategy Pattern is textbook OOP. |
| Pitfalls | HIGH | Top pitfalls (BYE placement, data model, Docker race condition) confirmed across multiple independent sources. These are real and documented. |

**Overall confidence:** MEDIUM-HIGH

### Gaps to Address

- **Bracket visualization library choice:** No specific Vue 3 bracket rendering library was evaluated. Options include building custom SVG, using D3.js, or adapting an existing bracket component. This needs research in Phase 4 planning.
- **Image upload/storage strategy:** PROJECT.md mentions user and skill pictures. Research assumes URL references (external hosting), but if self-hosted image upload is needed, a storage strategy (local volume vs. MinIO/S3) must be decided.
- **i18n API contract details:** The exact shape of the translation endpoint (flat key-value map vs. nested structure, caching headers, delta updates) is not specified. Design during Phase 2.
- **Auth scaffolding depth:** How deep the auth middleware goes in v1 (session-based vs. JWT, user table schema, password hashing) needs a decision. The recommendation is real infrastructure with pass-through enforcement.
- **Bracket reset/regeneration:** Can an admin delete a bracket and regenerate with different seeding? The architecture supports it (DELETE + POST on bracket endpoint) but the UX implications of wiping in-progress results need consideration.

## Sources

### Primary (HIGH confidence)
- [Spring Boot 3.5.x release notes](https://spring.io/blog/category/releases/) -- version selection, bundled dependencies
- [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide) -- why not 4.0
- [MariaDB Docker healthcheck docs](https://mariadb.com/docs/server/server-management/automated-mariadb-deployment-and-administration/docker-and-mariadb/using-healthcheck-sh/) -- race condition prevention
- [MariaDB Docker Official Image FAQ](https://mariadb.com/docs/server/server-management/automated-mariadb-deployment-and-administration/docker-and-mariadb/docker-official-image-frequently-asked-questions) -- volume and startup patterns
- [Datensen: Sports Tournament Data Model](https://www.datensen.com/blog/data-model/designing-a-sports-tournament-data-model/) -- schema design
- [Toornament Developer API](https://developer.toornament.com/v2/doc/structure_overview) -- professional tournament API structure

### Secondary (MEDIUM confidence)
- [BracketsNinja: Science Behind Bracket Seeding](https://www.bracketsninja.com/blog/the-science-behind-effective-bracket-seeding) -- BYE placement algorithm
- [clux.dev: Tournament Seeding Placement](https://clux.dev/post/2011-03-20-tournament-seeding-placement/) -- mirror/fold algorithm
- [Shopify Engineering: i18n best practices](https://shopify.engineering/internationalization-i18n-best-practices-front-end-developers) -- translation key management
- [Phrase: 10 common localization pitfalls](https://phrase.com/blog/posts/10-common-mistakes-in-software-localization/) -- i18n mistakes
- [MapStruct vs ModelMapper comparison](https://blog.stackademic.com/stop-using-modelmapper-heres-why-mapstruct-might-be-the-better-choice-in-2025-4d3002a1fa4e) -- DTO mapping choice

### Tertiary (LOW confidence)
- [Gitnux: Top 10 Tournament Manager Software 2026](https://gitnux.org/best/tournament-manager-software/) -- feature landscape (aggregator, not primary)
- [Laracasts: Database Design for Tournament](https://laracasts.com/discuss/channels/tips/database-design-for-tournament) -- community discussion, useful but informal

---
*Research completed: 2026-04-05*
*Ready for roadmap: yes*
