package com.schnitzeltourney.service;

import com.schnitzeltourney.entity.BracketMatch;
import com.schnitzeltourney.entity.Tournament;
import com.schnitzeltourney.entity.TournamentParticipant;
import com.schnitzeltourney.repository.BracketMatchRepository;
import com.schnitzeltourney.seeding.SeedingStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BracketGenerationService {

    private final BracketMatchRepository bracketMatchRepository;
    private final SeedingStrategyFactory seedingStrategyFactory;

    /**
     * Generates a single-elimination bracket for the given tournament and participants.
     * Applies seeding strategy, creates match tree with BYE handling, and persists all matches.
     *
     * @param tournament   the tournament to generate a bracket for
     * @param participants the list of participants (minimum 2)
     * @return the list of all saved bracket matches
     */
    public List<BracketMatch> generateBracket(Tournament tournament, List<TournamentParticipant> participants) {
        if (participants.size() < 2) {
            throw new IllegalArgumentException("At least 2 participants are required to generate a bracket");
        }

        int n = participants.size();
        int bracketSize = calculateBracketSize(n);
        int totalRounds = (int) (Math.log(bracketSize) / Math.log(2));

        // Apply seeding strategy
        List<TournamentParticipant> seeded = seedingStrategyFactory
                .getStrategy(tournament.getSeedingStrategy())
                .seed(participants, tournament);

        // Generate standard bracket matchup positions using recursive halving
        List<int[]> matchups = generateMatchups(bracketSize);

        // Create round 1 matches
        List<BracketMatch> round1Matches = new ArrayList<>();
        for (int i = 0; i < matchups.size(); i++) {
            int[] matchup = matchups.get(i);
            BracketMatch match = new BracketMatch();
            match.setTournament(tournament);
            match.setRoundNumber(1);
            match.setMatchPosition(i);

            // Seed positions are 1-based; matchup values are 1-based seed positions
            TournamentParticipant p1 = matchup[0] <= n ? seeded.get(matchup[0] - 1) : null;
            TournamentParticipant p2 = matchup[1] <= n ? seeded.get(matchup[1] - 1) : null;

            match.setParticipant1(p1);
            match.setParticipant2(p2);
            match.setIsBye(p1 == null || p2 == null);

            round1Matches.add(match);
        }

        // Build higher rounds bottom-up
        List<List<BracketMatch>> allRounds = new ArrayList<>();
        allRounds.add(round1Matches);

        List<BracketMatch> previousRound = round1Matches;
        for (int round = 2; round <= totalRounds; round++) {
            List<BracketMatch> currentRound = new ArrayList<>();
            for (int i = 0; i < previousRound.size(); i += 2) {
                BracketMatch parentMatch = new BracketMatch();
                parentMatch.setTournament(tournament);
                parentMatch.setRoundNumber(round);
                parentMatch.setMatchPosition(i / 2);
                parentMatch.setIsBye(false);

                // Set nextMatch references and slots
                previousRound.get(i).setNextMatch(parentMatch);
                previousRound.get(i).setNextMatchSlot(1);
                previousRound.get(i + 1).setNextMatch(parentMatch);
                previousRound.get(i + 1).setNextMatchSlot(2);

                currentRound.add(parentMatch);
            }
            allRounds.add(currentRound);
            previousRound = currentRound;
        }

        // Save top-down (final first) so FK references exist before children reference them
        List<BracketMatch> allMatches = new ArrayList<>();
        for (int r = allRounds.size() - 1; r >= 0; r--) {
            allMatches.addAll(allRounds.get(r));
        }
        bracketMatchRepository.saveAll(allMatches);

        // Now auto-resolve BYE matches in round 1
        for (BracketMatch match : round1Matches) {
            if (match.getIsBye()) {
                TournamentParticipant byeWinner = match.getParticipant1() != null
                        ? match.getParticipant1() : match.getParticipant2();

                if (byeWinner != null) {
                    match.setWinner(byeWinner);

                    // Advance winner to parent match
                    if (match.getNextMatch() != null) {
                        BracketMatch parent = match.getNextMatch();
                        if (match.getNextMatchSlot() == 1) {
                            parent.setParticipant1(byeWinner);
                        } else {
                            parent.setParticipant2(byeWinner);
                        }
                        bracketMatchRepository.save(parent);
                    }
                    bracketMatchRepository.save(match);
                }
            }
        }

        // Return all matches ordered by round and position
        return bracketMatchRepository.findByTournamentIdOrderByRoundNumberAscMatchPositionAsc(tournament.getId());
    }

    /**
     * Calculates the next power of 2 >= n (the bracket size).
     */
    int calculateBracketSize(int n) {
        if (n <= 1) return 2;
        if ((n & (n - 1)) == 0) return n; // already a power of 2
        return Integer.highestOneBit(n - 1) << 1;
    }

    /**
     * Generates standard bracket matchup pairs using the recursive halving algorithm.
     * Returns a list of seed position pairs (1-based).
     */
    List<int[]> generateMatchups(int bracketSize) {
        List<Integer> positions = new ArrayList<>();
        positions.add(1);
        positions.add(2);

        while (positions.size() < bracketSize) {
            int sum = positions.size() * 2 + 1;
            List<Integer> newPositions = new ArrayList<>();
            for (int seed : positions) {
                newPositions.add(seed);
                newPositions.add(sum - seed);
            }
            positions = newPositions;
        }

        // Convert to pairs
        List<int[]> matchups = new ArrayList<>();
        for (int i = 0; i < positions.size(); i += 2) {
            matchups.add(new int[]{positions.get(i), positions.get(i + 1)});
        }
        return matchups;
    }
}
