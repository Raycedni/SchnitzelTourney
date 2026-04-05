# Architecture Patterns

**Domain:** Tournament bracket management web application
**Researched:** 2026-04-05

## Recommended Architecture

Three-tier, container-isolated architecture with clear API boundaries.

```
+--------------------------------------------------+
|                   Docker Compose                  |
|                                                   |
|  +-------------+    +-----------+    +----------+ |
|  |  Frontend   |--->| Backend   |--->| MariaDB  | |
|  |  (SPA)      |    | (REST API)|    |          | |
|  |  Port 3000  |    | Port 8080 |    | Port 3306| |
|  +-------------+    +-----------+    +----------+ |
|                           |               |       |
|                           v               v       |
|                      [app volume]   [db volume]   |
+--------------------------------------------------+
```

**Why this shape:** The project explicitly requires Docker Compose, MariaDB as its own service with a dedicated volume, and a RESTful API. A three-tier split is the natural fit -- it keeps the frontend deployable independently, the API testable in isolation, and the database portable via volume mounts.

---

## Component Boundaries

| Component | Responsibility | Communicates With | Technology |
|-----------|---------------|-------------------|------------|
| **Frontend SPA** | UI rendering, bracket visualization, form handling, language switching | Backend API (HTTP/JSON) | To be decided in STACK.md |
| **REST API** | Business logic, bracket generation, seeding strategies, auth scaffolding, i18n serving | MariaDB (SQL), Frontend (JSON responses) | To be decided in STACK.md |
| **MariaDB** | Persistent storage, referential integrity, transactional writes | Backend only (never exposed to frontend) | MariaDB 11.x |
| **Strategy Engine** | Seeding/assignment algorithms (Random, Skill-based, Streak-based) | Internal to Backend -- called by bracket generation service | OOP Strategy Pattern |
| **i18n Module** | Translation key resolution, language CRUD | MariaDB for storage, API for serving | Database-driven key-value |

### Component Boundary Rules

1. **Frontend never talks to MariaDB.** All data flows through the REST API.
2. **Strategy Engine is internal to the backend.** It is not a separate service -- it is a set of classes behind an interface, invoked by the bracket controller.
3. **i18n is database-driven, not file-driven.** The project requires admin CRUD for text constants, which means translations live in MariaDB and are served via API endpoints, not baked into frontend bundles at build time.

---

## Data Model

### Entity Relationship Overview

```
User (participant)
 |--- has many ---> SkillAssignment ---> Skill
 |--- has many ---> TournamentParticipant ---> Tournament
 |                                               |
 |                                               |--- has many ---> Round
 |                                               |                    |
 |                                               |                    +--- has many ---> Match
 |                                               |                                        |
 |                                               |                                        +--- winner_id -> User
 |                                               |                                        +--- participant_1_id -> User
 |                                               |                                        +--- participant_2_id -> User
 |                                               |
 |                                               +--- has one ---> Skill (tournament skill)
 |
 +--- has many ---> Record (historical placements)

Language
 +--- has many ---> TextConstant (key + translated value per language)
```

### Core Tables

| Table | Key Columns | Purpose |
|-------|-------------|---------|
| `users` | id, name, picture_url, nickname | Participants in tournaments |
| `skills` | id, picture_url | Things people compete in (e.g., "Darts", "Beer Pong") |
| `skill_translations` | skill_id, language_id, name, description | Localized skill metadata |
| `tournaments` | id, name, picture_url, skill_id, status | A specific tournament event |
| `tournament_participants` | id, tournament_id, user_id, seed_position | Many-to-many with seeding info |
| `rounds` | id, tournament_id, round_number | Round within a bracket (Round of 16, Quarterfinal, etc.) |
| `matches` | id, round_id, match_position, participant_1_id, participant_2_id, winner_id, is_bye | Individual matchup |
| `records` | id, user_id, tournament_id, placement, participated_at | Historical results |
| `languages` | id, code, name | Supported languages (de, en, ...) |
| `text_constants` | id, key, language_id, value | All UI strings, admin-editable |

### Design Decisions

**Matches reference Users directly, not TournamentParticipants.** Simpler queries when selecting winners and losers. The seed position lives on `tournament_participants` where it belongs (it is per-tournament, not per-match).

**Rounds are explicit rows, not computed.** Storing rounds as rows (not deriving them from match positions) makes queries straightforward and the bracket structure inspectable in the database. For a 16-person bracket: 4 rounds, each with its matches.

**BYEs are matches with `is_bye = true`.** When participant count is not a power of two, first-round matches can be byes. The participant assigned a bye has `participant_2_id = NULL` and `is_bye = true`. The bracket generation logic auto-advances them.

**Skill translations are separate from the skill row.** This follows the "translation table" pattern for i18n: one row per language per skill, rather than JSON columns. This keeps the schema normalized and queryable.

**Text constants use a flat key-value approach.** Example: key `"tournament.create.title"`, language `"de"`, value `"Turnier erstellen"`. This is the simplest pattern that supports admin CRUD and dynamic language addition without code changes.

---

## Data Flow

### 1. Creating a Tournament

```
Frontend                    API                         Database
   |                         |                              |
   |-- POST /tournaments --> |                              |
   |   {name, skill_id,     |-- INSERT tournaments ------> |
   |    picture}             |                              |
   |                         |<-- tournament row -----------|
   |<-- 201 {tournament} ---|                              |
```

### 2. Assigning Participants and Generating Bracket

```
Frontend                    API                              Database
   |                         |                                   |
   |-- POST /tournaments/    |                                   |
   |   {id}/participants --> |-- INSERT tournament_participants->|
   |   [{user_id}, ...]     |                                   |
   |                         |                                   |
   |-- POST /tournaments/    |                                   |
   |   {id}/bracket          |                                   |
   |   {strategy: "skill"}  |                                   |
   |                         |-- SELECT participants + skills -->|
   |                         |<-- participant data --------------|
   |                         |                                   |
   |                         |-- StrategyEngine.assign(          |
   |                         |     participants, strategy)       |
   |                         |   (internal OOP dispatch)         |
   |                         |                                   |
   |                         |-- INSERT rounds + matches ------->|
   |                         |<-- bracket structure -------------|
   |<-- 201 {rounds,        |                                   |
   |     matches} ----------|                                   |
```

### 3. Recording a Match Winner

```
Frontend                    API                              Database
   |                         |                                   |
   |-- PATCH /matches/{id}  |                                   |
   |   {winner_id: 42}      |-- UPDATE match SET winner_id ---->|
   |                         |                                   |
   |                         |-- Check: is round complete? ----->|
   |                         |   (all matches in round have      |
   |                         |    winners)                       |
   |                         |                                   |
   |                         |-- If yes: propagate winners to -->|
   |                         |   next round matches              |
   |                         |                                   |
   |                         |-- If final: update tournament --->|
   |                         |   status + create records         |
   |                         |                                   |
   |<-- 200 {match,         |                                   |
   |     bracket_update} ---|                                   |
```

### 4. Language / i18n Flow

```
Frontend                    API                         Database
   |                         |                              |
   |-- GET /i18n?lang=de -> |-- SELECT * FROM               |
   |                         |   text_constants              |
   |                         |   WHERE language_id = ? ----->|
   |                         |<-- all key-value pairs -------|
   |<-- 200 {key: value    |                              |
   |     map} --------------|                              |
   |                         |                              |
   | (Frontend caches this  |                              |
   |  in memory, uses keys  |                              |
   |  for rendering)        |                              |
```

The frontend loads all translations for the active language on startup (or language switch) and resolves keys locally. The API does not inline-translate responses -- it returns data keys, and the frontend maps them.

---

## Strategy Engine (Internal Architecture)

The project specifies OOP-based assignment strategies. Use the **Strategy Pattern**:

```
                     +------------------------+
                     |  AssignmentStrategy     |  <<interface>>
                     |------------------------|
                     | + assign(participants,  |
                     |   tournamentContext)    |
                     |   -> SeededParticipant[]|
                     +------------------------+
                            ^         ^         ^
                            |         |         |
              +-------------+   +-----+-----+  +---------------+
              | RandomStrategy| | SkillStrategy| | StreakStrategy |
              +---------------+ +-------------+ +---------------+
              | Shuffles       | Sorts by      | Queries recent  |
              | participants   | skill rating  | win/loss history|
              | randomly       | for the       | across past     |
              |                | tournament's  | tournaments     |
              |                | skill         |                 |
              +---------------+ +-------------+ +---------------+
```

**Context class:** `BracketGenerator` holds a reference to an `AssignmentStrategy`. When the API receives a bracket generation request with a `strategy` parameter, the controller resolves the correct strategy implementation and passes it to `BracketGenerator`.

**Adding new strategies:** Create a new class implementing `AssignmentStrategy`. Register it in a strategy registry (map of strategy name to class). No existing code changes required -- Open/Closed Principle.

### Bracket Generation Algorithm

1. **Receive** participant list and strategy type.
2. **Seed** participants using the selected strategy (produces an ordered list).
3. **Determine bracket size:** Round up participant count to next power of 2 (e.g., 12 participants -> 16 slots -> 4 byes).
4. **Place byes:** Standard seeding places byes against top seeds so they advance without playing in round 1.
5. **Generate rounds:** For a bracket of size N, create log2(N) rounds.
6. **Generate matches:** First round gets N/2 matches. Subsequent rounds get half the previous count.
7. **Persist** rounds and matches to database.
8. **Return** the bracket structure.

---

## API Resource Structure

Organize endpoints around REST resources:

| Resource | Endpoints | Notes |
|----------|-----------|-------|
| **Users** | GET/POST /users, GET/PATCH/DELETE /users/:id | CRUD + picture upload |
| **Skills** | GET/POST /skills, GET/PATCH/DELETE /skills/:id | Includes translations |
| **Tournaments** | GET/POST /tournaments, GET/PATCH/DELETE /tournaments/:id | Core CRUD |
| **Participants** | GET/POST /tournaments/:id/participants, DELETE .../:pid | Nested under tournament |
| **Bracket** | POST /tournaments/:id/bracket, GET /tournaments/:id/bracket, DELETE /tournaments/:id/bracket | Generate, view, reset |
| **Matches** | GET /tournaments/:id/matches, PATCH /matches/:id | Update winner |
| **Records** | GET /users/:id/records, GET /tournaments/:id/records | Historical placements |
| **Languages** | GET/POST /languages, PATCH/DELETE /languages/:id | Admin only |
| **Text Constants** | GET /i18n?lang=XX, POST/PATCH/DELETE /i18n/:id | Admin CRUD + bulk fetch |
| **Auth** | POST /auth/login, POST /auth/register, GET /auth/me | Scaffolded, not enforced |

---

## Suggested Build Order

Dependencies drive the order. Each layer depends on the one before it.

```
Phase 1: Foundation
  Docker Compose + MariaDB + Backend skeleton + DB migrations
  (Everything else depends on this)
       |
       v
Phase 2: Core Data
  Users CRUD + Skills CRUD + i18n system (languages + text constants)
  (Tournaments need users and skills to exist)
       |
       v
Phase 3: Tournament Core
  Tournaments CRUD + Participant assignment
  (Brackets need tournaments with participants)
       |
       v
Phase 4: Bracket Engine
  Strategy Pattern implementation + Bracket generation + Match management
  (This is the core domain logic -- depends on all prior data)
       |
       v
Phase 5: Records & History
  Placement tracking + Streak-based strategy (needs historical data)
  (Streak strategy specifically needs records to function)
       |
       v
Phase 6: Frontend + Polish
  SPA consuming all API endpoints + bracket visualization + auth scaffolding UI
  (Can be developed in parallel from Phase 2 onward, but full integration here)
```

**Key dependency insight:** The Streak-based strategy cannot be built until the records/history system exists, because it queries past tournament results. Build Random and Skill-based strategies in Phase 4, defer Streak to Phase 5.

---

## Anti-Patterns to Avoid

### Anti-Pattern 1: Storing bracket structure as JSON blob
**What:** Dumping the entire bracket tree into a single JSON column on the tournament row.
**Why bad:** Cannot query individual matches, cannot update a single match result without rewriting the blob, no referential integrity, no indexing.
**Instead:** Normalize into `rounds` and `matches` tables with proper foreign keys. The bracket is a queryable, updatable relational structure.

### Anti-Pattern 2: Computing rounds on the fly from match positions
**What:** Not storing rounds explicitly, instead deriving round number from match position math.
**Why bad:** Fragile, hard to debug, impossible to handle edge cases like byes cleanly, and makes queries for "all matches in the semifinals" unnecessarily complex.
**Instead:** Explicit `rounds` table. Each match belongs to a round. Simple, queryable, debuggable.

### Anti-Pattern 3: Hardcoded translation strings
**What:** Putting German/English strings directly in frontend code or config files.
**Why bad:** The project requires admin CRUD for text constants and the ability to add new languages. File-based i18n cannot support this without redeployment.
**Instead:** Database-driven i18n with an API endpoint. Frontend fetches translations on language switch.

### Anti-Pattern 4: Strategy selection via if/else chains
**What:** `if (strategy == "random") { ... } else if (strategy == "skill") { ... }` in the bracket generation code.
**Why bad:** Violates Open/Closed Principle. Adding a new strategy requires modifying existing code. The project explicitly calls for OOP-based strategies.
**Instead:** Strategy Pattern with a registry. New strategies are new classes, registered by name.

### Anti-Pattern 5: Bidirectional match linking (doubly-linked bracket)
**What:** Each match stores both its parent (next round) and children (previous round) match IDs.
**Why bad:** Redundant data, sync issues when modifying bracket structure, complex update logic.
**Instead:** Matches link upward only (optional `next_match_id` or derive from round/position). The bracket tree is traversable from the structure of rounds and match positions.

---

## Scalability Considerations

This is a lightweight app for small-to-medium tournaments. Scalability is not a primary concern, but these patterns prevent problems:

| Concern | Current Scale (10s of tournaments) | Future Scale (1000s) |
|---------|------------------------------------|-----------------------|
| Bracket generation | Synchronous, in-request | Still fine -- O(n log n) for n participants |
| Translation loading | Load all keys per language on startup | Add HTTP caching headers (ETag/Last-Modified) |
| Match updates | Single UPDATE + propagation | Add optimistic locking (version column) if concurrent editing becomes an issue |
| Image storage | URL references (external hosting) | Consider object storage (S3/MinIO) if self-hosting images |

---

## Sources

- [Bracket (open-source tournament system)](https://docs.bracketapp.nl/) -- architecture reference
- [Datensen: Designing a Sports Tournament Data Model](https://www.datensen.com/blog/data-model/designing-a-sports-tournament-data-model/) -- database schema patterns
- [Toornament Developer API: Structure Overview](https://developer.toornament.com/v2/doc/structure_overview) -- professional tournament API hierarchy
- [tournament-organizer on GitHub](https://github.com/david-torres/tournament-organizer) -- REST API reference for tournament management
- [Refactoring.guru: Strategy Pattern](https://refactoring.guru/design-patterns/strategy) -- OOP pattern reference
- [Laracasts: Database Design for Tournament](https://laracasts.com/discuss/channels/tips/database-design-for-tournament) -- community schema discussion
- [SQLTeam: Playoff Brackets Single Elimination](https://www.sqlteam.com/forums/topic.asp?TOPIC_ID=83900) -- SQL-based bracket implementation
