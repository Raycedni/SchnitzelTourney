package com.schnitzeltourney.format;

import com.schnitzeltourney.entity.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

/**
 * Stepladder format. Lowest seeds play first and the winner climbs up
 * to face the next higher seed. The top seed waits until the final match.
 */
@Component
public class StepladderFormat implements FormatStrategy {

    @Override
    public TournamentFormat getType() {
        return TournamentFormat.STEPLADDER;
    }

    @Override
    public List<BracketMatch> generateMatches(Tournament tournament,
                                               List<TournamentParticipant> seededParticipants) {
        int n = seededParticipants.size();
        if (n < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "At least 2 participants required");
        }

        // N-1 matches in a linear chain, bottom-up
        List<BracketMatch> matches = new ArrayList<>();

        // Match 1: seed N-1 vs seed N (lowest two)
        BracketMatch firstMatch = new BracketMatch();
        firstMatch.setTournament(tournament);
        firstMatch.setParticipant1(seededParticipants.get(n - 2)); // seed N-1
        firstMatch.setParticipant2(seededParticipants.get(n - 1)); // seed N
        firstMatch.setRoundNumber(1);
        firstMatch.setMatchPosition(0);
        firstMatch.setIsBye(false);
        firstMatch.setBracketSide(BracketSide.MAIN);
        matches.add(firstMatch);

        // Remaining matches: winner of previous vs next higher seed
        BracketMatch previousMatch = firstMatch;
        for (int i = 2; i < n; i++) {
            BracketMatch match = new BracketMatch();
            match.setTournament(tournament);
            match.setParticipant1(null); // filled by winner of previous match
            match.setParticipant2(seededParticipants.get(n - i - 1)); // next higher seed
            match.setRoundNumber(i);
            match.setMatchPosition(0);
            match.setIsBye(false);
            match.setBracketSide(BracketSide.MAIN);

            // Link previous match to this one
            previousMatch.setNextMatch(match);
            previousMatch.setNextMatchSlot(1); // winner climbs to slot 1

            matches.add(match);
            previousMatch = match;
        }

        // Return in reverse order for FK save order (last match first)
        List<BracketMatch> saveOrder = new ArrayList<>(matches);
        Collections.reverse(saveOrder);
        return saveOrder;
    }

    @Override
    public List<BracketMatch> advanceWinner(BracketMatch match, TournamentParticipant winner) {
        if (match.getNextMatch() != null) {
            BracketMatch nextMatch = match.getNextMatch();
            nextMatch.setParticipant1(winner); // climber slot
            return List.of(nextMatch);
        }
        return List.of();
    }

    @Override
    public boolean isComplete(List<BracketMatch> matches) {
        return matches.stream().allMatch(m -> m.getWinner() != null);
    }

    @Override
    public List<TournamentRecord> calculatePlacements(Tournament tournament,
                                                       List<BracketMatch> matches) {
        int totalMatches = matches.size();

        // Sort matches by round number
        List<BracketMatch> sortedMatches = matches.stream()
                .sorted(Comparator.comparingInt(BracketMatch::getRoundNumber))
                .toList();

        Map<Long, Integer> placementMap = new LinkedHashMap<>();
        Map<Long, Integer> winCounts = new HashMap<>();

        // Count wins
        for (BracketMatch match : sortedMatches) {
            if (match.getWinner() != null) {
                winCounts.merge(match.getWinner().getUser().getId(), 1, Integer::sum);
            }
        }

        // Final match winner = 1st
        BracketMatch finalMatch = sortedMatches.get(sortedMatches.size() - 1);
        if (finalMatch.getWinner() != null) {
            placementMap.put(finalMatch.getWinner().getUser().getId(), 1);
        }

        // Each loser's placement = number of matches remaining at time of loss + 1
        // For match in round R, matches remaining = totalMatches - R, so placement = totalMatches - R + 2
        for (int i = sortedMatches.size() - 1; i >= 0; i--) {
            BracketMatch match = sortedMatches.get(i);
            if (match.getWinner() == null) continue;

            TournamentParticipant loser = match.getWinner().getId().equals(match.getParticipant1().getId())
                    ? match.getParticipant2() : match.getParticipant1();
            Long loserUserId = loser.getUser().getId();

            if (!placementMap.containsKey(loserUserId)) {
                int placement = totalMatches - match.getRoundNumber() + 2;
                placementMap.put(loserUserId, placement);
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
