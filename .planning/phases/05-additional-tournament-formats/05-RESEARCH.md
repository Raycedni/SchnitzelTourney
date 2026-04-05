# Phase 5: Additional Tournament Formats - Research

**Researched:** 2026-04-05
**Domain:** Tournament format algorithms, OOP Strategy Pattern, SVG visualization
**Confidence:** HIGH

## Summary

This phase adds five new tournament formats alongside the existing single elimination: Double Elimination, Consolation Bracket, Round Robin, King of the Hill, and Stepladder. The architecture mirrors the proven seeding strategy pattern already in the codebase (`SeedingStrategyInterface` + `SeedingStrategyFactory`), creating a parallel `FormatStrategy` interface with factory resolution from a `TournamentFormat` enum.

The primary complexity lies in (1) double elimination's losers bracket match generation and advancement logic, (2) round robin schedule generation via the circle/rotation algorithm, and (3) adapting the frontend to render three distinct visualization types: bracket trees (elimination formats), standings tables (round robin), and linear progressions (KotH/Stepladder). The existing `BracketMatch` entity can be reused across all formats with the addition of a `bracket_side` discriminator column.

**Primary recommendation:** Implement the `FormatStrategy` interface first, extract existing single-elimination logic into `SingleEliminationFormat` as baseline, then layer each new format as an independent strategy implementation. Frontend visualization should use a format-aware router component that delegates to the correct SVG/table renderer per format type.

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions
- **D-01:** Parallel Strategy Pattern mirroring the existing seeding strategy infrastructure. A `FormatStrategy` interface with factory, each format implements `generateMatches`, `advanceWinner`, `isComplete`. Factory resolves strategy from a `TournamentFormat` enum on the Tournament entity.
- **D-02:** Reuse the existing `BracketMatch` entity across all formats. Add a `bracket_type` or `bracket_side` discriminator column (e.g., WINNERS, LOSERS, CONSOLATION, MAIN) to distinguish bracket sides in double elimination and consolation formats.
- **D-03:** Add `TournamentFormat` enum: `SINGLE_ELIMINATION`, `DOUBLE_ELIMINATION`, `CONSOLATION`, `ROUND_ROBIN`, `KING_OF_THE_HILL`, `STEPLADDER`. New column on `tournament` table via Flyway migration.
- **D-04:** Existing `BracketGenerationService` refactored to delegate to format strategies. Current single-elimination logic extracted into `SingleEliminationFormat` strategy as the baseline.
- **D-05:** Winners and Losers brackets display side-by-side (or vertically stacked on mobile) -- winners bracket on top/left, losers bracket below/right, Grand Final node connecting them.
- **D-06:** Grand Final bracket reset is a configurable option on the tournament form. When enabled, if the losers bracket winner beats the winners bracket champion, a reset match occurs. Admin toggles this during tournament setup.
- **D-07:** Round Robin results display as a standings table with W/L/D columns and total points, plus an optional match matrix grid showing all head-to-head results.
- **D-08:** Round Robin rankings use points-based system: 3 for win, 1 for draw, 0 for loss. Tiebreakers: head-to-head result first, then score differential.
- **D-09:** KotH displays as a linear progression -- current champion at top, sequential challengers below. Each match shows the defense number.
- **D-10:** Stepladder displays as a vertical ladder -- lowest seeds start at bottom, winner climbs up to face next seed. Final match at top.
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

### Deferred Ideas (OUT OF SCOPE)
None
</user_constraints>

<phase_requirements>
## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| FMT-01 | OOP Strategy Pattern interface for tournament formats | Mirror existing `SeedingStrategyInterface` + factory pattern; `FormatStrategy` with `generateMatches`, `advanceWinner`, `isComplete`, `calculatePlacements` |
| FMT-02 | Double elimination format (Winners + Losers bracket, Grand Final with bracket reset option) | Losers bracket uses minor/major round structure; grand final with optional reset match; total matches = 2N-2 or 2N-1 |
| FMT-03 | Consolation bracket format (losers from single elim play for 3rd place) | Semi-final losers play a consolation match; simple single extra match attached to base single-elimination |
| FMT-04 | Round robin format (everyone plays everyone, rankings by points) | Circle/rotation algorithm for schedule generation; N-1 rounds for N participants; 3/1/0 point system |
| FMT-05 | King of the Hill format (champion defends against sequential challengers) | Highest seed starts as champion, challengers ordered by descending seed; N-1 matches total |
| FMT-06 | Stepladder format (lowest seeds play first, winner climbs to face next seed) | Bottom-up progression; N-1 matches total; match 1 is seed N vs seed N-1, winner faces N-2, etc. |
| FMT-07 | Admin can select tournament format before bracket generation | Add `TournamentFormat` enum + column on tournament table; format selector dropdown on form page |
| FMT-08 | Visual display adapts to each format type | Three renderer types: tree (elimination), standings table (round robin), linear progression (KotH/Stepladder) |
</phase_requirements>

## Architecture Patterns

### Recommended Project Structure

```
backend/src/main/java/com/schnitzeltourney/
├── format/                          # NEW: Format strategy package
│   ├── FormatStrategy.java          # Strategy interface
│   ├── FormatStrategyFactory.java   # Factory (mirrors SeedingStrategyFactory)
│   ├── SingleEliminationFormat.java # Extracted from BracketGenerationService
│   ├── DoubleEliminationFormat.java
│   ├── ConsolationFormat.java
│   ├── RoundRobinFormat.java
│   ├── KingOfTheHillFormat.java
│   └── StepladderFormat.java
├── entity/
│   ├── TournamentFormat.java        # NEW: Enum
│   ├── BracketSide.java             # NEW: Enum (WINNERS, LOSERS, CONSOLATION, MAIN)
│   ├── BracketMatch.java            # MODIFIED: Add bracketSide field
│   └── Tournament.java              # MODIFIED: Add format + formatSettings fields
└── service/
    ├── BracketGenerationService.java  # MODIFIED: Delegate to FormatStrategy
    └── BracketService.java            # MODIFIED: Format-aware advancement + completion

frontend/src/
├── components/bracket/
│   ├── BracketSvg.vue               # EXISTING: Single elimination tree (rename to SingleElimBracket.vue or keep as-is)
│   ├── DoubleElimBracket.vue        # NEW: Winners + Losers side-by-side SVG
│   ├── ConsolationBracket.vue       # NEW: Single elim + consolation match SVG
│   ├── RoundRobinDisplay.vue        # NEW: Standings table + match matrix
│   ├── LinearBracket.vue            # NEW: Shared for KotH + Stepladder
│   ├── StandingsTable.vue           # NEW: W/L/D points table component
│   ├── MatchMatrix.vue              # NEW: Head-to-head grid component
│   ├── MatchNode.vue                # EXISTING: Reuse across all formats
│   └── MatchDetailPanel.vue         # EXISTING: Reuse, may need draw support for RR
├── pages/admin/
│   └── BracketViewPage.vue          # MODIFIED: Format-aware renderer routing
└── api/
    └── tournaments.ts               # MODIFIED: Add format field to types + format settings
```

### Pattern 1: FormatStrategy Interface

**What:** Java interface defining the contract for tournament format behavior, mirroring the existing `SeedingStrategyInterface` pattern.
**When to use:** Every format implements this interface.
**Example:**
```java
// Source: Mirrors existing SeedingStrategyInterface pattern
public interface FormatStrategy {

    TournamentFormat getType();

    /**
     * Generates all matches for this format given seeded participants.
     * Returns the matches in save order (top-down for FK constraints).
     */
    List<BracketMatch> generateMatches(Tournament tournament,
                                        List<TournamentParticipant> seededParticipants);

    /**
     * Advances the winner of a match according to format rules.
     * For double elimination, also handles loser dropping to losers bracket.
     * Returns all matches modified during advancement.
     */
    List<BracketMatch> advanceWinner(BracketMatch match, TournamentParticipant winner);

    /**
     * Handles the loser of a match. Only meaningful for formats where
     * losers have further matches (double elim, consolation).
     * Default no-op for formats where losers are simply eliminated.
     */
    default void handleLoser(BracketMatch match, TournamentParticipant loser) {}

    /**
     * Returns true if all matches in the tournament are complete.
     */
    boolean isComplete(List<BracketMatch> matches);

    /**
     * Calculates placement records for all participants.
     * Format-specific: elimination round for brackets, points for round robin.
     */
    List<TournamentRecord> calculatePlacements(Tournament tournament,
                                                List<BracketMatch> matches);

    /**
     * Whether this format supports draws (ties). Only true for Round Robin.
     */
    default boolean supportsDraw() { return false; }
}
```

### Pattern 2: FormatStrategyFactory

**What:** Spring-managed factory that resolves format strategy by enum, identical to `SeedingStrategyFactory`.
**Example:**
```java
@Component
@RequiredArgsConstructor
public class FormatStrategyFactory {
    private final List<FormatStrategy> strategies;

    public FormatStrategy getStrategy(TournamentFormat type) {
        return strategies.stream()
                .filter(s -> s.getType() == type)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No format strategy found for type: " + type));
    }
}
```

### Pattern 3: Format-Aware BracketViewPage Router

**What:** Frontend component that reads the tournament format and renders the correct visualization.
**Example:**
```vue
<!-- BracketViewPage.vue modification -->
<component
  :is="bracketComponent"
  :bracket="bracket"
  :tournament="tournament"
  @select-match="openMatchDetail"
/>

<script setup>
const bracketComponent = computed(() => {
  switch (tournament.value?.format) {
    case 'DOUBLE_ELIMINATION': return DoubleElimBracket
    case 'CONSOLATION': return ConsolationBracket
    case 'ROUND_ROBIN': return RoundRobinDisplay
    case 'KING_OF_THE_HILL':
    case 'STEPLADDER': return LinearBracket
    default: return BracketSvg // existing single elimination
  }
})
</script>
```

### Anti-Patterns to Avoid
- **Giant switch statements in BracketService:** Do NOT add format-specific logic as if/switch blocks in the service layer. Delegate to strategy implementations.
- **Separate entity per format:** Do NOT create `DoubleElimMatch`, `RoundRobinMatch`, etc. The existing `BracketMatch` entity with a `bracketSide` discriminator handles all formats.
- **Coupling BracketGenerationService to format specifics:** After refactoring, `BracketGenerationService` should only call `formatStrategy.generateMatches()` -- no format-specific code remains in the service.

## Format Algorithm Details

### Double Elimination

**Structure for N participants:**
- Winners bracket: Standard single-elimination tree (same as current implementation)
- Losers bracket: Alternating minor/major rounds
  - Minor round: Losers bracket survivors play each other
  - Major round: Losers bracket survivors face dropdowns from winners bracket
- Grand Final: Winners bracket champion vs. Losers bracket champion
- Optional reset match if losers bracket champion wins grand final
- Total matches: 2N - 2 (without reset) or 2N - 1 (with reset)

**Losers Bracket Round Structure (for 8 participants):**
- W Round 1: 4 matches (4 losers drop to L)
- L Round 1 (minor): 2 matches among 4 losers
- W Round 2: 2 matches (2 losers drop to L)
- L Round 2 (major): 2 matches (L Round 1 winners vs W Round 2 losers)
- L Round 3 (minor): 1 match
- W Round 3 (Final): 1 match (1 loser drops to L)
- L Round 4 (major): 1 match
- Grand Final: 1 match (+1 reset if needed)

**Key implementation detail:** When recording a match result in the winners bracket, the loser must be "dropped" into the correct losers bracket position. The `handleLoser` method handles this routing. The `nextMatch` FK on `BracketMatch` is used for winner advancement; a separate `loserNextMatch` reference (or computed lookup by round/position/bracketSide) routes losers.

**Recommendation:** Add `loser_next_match_id` and `loser_next_match_slot` columns to `BracketMatch` to handle loser advancement in double elimination. This is cleaner than computing the drop position at runtime.

### Consolation Bracket

**Structure:** Standard single-elimination bracket + one extra consolation match.
- Main bracket runs identically to current single elimination
- Semi-final losers play a consolation match for 3rd place
- `bracketSide` = `MAIN` for regular matches, `CONSOLATION` for the 3rd place match
- Only works for 4+ participants (need semi-finals to have 2 losers)

**Placement:** Winner = 1st, Final loser = 2nd, Consolation winner = 3rd, Consolation loser = 4th, then by elimination round as normal.

### Round Robin

**Circle/Rotation Algorithm for Schedule Generation:**
1. Number participants 1 through N
2. If N is odd, add a dummy participant (BYE); treat as N+1
3. Fix participant 1 in position; arrange others in a circle
4. For each of N-1 rounds, pair participants across the circle
5. Rotate all participants except #1 clockwise by one position
6. Total matches: N*(N-1)/2

**Match representation with BracketMatch entity:**
- `roundNumber` = the round (1 through N-1)
- `matchPosition` = position within the round (0 through N/2 - 1)
- `bracketSide` = `MAIN`
- `nextMatch` = null (no advancement -- all matches independent)
- Draws supported: when `winner` is null but both scores are set and equal, treat as a draw

**Draw handling:** Add a `isDraw` boolean to `BracketMatch` (or infer from `winner == null && participant1Score != null && participant1Score.equals(participant2Score)`). The simpler approach is inference -- no schema change needed.

**Standings calculation:** Query all matches for the tournament, count wins/losses/draws per participant, calculate points (3W + 1D), rank by points, then tiebreak by head-to-head then score differential.

### King of the Hill

**Structure:**
- Highest-seeded participant starts as champion
- Remaining participants ordered by descending seed become challengers
- Match 1: Champion vs challenger 1 (2nd seed)
- Match 2: Match 1 winner vs challenger 2 (3rd seed)
- Continue until all challengers exhausted
- Total matches: N-1

**Match representation:**
- `roundNumber` = defense/match number (1 through N-1)
- `matchPosition` = 0 (one match per round)
- `bracketSide` = `MAIN`
- `nextMatch` = next defense match (linear chain)

### Stepladder

**Structure:**
- Lowest-seeded participants play first
- Match 1: Seed N vs Seed N-1
- Match 2: Match 1 winner vs Seed N-2
- Continue up until final match against Seed 1
- Total matches: N-1

**Match representation:** Same linear chain as KotH but bottom-up seed order. Identical data model, different visual orientation.

## Schema Changes

### Flyway Migrations (V12, V13)

**V12: Add format columns:**
```sql
-- Add tournament format and format settings to tournament table
ALTER TABLE tournament
    ADD COLUMN format VARCHAR(30) DEFAULT 'SINGLE_ELIMINATION',
    ADD COLUMN bracket_reset_enabled BOOLEAN DEFAULT FALSE;

-- Add bracket_side to bracket_match for multi-bracket formats
ALTER TABLE bracket_match
    ADD COLUMN bracket_side VARCHAR(20) DEFAULT 'MAIN';

-- Add loser advancement for double elimination
ALTER TABLE bracket_match
    ADD COLUMN loser_next_match_id BIGINT,
    ADD COLUMN loser_next_match_slot INT,
    ADD CONSTRAINT fk_bm_loser_next_match
        FOREIGN KEY (loser_next_match_id) REFERENCES bracket_match(id) ON DELETE SET NULL;
```

**V13: Seed i18n keys for format names and labels.**

### BracketSide Enum Values
```java
public enum BracketSide {
    MAIN,          // Single elim, consolation main, RR, KotH, Stepladder
    WINNERS,       // Double elimination winners bracket
    LOSERS,        // Double elimination losers bracket
    CONSOLATION,   // Consolation bracket 3rd place match
    GRAND_FINAL    // Double elimination grand final + reset
}
```

### TournamentFormat Enum
```java
public enum TournamentFormat {
    SINGLE_ELIMINATION,
    DOUBLE_ELIMINATION,
    CONSOLATION,
    ROUND_ROBIN,
    KING_OF_THE_HILL,
    STEPLADDER
}
```

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| Round robin schedule | Custom pairing logic | Circle/rotation algorithm | Mathematically proven to produce complete schedules with minimum rounds |
| Double elim losers bracket routing | Ad-hoc loser placement | Systematic minor/major round structure with `loserNextMatch` FK | Manual routing leads to incorrect pairings; the minor/major structure is well-defined |
| Standings calculation | In-memory sorting | JPQL aggregate query | N+1 problem avoided; database handles grouping and counting efficiently |

## Common Pitfalls

### Pitfall 1: Losers Bracket Dropout Ordering in Double Elimination
**What goes wrong:** Losers from winners bracket round X are placed incorrectly in the losers bracket, creating unfair matchups where two players from the same winners bracket match meet again.
**Why it happens:** Naive implementation just dumps losers into the next available losers bracket slot without considering seeding balance.
**How to avoid:** In each major round of the losers bracket, reverse the order of dropdowns relative to the winners bracket to avoid same-bracket-half rematches. The standard approach is to alternate the "fold direction" each round.
**Warning signs:** Two participants who played in W Round 1 meeting again in L Round 1.

### Pitfall 2: FK Save Order with Losers Bracket
**What goes wrong:** `DataIntegrityViolationException` when saving matches that reference not-yet-persisted parent matches.
**Why it happens:** The current implementation saves top-down (final first). With losers bracket and grand final, the dependency graph is more complex -- grand final depends on both winners final and losers final.
**How to avoid:** Build the complete match graph first, then topologically sort by FK dependencies before persisting. Save grand final first, then winners/losers finals, then earlier rounds.
**Warning signs:** Foreign key constraint violations during bracket generation.

### Pitfall 3: Round Robin Draw Handling
**What goes wrong:** The existing `recordMatchResult` method requires a `winnerId`. Round robin needs to support draws.
**Why it happens:** The API contract was designed for elimination formats where every match has a winner.
**How to avoid:** Make `winnerId` nullable in `MatchResultRequest` for round robin. When null and scores are equal, treat as draw. Validate that draws are only allowed for formats where `supportsDraw()` returns true.
**Warning signs:** 400 errors when trying to record a draw.

### Pitfall 4: Existing BracketService Hardcodes Single-Elimination Logic
**What goes wrong:** `recordMatchResult` assumes winner always advances to `nextMatch`. In round robin there is no next match. In double elimination, the loser also needs routing.
**Why it happens:** Current service was built for single elimination only.
**How to avoid:** Refactor `recordMatchResult` to delegate advancement to `FormatStrategy.advanceWinner()` and `FormatStrategy.handleLoser()`. The service becomes format-agnostic.
**Warning signs:** Losers not appearing in losers bracket after match result is recorded.

### Pitfall 5: BracketResponse DTO Insufficient for Round Robin
**What goes wrong:** The current `BracketResponse` only has `totalRounds` and `matches`. Round robin needs standings data (points, W/L/D per participant).
**Why it happens:** DTO was designed for tree-based bracket visualization.
**How to avoid:** Extend `BracketResponse` with optional `standings` list and `formatType` field. Standings contain participant name, wins, losses, draws, points, rank. Only populated for round robin.
**Warning signs:** Frontend has no data to render the standings table.

### Pitfall 6: Format-Specific Placement Logic
**What goes wrong:** Current `calculatePlacements` uses elimination round to determine placement. This produces nonsensical results for round robin (no elimination rounds) or KotH (only one round).
**Why it happens:** Placement calculation is hardcoded for single elimination structure.
**How to avoid:** Move placement logic into `FormatStrategy.calculatePlacements()`. Each format implements its own ranking: single/double elim use elimination round, consolation uses consolation match result, round robin uses points, KotH/Stepladder use final defense number.
**Warning signs:** Wrong placements after completing a non-elimination tournament.

## Code Examples

### Circle Algorithm for Round Robin Schedule Generation
```java
// Round Robin schedule generation using circle/rotation method
public List<BracketMatch> generateRoundRobinMatches(Tournament tournament,
                                                     List<TournamentParticipant> participants) {
    List<BracketMatch> matches = new ArrayList<>();
    int n = participants.size();
    boolean hasBye = n % 2 != 0;
    int effectiveN = hasBye ? n + 1 : n;
    int totalRounds = effectiveN - 1;

    // Create mutable list of participant indices (0-based)
    // Index 0 stays fixed, others rotate
    List<Integer> circle = new ArrayList<>();
    for (int i = 0; i < effectiveN; i++) {
        circle.add(i);
    }

    for (int round = 0; round < totalRounds; round++) {
        int matchPos = 0;
        for (int i = 0; i < effectiveN / 2; i++) {
            int home = circle.get(i);
            int away = circle.get(effectiveN - 1 - i);

            // Skip BYE matches (dummy participant index = n)
            if (hasBye && (home >= n || away >= n)) continue;

            BracketMatch match = new BracketMatch();
            match.setTournament(tournament);
            match.setRoundNumber(round + 1);
            match.setMatchPosition(matchPos++);
            match.setBracketSide(BracketSide.MAIN);
            match.setParticipant1(participants.get(home));
            match.setParticipant2(participants.get(away));
            match.setIsBye(false);
            matches.add(match);
        }

        // Rotate: fix position 0, rotate rest clockwise
        int last = circle.remove(circle.size() - 1);
        circle.add(1, last);
    }

    return matches;
}
```

### King of the Hill Match Generation
```java
public List<BracketMatch> generateKotHMatches(Tournament tournament,
                                               List<TournamentParticipant> seeded) {
    // Seed 1 is champion, seeds 2..N are challengers in order
    List<BracketMatch> matches = new ArrayList<>();
    BracketMatch previous = null;

    for (int i = 1; i < seeded.size(); i++) {
        BracketMatch match = new BracketMatch();
        match.setTournament(tournament);
        match.setRoundNumber(i);
        match.setMatchPosition(0);
        match.setBracketSide(BracketSide.MAIN);
        match.setIsBye(false);

        if (i == 1) {
            // First match: champion (seed 1) vs first challenger (seed 2)
            match.setParticipant1(seeded.get(0));
        }
        // Participant 2 is always the challenger for this round
        match.setParticipant2(seeded.get(i));

        if (previous != null) {
            previous.setNextMatch(match);
            previous.setNextMatchSlot(1); // winner goes to slot 1 (defender)
        }

        matches.add(match);
        previous = match;
    }

    return matches;
}
```

### Stepladder Match Generation
```java
public List<BracketMatch> generateStepladderMatches(Tournament tournament,
                                                     List<TournamentParticipant> seeded) {
    // Lowest seeds start: seed N vs seed N-1, winner vs seed N-2, etc.
    List<BracketMatch> matches = new ArrayList<>();
    int n = seeded.size();
    BracketMatch previous = null;

    for (int i = 0; i < n - 1; i++) {
        BracketMatch match = new BracketMatch();
        match.setTournament(tournament);
        match.setRoundNumber(i + 1);
        match.setMatchPosition(0);
        match.setBracketSide(BracketSide.MAIN);
        match.setIsBye(false);

        if (i == 0) {
            // First match: lowest two seeds
            match.setParticipant1(seeded.get(n - 2)); // seed N-1
            match.setParticipant2(seeded.get(n - 1)); // seed N
        } else {
            // Participant 2 is the next seed up
            match.setParticipant2(seeded.get(n - 1 - i));
        }

        if (previous != null) {
            previous.setNextMatch(match);
            previous.setNextMatchSlot(1); // winner goes to slot 1
        }

        matches.add(match);
        previous = match;
    }

    return matches;
}
```

### Format-Aware BracketResponse Extension
```java
@Data
@NoArgsConstructor
public class BracketResponse {
    private Long tournamentId;
    private int totalRounds;
    private String format;           // NEW
    private List<BracketMatchResponse> matches;
    private List<StandingsEntry> standings;  // NEW: only for round robin

    @Data
    @NoArgsConstructor
    public static class StandingsEntry {
        private Long participantId;
        private String userName;
        private String userPictureUrl;
        private int wins;
        private int losses;
        private int draws;
        private int points;
        private int scoreDifferential;
        private int rank;
    }
}
```

### BracketMatchResponse Extension
```java
@Data
@NoArgsConstructor
public class BracketMatchResponse {
    private Long id;
    private int roundNumber;
    private int matchPosition;
    private String bracketSide;      // NEW
    private TournamentParticipantResponse participant1;
    private TournamentParticipantResponse participant2;
    private TournamentParticipantResponse winner;
    private Integer participant1Score;
    private Integer participant2Score;
    private boolean isBye;
    private boolean isDraw;          // NEW: for round robin
    private Long nextMatchId;
    private Integer nextMatchSlot;
    private Long loserNextMatchId;   // NEW: for double elimination
    private Integer loserNextMatchSlot;  // NEW
}
```

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| Hardcoded single elimination | Strategy pattern per format | This phase | All format logic decoupled from service layer |
| BracketMatch without bracket_side | BracketMatch with bracketSide discriminator | This phase | Single entity serves all format types |
| Single BracketSvg renderer | Format-aware renderer routing | This phase | Frontend dynamically selects visualization per format |

## Open Questions

1. **Double elimination loser routing fold direction**
   - What we know: Losers must be placed to avoid rematches. Standard practice is to alternate fold direction.
   - What's unclear: Exact fold algorithm for arbitrary bracket sizes (not just powers of 2).
   - Recommendation: For v1, implement straightforward reverse-order placement. If rematches occur in edge cases, document as known limitation.

2. **Round robin draw recording in MatchDetailPanel**
   - What we know: Current panel requires selecting a winner. Round robin needs a "Draw" option.
   - What's unclear: Best UX for the draw button -- separate button vs. auto-detect when scores are equal.
   - Recommendation: Add a "Record as Draw" button in the panel when format supports draws. Alternatively, auto-detect draw when scores match and no winner selected on save.

3. **Format-seeding compatibility constraints**
   - What we know: D-11 says format choice may constrain seeding options.
   - What's unclear: Which combinations are invalid.
   - Recommendation: All seeding strategies work with all formats. Seeding determines participant ordering, which each format interprets differently. No constraints needed for v1.

## Project Constraints (from CLAUDE.md)

- **Database:** MariaDB with Flyway migrations (ddl-auto: validate)
- **Stack:** Spring Boot 3.5.x, Java 21, Vue 3 + Vite, TypeScript
- **Libraries:** MapStruct for DTO mapping, Lombok for boilerplate, PrimeVue unstyled + Tailwind CSS
- **Patterns:** Strategy Pattern with Spring DI factory, native fetch API clients, i18n keys in DB
- **Deployment:** Docker Compose with multi-stage builds
- **GSD Workflow:** Use GSD commands for all file changes

## Sources

### Primary (HIGH confidence)
- Existing codebase: `SeedingStrategyInterface.java`, `SeedingStrategyFactory.java` -- proven strategy pattern
- Existing codebase: `BracketGenerationService.java` -- single elimination logic to extract
- Existing codebase: `BracketMatch.java`, `BracketSvg.vue`, `MatchNode.vue` -- entity and rendering patterns
- [Wikipedia: Double-elimination tournament](https://en.wikipedia.org/wiki/Double-elimination_tournament) -- bracket structure, match counts, grand final rules
- [Wikipedia: Round-robin tournament](https://en.wikipedia.org/wiki/Round-robin_tournament) -- circle method algorithm, scheduling theory

### Secondary (MEDIUM confidence)
- [Medium: Rotation Algorithm for Round Robin](https://medium.com/coinmonks/sports-scheduling-simplified-the-power-of-the-rotation-algorithm-in-round-robin-tournament-eedfbd3fee8e) -- implementation details for circle method
- [BracketsNinja: Double Elimination Guide](https://www.bracketsninja.com/types/double-elimination-bracket) -- practical bracket structure reference

### Tertiary (LOW confidence)
- Double elimination losers bracket fold algorithm -- based on standard tournament theory; exact implementation for non-power-of-2 sizes needs validation during development

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH - using existing project stack, no new libraries needed
- Architecture: HIGH - mirrors proven seeding strategy pattern already in codebase
- Format algorithms: HIGH for single elim/consolation/RR/KotH/Stepladder, MEDIUM for double elimination losers bracket routing
- Pitfalls: HIGH - identified from direct codebase analysis of hardcoded assumptions
- Frontend visualization: MEDIUM - SVG layout algorithms for new formats need iterative refinement

**Research date:** 2026-04-05
**Valid until:** 2026-05-05 (stable domain, no dependency on fast-moving libraries)
