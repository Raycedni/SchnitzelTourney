package com.schnitzeltourney.seeding;

import com.schnitzeltourney.entity.SeedingStrategy;
import com.schnitzeltourney.entity.Tournament;
import com.schnitzeltourney.entity.TournamentParticipant;

import java.util.List;

/**
 * Strategy Pattern interface for tournament seeding.
 * Each implementation assigns seedPosition (1-based) to participants
 * and returns them ordered by seed.
 */
public interface SeedingStrategyInterface {

    /**
     * Returns the SeedingStrategy enum value this implementation handles.
     */
    SeedingStrategy getType();

    /**
     * Seeds the participants for a tournament. Assigns seedPosition (1-based)
     * to each participant and returns them ordered by seed position.
     *
     * @param participants the list of participants to seed
     * @param tournament   the tournament context (for accessing skills, etc.)
     * @return participants ordered by seed position with seedPosition set
     */
    List<TournamentParticipant> seed(List<TournamentParticipant> participants, Tournament tournament);
}
