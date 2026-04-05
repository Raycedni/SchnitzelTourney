# Phase 5: Additional Tournament Formats - Context

**Gathered:** 2026-04-05
**Status:** Ready for planning

<domain>
## Phase Boundary

Admins can select from 6 tournament formats (Single Elimination, Double Elimination, Consolation Bracket, Round Robin, King of the Hill, Stepladder) when generating a bracket. Each format implements its own match generation, winner advancement, and completion logic via OOP Strategy Pattern. Visual display adapts per format type: bracket trees for elimination formats, standings table + match matrix for Round Robin, linear progression for KotH/Stepladder.

</domain>

<decisions>
## Implementation Decisions

### Format Strategy Architecture
- **D-01:** Parallel Strategy Pattern mirroring the existing seeding strategy infrastructure. A `FormatStrategy` interface with factory, each format implements `generateMatches`, `advanceWinner`, `isComplete`. Factory resolves strategy from a `TournamentFormat` enum on the Tournament entity.
- **D-02:** Reuse the existing `BracketMatch` entity across all formats. Add a `bracket_type` or `bracket_side` discriminator column (e.g., WINNERS, LOSERS, CONSOLATION, MAIN) to distinguish bracket sides in double elimination and consolation formats. Minimizes schema changes.
- **D-03:** Add `TournamentFormat` enum: `SINGLE_ELIMINATION`, `DOUBLE_ELIMINATION`, `CONSOLATION`, `ROUND_ROBIN`, `KING_OF_THE_HILL`, `STEPLADDER`. New column on `tournament` table via Flyway migration.
- **D-04:** Existing `BracketGenerationService` refactored to delegate to format strategies. Current single-elimination logic extracted into `SingleEliminationFormat` strategy as the baseline.

### Double Elimination UX
- **D-05:** Winners and Losers brackets display side-by-side (or vertically stacked on mobile) — winners bracket on top/left, losers bracket below/right, Grand Final node connecting them.
- **D-06:** Grand Final bracket reset is a configurable option on the tournament form. When enabled, if the losers bracket winner beats the winners bracket champion, a reset match occurs. Admin toggles this during tournament setup.

### Round Robin Display
- **D-07:** Round Robin results display as a standings table with W/L/D columns and total points, plus an optional match matrix grid showing all head-to-head results.
- **D-08:** Round Robin rankings use points-based system: 3 for win, 1 for draw, 0 for loss. Tiebreakers: head-to-head result first, then score differential.

### King of the Hill & Stepladder
- **D-09:** KotH displays as a linear progression — current champion at top, sequential challengers below. Each match shows the defense number.
- **D-10:** Stepladder displays as a vertical ladder — lowest seeds start at bottom, winner climbs up to face next seed. Final match at top.

### Format Selection UI
- **D-11:** Format selection is a dropdown/select above seeding strategy on the tournament edit form (DRAFT status only, like existing seeding controls). Format choice may constrain which seeding options are available.
- **D-12:** Format-specific settings (e.g., bracket reset toggle for Double Elimination, points configuration for Round Robin) appear as an inline collapsible section below the format selector, shown conditionally based on selected format.

### Claude's Discretion
- SVG layout algorithms for each new format (double bracket rendering, round robin matrix, linear progressions)
- API endpoint structure for format-specific operations
- Flyway migration numbering (continues from V11)
- Match scheduling algorithm for Round Robin (how to generate the schedule)
- KotH/Stepladder match ordering logic
- Consolation bracket participant selection (which losers from which rounds)
- Format-specific record/placement calculation
- Whether draws are possible (likely only for Round Robin)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — FMT-01..08 requirement definitions

### Prior Phase Context
- `.planning/phases/04-brackets-seeding-records/04-CONTEXT.md` — Phase 4 decisions on SVG bracket, match progression, records (D-01 through D-15)

### Existing Strategy Pattern (model for format strategies)
- `backend/src/main/java/com/schnitzeltourney/seeding/SeedingStrategyInterface.java` — Strategy interface pattern to mirror
- `backend/src/main/java/com/schnitzeltourney/seeding/SeedingStrategyFactory.java` — Factory pattern to mirror

### Bracket Generation (to be refactored)
- `backend/src/main/java/com/schnitzeltourney/service/BracketGenerationService.java` — Current single-elimination logic to extract into strategy
- `backend/src/main/java/com/schnitzeltourney/service/BracketService.java` — Orchestration layer to extend with format awareness

### Existing Entities (to be extended)
- `backend/src/main/java/com/schnitzeltourney/entity/Tournament.java` — Add format enum field
- `backend/src/main/java/com/schnitzeltourney/entity/BracketMatch.java` — Add bracket_side discriminator
- `backend/src/main/java/com/schnitzeltourney/entity/SeedingStrategy.java` — Enum pattern to mirror for TournamentFormat

### Frontend Bracket Components (to be extended)
- `frontend/src/components/bracket/BracketSvg.vue` — Base SVG bracket component to extend per format
- `frontend/src/components/bracket/MatchNode.vue` — Reusable match node component
- `frontend/src/pages/admin/TournamentFormPage.vue` — Add format selector
- `frontend/src/pages/admin/BracketViewPage.vue` — Route format to correct visualization

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `SeedingStrategyInterface` + `SeedingStrategyFactory`: Proven Strategy Pattern that can be mirrored for format strategies
- `BracketSvg.vue`, `MatchNode.vue`, `MatchDetailPanel.vue`: SVG bracket rendering pipeline — extensible for new format layouts
- `BracketMatch` entity: General-purpose match entity with self-referencing FK, score fields, and winner tracking
- `BracketMatchMapper` + `TournamentRecordMapper`: MapStruct mappers for match/record DTOs

### Established Patterns
- Strategy Pattern with factory (seeding package)
- Flyway migrations for schema changes (V1-V11 established)
- PrimeVue SelectButton for option selection (used for seeding strategy)
- i18n keys stored in DB via text_constant table
- API client pattern: typed fetch wrappers in `frontend/src/api/`

### Integration Points
- Tournament entity: Add `format` enum field alongside existing `seedingStrategy`
- BracketMatch entity: Add `bracketSide` discriminator
- BracketGenerationService: Refactor to delegate to format strategy
- BracketViewPage: Route to format-specific SVG renderer
- TournamentFormPage: Add format selector widget

</code_context>

<specifics>
## Specific Ideas

No specific requirements — open to standard approaches. Phase 4's custom SVG approach (D-01) was explicitly chosen to be extensible for Phase 5's additional formats.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope

</deferred>

---

*Phase: 05-additional-tournament-formats*
*Context gathered: 2026-04-05*
