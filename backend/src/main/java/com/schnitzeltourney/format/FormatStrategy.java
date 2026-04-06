package com.schnitzeltourney.format;

import com.schnitzeltourney.entity.*;

import java.util.List;

/**
 * Strategy Pattern interface for tournament formats.
 * Each implementation defines how matches are generated, winners advanced,
 * losers handled, completion detected, and placements calculated.
 */
public interface FormatStrategy {

    /**
     * Returns the TournamentFormat enum value this implementation handles.
     */
    TournamentFormat getType();

    /**
     * Generates all matches for the bracket. Returns matches in save order
     * (top-down for FK constraints). Does NOT persist matches.
     *
     * @param tournament          the tournament
     * @param seededParticipants  participants ordered by seed
     * @return list of BracketMatch objects in save order
     */
    List<BracketMatch> generateMatches(Tournament tournament,
                                       List<TournamentParticipant> seededParticipants);

    /**
     * Advances the winner of a completed match to the next match.
     * Returns modified matches that need to be persisted.
     *
     * @param match  the completed match
     * @param winner the match winner
     * @return list of modified matches to save (may be empty)
     */
    List<BracketMatch> advanceWinner(BracketMatch match, TournamentParticipant winner);

    /**
     * Handles the loser of a completed match (e.g., routes to losers bracket).
     * Default implementation does nothing (single elimination has no loser routing).
     *
     * @param match the completed match
     * @param loser the match loser
     */
    default void handleLoser(BracketMatch match, TournamentParticipant loser) {}

    /**
     * Checks whether all matches in the bracket are complete.
     *
     * @param matches all matches in the bracket
     * @return true if tournament is complete
     */
    boolean isComplete(List<BracketMatch> matches);

    /**
     * Calculates placement records for all participants.
     * Creates TournamentRecord objects but does NOT persist them.
     *
     * @param tournament the tournament
     * @param matches    all matches in the bracket
     * @return list of TournamentRecord objects
     */
    List<TournamentRecord> calculatePlacements(Tournament tournament,
                                                List<BracketMatch> matches);

    /**
     * Whether this format supports draw results (no winner).
     * Default is false (most elimination formats require a winner).
     */
    default boolean supportsDraw() { return false; }
}
