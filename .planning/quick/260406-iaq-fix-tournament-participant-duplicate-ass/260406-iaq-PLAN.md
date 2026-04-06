---
phase: quick
plan: 260406-iaq
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/src/main/resources/db/migration/V18__unique_tournament_participant.sql
  - backend/src/main/java/com/schnitzeltourney/repository/TournamentParticipantRepository.java
  - backend/src/main/java/com/schnitzeltourney/service/TournamentParticipantService.java
  - backend/src/main/java/com/schnitzeltourney/service/BracketGenerationService.java
autonomous: true
must_haves:
  truths:
    - "Adding the same user to a tournament twice returns 409 CONFLICT"
    - "Database rejects duplicate (tournament_id, user_id) pairs"
    - "Bracket generation never produces self-matches even if legacy duplicates exist"
  artifacts:
    - path: "backend/src/main/resources/db/migration/V18__unique_tournament_participant.sql"
      provides: "Unique constraint on tournament_participant(tournament_id, user_id)"
      contains: "UNIQUE"
    - path: "backend/src/main/java/com/schnitzeltourney/repository/TournamentParticipantRepository.java"
      provides: "existsByTournamentIdAndUserId query method"
      contains: "existsByTournamentIdAndUserId"
    - path: "backend/src/main/java/com/schnitzeltourney/service/TournamentParticipantService.java"
      provides: "Duplicate check before save"
      contains: "existsByTournamentIdAndUserId"
    - path: "backend/src/main/java/com/schnitzeltourney/service/BracketGenerationService.java"
      provides: "Defensive dedup of participant list"
      contains: "distinct"
  key_links:
    - from: "TournamentParticipantService"
      to: "TournamentParticipantRepository"
      via: "existsByTournamentIdAndUserId call before save"
      pattern: "existsByTournamentIdAndUserId"
---

<objective>
Fix two related bugs: (1) duplicate participants can be added to a tournament because there is no unique constraint or service-level check, and (2) if duplicates exist, bracket generation can produce self-matches.

Purpose: Prevent data corruption and nonsensical brackets where a player faces themselves.
Output: Flyway migration with unique constraint, service-level duplicate guard returning 409, defensive dedup in bracket generation.
</objective>

<execution_context>
@$HOME/.claude/get-shit-done/workflows/execute-plan.md
@$HOME/.claude/get-shit-done/templates/summary.md
</execution_context>

<context>
@backend/src/main/java/com/schnitzeltourney/repository/TournamentParticipantRepository.java
@backend/src/main/java/com/schnitzeltourney/service/TournamentParticipantService.java
@backend/src/main/java/com/schnitzeltourney/service/BracketGenerationService.java
@backend/src/main/resources/db/migration/V5__create_tournament_tables.sql
</context>

<tasks>

<task type="auto">
  <name>Task 1: Add DB unique constraint and repository method</name>
  <files>
    backend/src/main/resources/db/migration/V18__unique_tournament_participant.sql,
    backend/src/main/java/com/schnitzeltourney/repository/TournamentParticipantRepository.java
  </files>
  <action>
    1. Create Flyway migration V18__unique_tournament_participant.sql:
       - First DELETE duplicates keeping only the row with the lowest id per (tournament_id, user_id) pair:
         DELETE tp1 FROM tournament_participant tp1
         INNER JOIN tournament_participant tp2
         ON tp1.tournament_id = tp2.tournament_id AND tp1.user_id = tp2.user_id AND tp1.id > tp2.id;
       - Then ADD CONSTRAINT: ALTER TABLE tournament_participant ADD CONSTRAINT uq_tournament_user UNIQUE (tournament_id, user_id);

    2. Add derived query method to TournamentParticipantRepository:
       boolean existsByTournamentIdAndUserId(Long tournamentId, Long userId);
       Spring Data JPA derives the query automatically from the method name.
  </action>
  <verify>
    <automated>cd /mnt/c/Users/Lukas/IdeaProjects/SchnitzelTourney && docker compose up -d db && cd backend && ./mvnw compile -q 2>&1 | tail -5</automated>
  </verify>
  <done>V18 migration exists with duplicate cleanup + unique constraint. Repository has existsByTournamentIdAndUserId method. Project compiles.</done>
</task>

<task type="auto">
  <name>Task 2: Add service-level duplicate guard and bracket dedup</name>
  <files>
    backend/src/main/java/com/schnitzeltourney/service/TournamentParticipantService.java,
    backend/src/main/java/com/schnitzeltourney/service/BracketGenerationService.java
  </files>
  <action>
    1. In TournamentParticipantService.addParticipant():
       - Before the existing save logic, add:
         if (tournamentParticipantRepository.existsByTournamentIdAndUserId(tournamentId, userId)) {
             throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already a participant in this tournament");
         }
       - Import org.springframework.web.server.ResponseStatusException and org.springframework.http.HttpStatus if not already imported.

    2. In BracketGenerationService, in the method that receives the participant list before passing to format strategies:
       - Add defensive deduplication by user ID before processing:
         Use Java streams: participants.stream().collect(Collectors.toMap(p -> p.getUser().getId(), p -> p, (first, second) -> first)).values()
         Convert back to a List and use that for seeding/bracket generation.
       - This guards against any legacy duplicates that existed before V18.
  </action>
  <verify>
    <automated>cd /mnt/c/Users/Lukas/IdeaProjects/SchnitzelTourney/backend && ./mvnw compile -q 2>&1 | tail -5</automated>
  </verify>
  <done>Adding a duplicate participant returns 409 CONFLICT. Bracket generation deduplicates participants by user ID before passing to format strategies. Both changes compile cleanly.</done>
</task>

</tasks>

<verification>
1. Project compiles: `cd backend && ./mvnw compile`
2. Manual test: Try adding same user to tournament twice via API -- second call returns 409
3. Bracket generation with existing data still works correctly
</verification>

<success_criteria>
- V18 migration removes existing duplicates and adds unique constraint
- Service rejects duplicate participant additions with 409
- Bracket generation defensively deduplicates before seeding
- All existing functionality unchanged for non-duplicate scenarios
</success_criteria>

<output>
After completion, create `.planning/quick/260406-iaq-fix-tournament-participant-duplicate-ass/260406-iaq-SUMMARY.md`
</output>
