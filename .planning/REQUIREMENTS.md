# Requirements: SchnitzelTourney

**Defined:** 2026-04-05
**Core Value:** Users can quickly create tournaments, assign participants, generate brackets with smart seeding strategies, and track results

## v1 Requirements

Requirements for initial release. Each maps to roadmap phases.

### Infrastructure

- [x] **INFRA-01**: Docker Compose orchestrates all services (backend, frontend, MariaDB)
- [x] **INFRA-02**: MariaDB runs as a dedicated Docker service with persistent volume
- [x] **INFRA-03**: Backend service starts only after MariaDB is healthy (healthcheck)
- [x] **INFRA-04**: Database schema managed via Flyway migrations
- [x] **INFRA-05**: Frontend served via Nginx container as SPA
- [x] **INFRA-06**: LAN access documentation with port forwarding instructions (access from phone/other devices)

### Internationalization

- [x] **I18N-01**: Database-driven translation key system (not file-based)
- [x] **I18N-02**: German and English supported as default languages
- [x] **I18N-03**: Admin can create/edit/delete languages
- [x] **I18N-04**: Admin can create/edit/delete text constants per language
- [x] **I18N-05**: All UI labels load from translation key API
- [x] **I18N-06**: Language switching in the frontend without page reload

### User Management

- [x] **USER-01**: Admin can create users with name and picture
- [x] **USER-02**: Admin can assign multiple nicknames to a user
- [x] **USER-03**: Admin can assign skill ratings to users (user-skill-proficiency)
- [x] **USER-04**: Admin can edit and delete users
- [x] **USER-05**: User list with search and image preview

### Skill Management

- [x] **SKILL-01**: Admin can create skills with localized name, picture, and description
- [x] **SKILL-02**: Admin can edit and delete skills
- [x] **SKILL-03**: Skill names and descriptions follow i18n key system

### Tournament Management

- [x] **TOURN-01**: Admin can create tournaments with name and picture
- [x] **TOURN-02**: Admin can assign skills used in a tournament
- [x] **TOURN-03**: Admin can load existing tournaments
- [x] **TOURN-04**: Admin can delete tournaments
- [x] **TOURN-05**: Tournament has status lifecycle (Draft -> Active -> Complete)

### Participant Assignment

- [x] **PART-01**: Admin can assign users to a tournament via searchable dropdown with image preview
- [x] **PART-02**: Admin can create new users inline during assignment process
- [x] **PART-03**: Admin can remove participants from a tournament (before bracket generation)

### Bracket Engine

- [x] **BRKT-01**: Single-elimination bracket generation from assigned participants
- [x] **BRKT-02**: Automatic BYE handling for non-power-of-2 participant counts (evenly distributed)
- [x] **BRKT-03**: Bracket data model uses match tree structure (next_match_id foreign key)
- [x] **BRKT-04**: Admin can create and delete brackets
- [x] **BRKT-05**: Admin can select match winner with automatic advancement to next round
- [x] **BRKT-06**: Visual bracket tree display (SVG/canvas, responsive)

### Tournament Formats (OOP Strategy Pattern)

- [x] **FMT-01**: OOP Strategy Pattern interface for tournament formats (common interface for matchup generation, advancement, termination)
- [x] **FMT-02**: Double elimination format (Winners + Losers bracket, Grand Final with bracket reset option)
- [x] **FMT-03**: Consolation bracket format (losers from single elim play for 3rd place)
- [x] **FMT-04**: Round robin format (everyone plays everyone, rankings by points)
- [x] **FMT-05**: King of the Hill format (champion defends against sequential challengers)
- [x] **FMT-06**: Stepladder format (lowest seeds play first, winner climbs to face next seed)
- [x] **FMT-07**: Admin can select tournament format before bracket generation
- [x] **FMT-08**: Visual display adapts to each format type (bracket tree, standings table, etc.)

### Seeding Strategies

- [x] **SEED-01**: OOP Strategy Pattern interface for seeding (participants in, seeded bracket out)
- [x] **SEED-02**: Random seeding strategy
- [x] **SEED-03**: Skill-based seeding strategy (uses user-skill proficiency ratings)
- [x] **SEED-04**: Streak-based seeding strategy (loss streaks get favorable matchups, win streaks get harder ones)
- [x] **SEED-05**: Admin can select which seeding strategy to use before bracket generation
- [x] **SEED-06**: Streak strategy has explicit fallback for cold-start (no history yet)

### Records

- [x] **REC-01**: System records which users participated in which tournament
- [x] **REC-02**: System records final placement per user per tournament
- [x] **REC-03**: Records view showing user tournament history and placements

### Authentication Scaffolding

- [x] **AUTH-01**: Login API endpoint exists but does not enforce access control
- [x] **AUTH-02**: Login UI page exists but can be bypassed
- [x] **AUTH-03**: Spring Security filter chain configured for future enforcement toggle

## v2 Requirements

Deferred to future release. Tracked but not in current roadmap.

### Tournament Formats

- **FMT-V2-01**: Swiss-system tournament format
- **FMT-V2-02**: GSL Groups (Dual Tournament) format
- **FMT-V2-03**: Page Playoff (4-team) format

### Social Features

- **SOC-01**: Public shareable bracket URL for spectators
- **SOC-02**: Player profile pages with statistics

### Advanced Analytics

- **ANAL-01**: Win-rate tracking per user per skill
- **ANAL-02**: Head-to-head statistics between users
- **ANAL-03**: Tournament history dashboard with graphs

### Full Authentication

- **FAUTH-01**: Enforced login required for admin actions
- **FAUTH-02**: Role-based access control (admin vs viewer)
- **FAUTH-03**: OAuth provider support (Google, GitHub)

## Out of Scope

Explicitly excluded. Documented to prevent scope creep.

| Feature | Reason |
|---------|--------|
| Real-time WebSocket updates | Over-engineered for small group casual tournaments; polling/refresh sufficient |
| Discord/Twitch integration | Esports platform feature, not relevant for casual in-person tournaments |
| Embed/widget system | Distribution feature for SaaS platforms, not self-hosted tools |
| Payment/registration system | Massive complexity, participants added directly by admin |
| Print-to-PDF bracket export | Browser print (Ctrl+P) is sufficient |
| Mobile native app | Responsive web covers mobile viewing needs |
| Manual drag-and-drop seeding | OOP strategies replace manual seeding for v1 |

## Traceability

Which phases cover which requirements. Updated during roadmap creation.

| Requirement | Phase | Status |
|-------------|-------|--------|
| INFRA-01 | Phase 1 | Complete |
| INFRA-02 | Phase 1 | Complete |
| INFRA-03 | Phase 1 | Complete |
| INFRA-04 | Phase 1 | Complete |
| INFRA-05 | Phase 1 | Complete |
| INFRA-06 | Phase 1 | Complete |
| I18N-01 | Phase 2 | Complete |
| I18N-02 | Phase 2 | Complete |
| I18N-03 | Phase 2 | Complete |
| I18N-04 | Phase 2 | Complete |
| I18N-05 | Phase 2 | Complete |
| I18N-06 | Phase 2 | Complete |
| USER-01 | Phase 2 | Complete |
| USER-02 | Phase 2 | Complete |
| USER-03 | Phase 2 | Complete |
| USER-04 | Phase 2 | Complete |
| USER-05 | Phase 2 | Complete |
| SKILL-01 | Phase 2 | Complete |
| SKILL-02 | Phase 2 | Complete |
| SKILL-03 | Phase 2 | Complete |
| TOURN-01 | Phase 3 | Complete |
| TOURN-02 | Phase 3 | Complete |
| TOURN-03 | Phase 3 | Complete |
| TOURN-04 | Phase 3 | Complete |
| TOURN-05 | Phase 3 | Complete |
| PART-01 | Phase 3 | Complete |
| PART-02 | Phase 3 | Complete |
| PART-03 | Phase 3 | Complete |
| BRKT-01 | Phase 4 | Complete |
| BRKT-02 | Phase 4 | Complete |
| BRKT-03 | Phase 4 | Complete |
| BRKT-04 | Phase 4 | Complete |
| BRKT-05 | Phase 4 | Complete |
| BRKT-06 | Phase 4 | Complete |
| SEED-01 | Phase 4 | Complete |
| SEED-02 | Phase 4 | Complete |
| SEED-03 | Phase 4 | Complete |
| SEED-04 | Phase 4 | Complete |
| SEED-05 | Phase 4 | Complete |
| SEED-06 | Phase 4 | Complete |
| REC-01 | Phase 4 | Complete |
| REC-02 | Phase 4 | Complete |
| REC-03 | Phase 4 | Complete |
| AUTH-01 | Phase 2 | Complete |
| AUTH-02 | Phase 2 | Complete |
| AUTH-03 | Phase 2 | Complete |
| FMT-01 | Phase 5 | Complete |
| FMT-02 | Phase 5 | Complete |
| FMT-03 | Phase 5 | Complete |
| FMT-04 | Phase 5 | Complete |
| FMT-05 | Phase 5 | Complete |
| FMT-06 | Phase 5 | Complete |
| FMT-07 | Phase 5 | Complete |
| FMT-08 | Phase 5 | Complete |

**Coverage:**
- v1 requirements: 53 total
- Mapped to phases: 53
- Unmapped: 0

---
*Requirements defined: 2026-04-05*
*Last updated: 2026-04-05 after adding tournament format requirements*
