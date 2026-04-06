package com.schnitzeltourney.format;

import com.schnitzeltourney.entity.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

/**
 * Consolation bracket format. Standard single-elimination plus a consolation match
 * for the two semi-final losers to determine 3rd place.
 * Minimum 4 participants required.
 */
@Component
public class ConsolationFormat implements FormatStrategy {

    private final SingleEliminationFormat singleElim = new SingleEliminationFormat();

    @Override
    public TournamentFormat getType() {
        return TournamentFormat.CONSOLATION;
    }

    @Override
    public List<BracketMatch> generateMatches(Tournament tournament,
                                               List<TournamentParticipant> seededParticipants) {
        int n = seededParticipants.size();
        if (n < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Consolation format requires at least 4 participants");
        }

        // Generate standard single-elim bracket
        List<BracketMatch> singleElimMatches = singleElim.generateMatches(tournament, seededParticipants);

        int bracketSize = singleElim.calculateBracketSize(n);
        int totalRounds = (int) (Math.log(bracketSize) / Math.log(2));

        // Find semi-final matches (round = totalRounds - 1)
        List<BracketMatch> semiFinals = singleElimMatches.stream()
                .filter(m -> m.getRoundNumber() == totalRounds - 1)
                .sorted(Comparator.comparingInt(BracketMatch::getMatchPosition))
                .toList();

        if (semiFinals.size() != 2) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Expected 2 semi-final matches, found " + semiFinals.size());
        }

        // Create consolation match
        BracketMatch consolationMatch = new BracketMatch();
        consolationMatch.setTournament(tournament);
        consolationMatch.setRoundNumber(totalRounds);
        consolationMatch.setMatchPosition(1);
        consolationMatch.setIsBye(false);
        consolationMatch.setBracketSide(BracketSide.CONSOLATION);
        // No nextMatch -- consolation match is terminal

        // Set loserNextMatch on semi-finals to route losers to consolation
        semiFinals.get(0).setLoserNextMatch(consolationMatch);
        semiFinals.get(0).setLoserNextMatchSlot(1);
        semiFinals.get(1).setLoserNextMatch(consolationMatch);
        semiFinals.get(1).setLoserNextMatchSlot(2);

        // Set bracketSide to MAIN for all single-elim matches
        for (BracketMatch m : singleElimMatches) {
            m.setBracketSide(BracketSide.MAIN);
        }

        // Return in save order: consolation match first (referenced by semi-finals), then standard bracket
        List<BracketMatch> allMatches = new ArrayList<>();
        allMatches.add(consolationMatch);
        allMatches.addAll(singleElimMatches);
        return allMatches;
    }

    @Override
    public List<BracketMatch> advanceWinner(BracketMatch match, TournamentParticipant winner) {
        // Same as single elimination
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
    public void handleLoser(BracketMatch match, TournamentParticipant loser) {
        if (match.getLoserNextMatch() != null) {
            BracketMatch consolation = match.getLoserNextMatch();
            if (match.getLoserNextMatchSlot() == 1) {
                consolation.setParticipant1(loser);
            } else {
                consolation.setParticipant2(loser);
            }
        }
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

        // Find the final match (MAIN side, highest round, position 0)
        BracketMatch finalMatch = matches.stream()
                .filter(m -> m.getBracketSide() == BracketSide.MAIN && m.getRoundNumber() == maxRound)
                .findFirst()
                .orElseThrow();

        // Find the consolation match
        BracketMatch consolationMatch = matches.stream()
                .filter(m -> m.getBracketSide() == BracketSide.CONSOLATION)
                .findFirst()
                .orElseThrow();

        Map<Long, Integer> placementMap = new LinkedHashMap<>();
        Map<Long, Integer> winCounts = new HashMap<>();

        // Count wins across all matches
        for (BracketMatch match : matches) {
            if (match.getWinner() != null && !match.getIsBye()) {
                Long winnerUserId = match.getWinner().getUser().getId();
                winCounts.merge(winnerUserId, 1, Integer::sum);
            }
        }

        // 1st: winner of final
        if (finalMatch.getWinner() != null) {
            placementMap.put(finalMatch.getWinner().getUser().getId(), 1);
        }

        // 2nd: loser of final
        if (finalMatch.getWinner() != null && finalMatch.getParticipant1() != null && finalMatch.getParticipant2() != null) {
            TournamentParticipant finalLoser = finalMatch.getWinner().getId().equals(finalMatch.getParticipant1().getId())
                    ? finalMatch.getParticipant2() : finalMatch.getParticipant1();
            placementMap.put(finalLoser.getUser().getId(), 2);
        }

        // 3rd: winner of consolation
        if (consolationMatch.getWinner() != null) {
            placementMap.put(consolationMatch.getWinner().getUser().getId(), 3);
        }

        // 4th: loser of consolation
        if (consolationMatch.getWinner() != null && consolationMatch.getParticipant1() != null && consolationMatch.getParticipant2() != null) {
            TournamentParticipant consLoser = consolationMatch.getWinner().getId().equals(consolationMatch.getParticipant1().getId())
                    ? consolationMatch.getParticipant2() : consolationMatch.getParticipant1();
            placementMap.put(consLoser.getUser().getId(), 4);
        }

        // Remaining participants: ranked by elimination round (earlier round = worse placement)
        Map<Long, Integer> eliminationRound = new HashMap<>();
        for (BracketMatch match : matches) {
            if (match.getWinner() == null || match.getIsBye()) continue;
            if (match.getBracketSide() == BracketSide.CONSOLATION) continue;

            TournamentParticipant loser = match.getWinner().getId().equals(match.getParticipant1().getId())
                    ? match.getParticipant2() : match.getParticipant1();
            Long loserUserId = loser.getUser().getId();

            if (!placementMap.containsKey(loserUserId)) {
                eliminationRound.putIfAbsent(loserUserId, match.getRoundNumber());
            }
        }

        // Sort remaining by elimination round descending
        List<Map.Entry<Long, Integer>> remaining = eliminationRound.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry::getKey))
                .toList();

        int nextPlacement = 5;
        int idx = 0;
        while (idx < remaining.size()) {
            int currentRound = remaining.get(idx).getValue();
            int startPlacement = nextPlacement;
            while (idx < remaining.size() && remaining.get(idx).getValue() == currentRound) {
                placementMap.put(remaining.get(idx).getKey(), startPlacement);
                idx++;
                nextPlacement++;
            }
        }

        // Build records
        List<TournamentRecord> records = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : placementMap.entrySet()) {
            TournamentRecord record = new TournamentRecord();
            record.setTournament(tournament);
            record.setUser(findUserByIdInParticipants(tournament, entry.getKey()));
            record.setPlacement(entry.getValue());
            record.setWins(winCounts.getOrDefault(entry.getKey(), 0));
            record.setLosses(entry.getValue() == 1 ? 0 : 1);
            records.add(record);
        }

        return records;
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
