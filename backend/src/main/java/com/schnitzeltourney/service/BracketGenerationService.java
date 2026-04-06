package com.schnitzeltourney.service;

import com.schnitzeltourney.entity.BracketMatch;
import com.schnitzeltourney.entity.Tournament;
import com.schnitzeltourney.entity.TournamentParticipant;
import com.schnitzeltourney.format.FormatStrategy;
import com.schnitzeltourney.format.FormatStrategyFactory;
import com.schnitzeltourney.repository.BracketMatchRepository;
import com.schnitzeltourney.seeding.SeedingStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BracketGenerationService {

    private final BracketMatchRepository bracketMatchRepository;
    private final SeedingStrategyFactory seedingStrategyFactory;
    private final FormatStrategyFactory formatStrategyFactory;

    /**
     * Generates a bracket for the given tournament and participants.
     * Delegates to the appropriate FormatStrategy based on the tournament's format.
     *
     * @param tournament   the tournament to generate a bracket for
     * @param participants the list of participants (minimum 2)
     * @return the list of all saved bracket matches
     */
    public List<BracketMatch> generateBracket(Tournament tournament, List<TournamentParticipant> participants) {
        if (participants.size() < 2) {
            throw new IllegalArgumentException("At least 2 participants are required to generate a bracket");
        }

        // Apply seeding strategy
        List<TournamentParticipant> seeded = seedingStrategyFactory
                .getStrategy(tournament.getSeedingStrategy())
                .seed(participants, tournament);

        // Resolve format strategy and generate matches
        FormatStrategy formatStrategy = formatStrategyFactory.getStrategy(tournament.getFormat());
        List<BracketMatch> matches = formatStrategy.generateMatches(tournament, seeded);

        // Persist all matches
        bracketMatchRepository.saveAll(matches);

        // Return all matches ordered by round and position
        return bracketMatchRepository.findByTournamentIdOrderByRoundNumberAscMatchPositionAsc(tournament.getId());
    }
}
