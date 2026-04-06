package com.schnitzeltourney.format;

import com.schnitzeltourney.entity.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

/**
 * Single-elimination tournament format. Extracted from BracketGenerationService.
 * Participants are eliminated after one loss. The last remaining participant wins.
 */
@Component
public class SingleEliminationFormat implements FormatStrategy {

    @Override
    public TournamentFormat getType() {
        return TournamentFormat.SINGLE_ELIMINATION;
    }

    @Override
    public List<BracketMatch> generateMatches(Tournament tournament,
                                               List<TournamentParticipant> seededParticipants) {
        int n = seededParticipants.size();
        int bracketSize = calculateBracketSize(n);
        int totalRounds = (int) (Math.log(bracketSize) / Math.log(2));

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
            match.setBracketSide(BracketSide.MAIN);

            TournamentParticipant p1 = matchup[0] <= n ? seededParticipants.get(matchup[0] - 1) : null;
            TournamentParticipant p2 = matchup[1] <= n ? seededParticipants.get(matchup[1] - 1) : null;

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
                parentMatch.setBracketSide(BracketSide.MAIN);

                previousRound.get(i).setNextMatch(parentMatch);
                previousRound.get(i).setNextMatchSlot(1);
                previousRound.get(i + 1).setNextMatch(parentMatch);
                previousRound.get(i + 1).setNextMatchSlot(2);

                currentRound.add(parentMatch);
            }
            allRounds.add(currentRound);
            previousRound = currentRound;
        }

        // Return in save order: top-down (final first) so FK references exist
        List<BracketMatch> allMatches = new ArrayList<>();
        for (int r = allRounds.size() - 1; r >= 0; r--) {
            allMatches.addAll(allRounds.get(r));
        }

        // Auto-resolve BYE matches: set winner and advance
        for (BracketMatch match : round1Matches) {
            if (match.getIsBye()) {
                TournamentParticipant byeWinner = match.getParticipant1() != null
                        ? match.getParticipant1() : match.getParticipant2();

                if (byeWinner != null) {
                    match.setWinner(byeWinner);
                    if (match.getNextMatch() != null) {
                        BracketMatch parent = match.getNextMatch();
                        if (match.getNextMatchSlot() == 1) {
                            parent.setParticipant1(byeWinner);
                        } else {
                            parent.setParticipant2(byeWinner);
                        }
                    }
                }
            }
        }

        return allMatches;
    }

    @Override
    public List<BracketMatch> advanceWinner(BracketMatch match, TournamentParticipant winner) {
        if (match.getNextMatch() != null) {
            BracketMatch nextMatch = match.getNextMatch();
            if (match.getNextMatchSlot() == 1) {
                nextMatch.setParticipant1(winner);
            } else {
                nextMatch.setParticipant2(winner);
            }
            return List.of(nextMatch);
        }
        return List.of();
    }

    @Override
    public boolean isComplete(List<BracketMatch> matches) {
        return matches.stream()
                .filter(m -> !m.getIsBye())
                .allMatch(m -> m.getWinner() != null);
    }

    @Override
    public List<TournamentRecord> calculatePlacements(Tournament tournament,
                                                       List<BracketMatch> matches) {
        int maxRound = matches.stream().mapToInt(BracketMatch::getRoundNumber).max().orElse(0);

        Map<Long, Integer> eliminationRound = new HashMap<>();
        Map<Long, Integer> winCounts = new HashMap<>();

        // Find the final match to determine winner
        BracketMatch finalMatch = matches.stream()
                .filter(m -> m.getRoundNumber() == maxRound)
                .findFirst()
                .orElseThrow();

        if (finalMatch.getWinner() != null) {
            Long winnerId = finalMatch.getWinner().getUser().getId();
            eliminationRound.put(winnerId, maxRound + 1);
        }

        // For each match, the loser is eliminated in that round
        for (BracketMatch match : matches) {
            if (match.getWinner() == null || match.getIsBye()) continue;

            TournamentParticipant loser = match.getWinner().getId().equals(match.getParticipant1().getId())
                    ? match.getParticipant2() : match.getParticipant1();

            Long loserUserId = loser.getUser().getId();
            Long winnerUserId = match.getWinner().getUser().getId();

            eliminationRound.putIfAbsent(loserUserId, match.getRoundNumber());
            winCounts.merge(winnerUserId, 1, Integer::sum);
        }

        // Sort participants by elimination round descending
        List<Map.Entry<Long, Integer>> sortedEntries = eliminationRound.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry::getKey))
                .toList();

        // Assign placements
        List<TournamentRecord> records = new ArrayList<>();
        int placement = 1;
        int i = 0;
        while (i < sortedEntries.size()) {
            int currentRound = sortedEntries.get(i).getValue();
            int startPlacement = placement;

            while (i < sortedEntries.size() && sortedEntries.get(i).getValue() == currentRound) {
                Long userId = sortedEntries.get(i).getKey();

                TournamentRecord record = new TournamentRecord();
                record.setTournament(tournament);
                record.setUser(findUserByIdInParticipants(tournament, userId));
                record.setPlacement(startPlacement);
                record.setWins(winCounts.getOrDefault(userId, 0));
                record.setLosses(currentRound > maxRound ? 0 : 1);

                records.add(record);
                i++;
                placement++;
            }
        }

        return records;
    }

    /**
     * Calculates the next power of 2 >= n (the bracket size).
     */
    int calculateBracketSize(int n) {
        if (n <= 1) return 2;
        if ((n & (n - 1)) == 0) return n;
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

        List<int[]> matchups = new ArrayList<>();
        for (int i = 0; i < positions.size(); i += 2) {
            matchups.add(new int[]{positions.get(i), positions.get(i + 1)});
        }
        return matchups;
    }

    private User findUserByIdInParticipants(Tournament tournament, Long userId) {
        return tournament.getParticipants().stream()
                .filter(p -> p.getUser().getId().equals(userId))
                .map(TournamentParticipant::getUser)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Participant user not found: " + userId));
    }
}
