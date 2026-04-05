# Domain Pitfalls

**Domain:** Tournament bracket web application (single-elimination, Docker/MariaDB, multi-language, OOP strategies)
**Researched:** 2026-04-05

## Critical Pitfalls

Mistakes that cause rewrites or major issues.

### Pitfall 1: Bye Placement Gets Wrong When Participant Count Is Not a Power of 2

**What goes wrong:** The bracket generator works perfectly for 8 or 16 participants, then produces broken or unfair brackets for 5, 10, or 13 participants. Byes cluster on one side of the bracket, giving some players two free rounds while others fight from round one. Top seeds end up facing each other in early rounds instead of late rounds.

**Why it happens:** Developers test only with clean power-of-2 counts and treat byes as an afterthought. The bye placement algorithm is a genuinely hard combinatorial problem --- you must distribute N byes (where N = next_power_of_2 - participant_count) evenly across the bracket, awarded to top seeds, using the standard mirror/fold seeding pattern.

**Consequences:** Unfair brackets, participant complaints, and a generator that only works for specific counts. Reworking this after the bracket data model is set can require schema changes.

**Prevention:**
- Implement the standard mirror/fold seeding algorithm from the start (seed 1 top, seed 2 bottom, seeds 3-4 opposite halves, seeds 5-8 fill quarter positions, etc.)
- Byes must be placed against top seeds so that higher-seeded players advance without playing in round one
- Calculate byes as `next_power_of_2(n) - n` and distribute them evenly across bracket halves
- Test with every count from 3 to 17 participants --- not just 4, 8, 16

**Detection:** Test with 5, 6, 7, 9, 10, 11 participants. If the bracket looks lopsided or top seeds meet before the final rounds, the algorithm is wrong.

**Phase relevance:** Must be solved in the bracket generation phase. Retrofitting bye logic into an existing bracket model is painful.

**Confidence:** HIGH --- this is the single most documented failure point in bracket software.

### Pitfall 2: Bracket Data Model That Cannot Represent Advancement

**What goes wrong:** The database stores matches as flat rows (player_a, player_b, winner) but has no concept of "the winner of this match feeds into that match." Advancing a winner to the next round requires manual lookups, positional math, or fragile application logic. Deleting a bracket or changing a result cascades incorrectly.

**Why it happens:** Developers model matches without modeling the bracket tree structure. A single-elimination bracket is a binary tree --- each match has a "next match" that receives its winner. Without this relationship in the schema, the app must reconstruct the tree every time.

**Consequences:** Winner advancement bugs, inability to "undo" a result (because downstream matches already used the winner), and increasingly complex queries as the tournament progresses.

**Prevention:**
- Store a `next_match_id` foreign key on each match row, pointing to the match the winner advances to
- Store a `bracket_position` or `slot` (e.g., 1 = top slot, 2 = bottom slot of the next match) so the system knows which side of the next match the winner fills
- Build the bracket structure (all match rows with their `next_match_id` links) at generation time, before any results are recorded
- Treat result changes as cascading: if match 3's winner changes and that winner already played in match 7, match 7's result must be invalidated

**Detection:** Try to answer "who plays in match 5 of round 2?" purely from the database. If you need application logic to compute it, the model is incomplete.

**Phase relevance:** Must be addressed during database schema design, before any bracket logic is built.

**Confidence:** HIGH --- multiple forum discussions and schema design articles confirm this pattern.

### Pitfall 3: Docker Compose Race Condition on MariaDB Startup

**What goes wrong:** The application container starts before MariaDB finishes initializing its data directory. The app crashes on first connection attempt, or worse, silently fails and serves errors. The `depends_on` directive alone does NOT wait for MariaDB to be ready --- it only waits for the container to start.

**Why it happens:** MariaDB's first-run initialization (creating system tables, running init scripts from `/docker-entrypoint-initdb.d/`) can take 10-30 seconds. Docker Compose's `depends_on` only checks container state, not service readiness. Additionally, MariaDB's healthcheck can return success during initialization and then restart the server without `--skip-networking`, causing a brief window where the service appears healthy but drops connections.

**Consequences:** Intermittent startup failures, especially in CI/CD pipelines. Works "most of the time" on fast dev machines, fails unpredictably in production or on slow hardware.

**Prevention:**
- Use MariaDB's built-in `healthcheck.sh` script with the `--connect --innodb_initialized` flags
- Configure `depends_on` with `condition: service_healthy` in docker-compose.yml
- Set a generous `start_period` (30s+) in the healthcheck to allow for first-run initialization
- Never rely on bare `depends_on` without a health condition

```yaml
# Correct pattern
services:
  db:
    image: mariadb:11
    healthcheck:
      test: ["CMD", "healthcheck.sh", "--connect", "--innodb_initialized"]
      start_period: 30s
      interval: 10s
      timeout: 5s
      retries: 3
  app:
    depends_on:
      db:
        condition: service_healthy
```

**Detection:** Run `docker compose down -v && docker compose up` five times in a row. If the app fails to connect even once, you have a race condition.

**Phase relevance:** Must be configured in the initial Docker setup phase. Fixing later means debugging phantom startup failures.

**Confidence:** HIGH --- MariaDB official docs and Docker GitHub issues extensively document this.

### Pitfall 4: MariaDB Volume Misconfiguration Causes Data Loss

**What goes wrong:** Database data disappears after `docker compose down` or container recreation. All tournaments, users, and brackets are lost.

**Why it happens:** Three common causes:
1. Using an anonymous volume instead of a named volume (anonymous volumes can be garbage-collected)
2. Mapping to the wrong path inside the container (must be `/var/lib/mysql`)
3. Running `docker compose down -v` during development (the `-v` flag removes volumes)
4. Permission mismatches --- MariaDB runs as UID 999 internally; if the volume has incompatible permissions, the database silently falls back to a temporary directory

**Consequences:** Complete data loss. No recovery possible without backups.

**Prevention:**
- Always use a named volume in docker-compose.yml, not a bind mount for production data
- Never use `docker compose down -v` unless you intentionally want to destroy data
- Document the `-v` flag danger prominently in the project README or developer setup guide
- Add a seed/migration script so the database can be rebuilt from scratch when needed

```yaml
volumes:
  mariadb_data:  # Named volume - persists across down/up cycles

services:
  db:
    image: mariadb:11
    volumes:
      - mariadb_data:/var/lib/mysql
```

**Detection:** Run `docker compose down && docker compose up -d` and check if data persists. If it does not, the volume is misconfigured.

**Phase relevance:** Must be correct from the first Docker Compose file. Data loss during development is annoying; in any deployed environment, it is catastrophic.

**Confidence:** HIGH --- Docker and MariaDB official documentation both emphasize this.

## Moderate Pitfalls

### Pitfall 5: i18n Translation Key System Becomes Unmaintainable

**What goes wrong:** The translation key system starts clean but degrades into duplicated keys, orphaned keys (used in code but missing from the database), inconsistent naming conventions, and no way to tell which keys are actually used in the UI. Adding a new language requires hunting through code to find every string.

**Why it happens:** Without strict conventions, developers create keys ad-hoc. The database stores keys but there is no validation that all keys exist for all languages. German text is 30-40% longer than English, causing UI overflow that is only discovered when switching languages.

**Prevention:**
- Enforce a key naming convention from day one: `section.component.purpose` (e.g., `admin.tournament.create_button`)
- Build a validation check that reports missing translations per language --- run it in CI or as a dev tool
- Never concatenate translated strings --- use parameterized placeholders (`{playerName} wins!` not `translate("wins") + playerName`)
- Design UI with German-length text as the baseline, since German is consistently longer than English
- Store a `created_at` timestamp on translation keys to identify stale/orphaned entries

**Detection:** Switch the app to German. If any English strings remain visible, or if the layout breaks, the i18n system has gaps.

**Phase relevance:** The key convention and storage schema must be defined in the i18n setup phase. Retrofitting naming conventions across hundreds of keys is tedious busywork.

**Confidence:** MEDIUM --- based on multiple i18n best-practice guides from Shopify Engineering and Phrase.

### Pitfall 6: Strategy Pattern Over-Engineering or Under-Engineering

**What goes wrong:** Two failure modes:
1. **Over-engineering:** The strategy interface has too many methods, abstract base classes inherit from other abstract classes, and adding a new strategy requires implementing 15 methods when it only needs 2. The "Random" strategy carries dead weight from the "Streak-based" strategy's interface.
2. **Under-engineering:** Strategies are implemented as `if/else` branches in a single function. Adding a fourth strategy means modifying existing code and risking regressions in the other three.

**Why it happens:** Developers either anticipate too many future strategies and build an overly generic framework, or they underestimate the differences between strategies and try to share too much code.

**Prevention:**
- Keep the strategy interface minimal: one method like `assignBracketPositions(participants, bracketSize) -> seededBracket`
- Each strategy receives the same input (list of participants with their metadata) and returns the same output (ordered/seeded participant list)
- Let strategies fetch their own additional data (e.g., StreakStrategy queries win/loss history internally) rather than bloating the interface with every possible input
- Use a strategy registry/factory pattern so new strategies are added by registration, not by modifying switch statements

**Detection:** Can you add a new "Alphabetical" strategy by creating one new class and registering it, without touching any existing code? If not, the pattern is wrong.

**Phase relevance:** Define the strategy interface during the bracket generation phase. Changing the interface later means modifying all existing strategies.

**Confidence:** MEDIUM --- standard OOP design guidance, applied to this specific domain.

### Pitfall 7: Streak-Based Strategy Without Historical Data Bootstrapping

**What goes wrong:** The streak-based assignment strategy requires win/loss history across tournaments, but when the system is new, there is no history. The strategy either crashes (division by zero, empty query results) or produces random-equivalent output because every player has zero history.

**Why it happens:** The strategy is designed for the steady-state case (lots of historical data) but not for the cold-start case (new system, new players, first tournament).

**Consequences:** The streak strategy is effectively broken until enough tournaments have been played, and the first users who try it get confused results.

**Prevention:**
- Define explicit fallback behavior: if a player has fewer than N tournament results, treat them as "unranked" and place them via the random strategy
- Allow manual skill/rating overrides that the streak strategy can use as seed data
- Document that streak-based seeding improves with more tournament history
- Handle edge cases: all players have equal streaks, only one player has history, player has only losses

**Detection:** Create a fresh database, add 8 new players with zero history, and run the streak strategy. If it crashes or produces clearly wrong output, the cold-start case is unhandled.

**Phase relevance:** Must be addressed when implementing the streak strategy, but the records/history schema must support it from the start.

**Confidence:** MEDIUM --- logical inference from the project requirements; not specific to external sources.

### Pitfall 8: Result Cascade When Editing a Completed Match

**What goes wrong:** An admin changes the winner of a match that has already advanced a player to the next round. The downstream match now has the wrong player, or worse, has recorded a result for a player who should not have been there. The bracket enters an inconsistent state.

**Why it happens:** Match results are treated as independent records rather than nodes in a dependency tree. There is no validation that changing a result invalidates all downstream matches.

**Prevention:**
- When a match result is changed, automatically invalidate (clear) all downstream match results that depended on the original winner
- Require admin confirmation before cascading ("Changing this result will reset matches X, Y, Z. Continue?")
- Store the bracket as a tree structure (see Pitfall 2) so traversing downstream matches is a simple tree walk
- Consider making completed matches immutable, with a separate "override" action that explicitly handles cascading

**Detection:** Complete a 4-player bracket fully. Then change the winner of the first match. Does the final show the correct updated bracket, or is it inconsistent?

**Phase relevance:** Must be addressed in the bracket management phase, alongside the winner selection feature.

**Confidence:** HIGH --- inherent to any bracket system that allows editing results.

## Minor Pitfalls

### Pitfall 9: Authentication Scaffolding That Blocks Future Activation

**What goes wrong:** The auth scaffolding is built as purely cosmetic (a login form that does nothing) with no actual session/token infrastructure. When auth enforcement is needed later, it requires a full rewrite of the request pipeline because there are no middleware hooks, no session storage, and no concept of "current user."

**Prevention:**
- Build real session/token infrastructure that works but is not enforced (all requests pass through auth middleware that always succeeds in v1)
- Store a "current user" concept in the request context even if it defaults to a system user
- Design API endpoints with permission checks that currently always return true
- This way, enforcement is a configuration change, not an architecture change

**Detection:** Can you flip a single flag or environment variable to enable auth enforcement? If not, the scaffolding is too shallow.

**Phase relevance:** Must be designed in the initial API/backend setup phase.

**Confidence:** MEDIUM --- standard architectural advice for deferred auth.

### Pitfall 10: Searchable Dropdown Performance with Images

**What goes wrong:** The participant assignment dropdown loads all users with their profile images on every keystroke. With 50+ users, the UI becomes sluggish. Base64-encoded images in API responses bloat payload sizes.

**Prevention:**
- Serve images as URL references, not inline base64
- Implement server-side search with debounced input (300ms delay before API call)
- Paginate or limit results to top 10-20 matches
- Use thumbnail-sized images in dropdowns, not full-resolution uploads

**Detection:** Add 100 users with profile images. Open the participant dropdown and type quickly. If the UI stutters, the implementation needs optimization.

**Phase relevance:** Address during the tournament participant assignment UI phase.

**Confidence:** LOW --- general frontend performance advice, not bracket-specific.

### Pitfall 11: Schema Migrations Not Managed From Day One

**What goes wrong:** The database schema is modified by manually editing SQL files or running ad-hoc ALTER TABLE statements. After a few iterations, nobody knows what the current schema should be, and deploying to a fresh environment produces a different schema than development.

**Prevention:**
- Use a migration tool from the very first table creation (Flyway, Liquibase, or even numbered SQL files executed in order)
- Store migrations in version control alongside the application code
- The Docker entrypoint should run pending migrations on startup
- Never modify a migration that has already been applied --- create a new one

**Detection:** Can you run `docker compose down -v && docker compose up` and get a fully working database with the correct schema? If not, migrations are broken.

**Phase relevance:** Must be established in the initial database setup phase.

**Confidence:** HIGH --- universally applicable to any database-backed application.

## Phase-Specific Warnings

| Phase Topic | Likely Pitfall | Mitigation |
|-------------|---------------|------------|
| Docker/Infrastructure Setup | Race condition on MariaDB startup (P3), Volume data loss (P4) | Healthcheck with `--connect --innodb_initialized`, named volumes |
| Database Schema Design | Flat match model without tree structure (P2), No migrations (P11) | `next_match_id` FK pattern, migration tool from day one |
| i18n System | Unmaintainable key system (P5), German text overflow | Strict naming convention, design for longest language first |
| Bracket Generation | Bye placement for non-power-of-2 counts (P1) | Mirror/fold seeding, test counts 3-17 |
| Strategy Pattern (OOP) | Over/under-engineering the interface (P6), Streak cold start (P7) | Minimal interface, explicit fallback for no-history case |
| Bracket Management | Result cascade on edit (P8) | Tree walk invalidation, admin confirmation |
| Auth Scaffolding | Scaffolding too shallow to activate later (P9) | Real middleware that defaults to pass-through |
| UI - Participant Assignment | Dropdown performance with images (P10) | URL refs, server-side search, debounce |

## Sources

- [MariaDB Docker healthcheck documentation](https://mariadb.com/docs/server/server-management/automated-mariadb-deployment-and-administration/docker-and-mariadb/using-healthcheck-sh/)
- [MariaDB Docker Official Image FAQ](https://mariadb.com/docs/server/server-management/automated-mariadb-deployment-and-administration/docker-and-mariadb/docker-official-image-frequently-asked-questions)
- [Docker Compose MariaDB healthcheck patterns](https://kuttler.eu/code/docker-compose-mariadb-mysql-healthcheck/)
- [MariaDB Docker persistence issues (GitHub #447)](https://github.com/MariaDB/mariadb-docker/issues/447)
- [Docker Compose volume removal issue (GitHub #9535)](https://github.com/docker/compose/issues/9535)
- [Tournament seeding placement algorithms (clux.dev)](https://clux.dev/post/2011-03-20-tournament-seeding-placement/)
- [Bracket seeding science (BracketsNinja)](https://www.bracketsninja.com/blog/the-science-behind-effective-bracket-seeding)
- [How byes work in tournaments (PrintYourBrackets)](https://www.printyourbrackets.com/how-byes-work-in-a-tournament.html)
- [Single-elimination bracket guide (BracketsNinja)](https://www.bracketsninja.com/types/single-elimination-bracket)
- [i18n best practices for front-end (Shopify Engineering)](https://shopify.engineering/internationalization-i18n-best-practices-front-end-developers)
- [10 common i18n mistakes (ShipGlobal)](https://www.shipglobal.dev/en/guides/common-i18n-mistakes)
- [10 common localization pitfalls (Phrase)](https://phrase.com/blog/posts/10-common-mistakes-in-software-localization/)
- [Strategy design pattern (Refactoring Guru)](https://refactoring.guru/design-patterns/strategy)
- [Tournament database schema (Laracasts discussion)](https://laracasts.com/discuss/channels/tips/database-design-for-tournament)
- [Sports tournament data model (Datensen)](https://www.datensen.com/blog/data-model/designing-a-sports-tournament-data-model/)
