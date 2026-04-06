package com.schnitzeltourney.format;

import com.schnitzeltourney.entity.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

/**
 * Round robin format. Every participant plays every other participant exactly once.
 * Uses the circle/rotation algorithm for scheduling. Supports draws.
 * Rankings use 3 points for win, 1 for draw, 0 for loss.
 */
@Component
public class RoundRobinFormat implements FormatStrategy {

    @Override
    public TournamentFormat getType() {
        return TournamentFormat.ROUND_ROBIN;
    }

    @Override
    public boolean supportsDraw() {
        return true;
    }

    @Override
    public List<BracketMatch> generateMatches(Tournament tournament,
                                               List<TournamentParticipant> seededParticipants) {
        int n = seededParticipants.size();
        if (n < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "At least 2 participants required");
        }

        boolean isOdd = (n % 2 != 0);
        int effectiveN = isOdd ? n + 1 : n;

        // Build participant list for rotation (index 0 is fixed)
        // Use null for the BYE slot when odd number of participants
        List<TournamentParticipant> circle = new ArrayList<>();
        for (int i = 0; i < effectiveN; i++) {
            if (i < n) {
                circle.add(seededParticipants.get(i));
            } else {
                circle.add(null); // BYE/dummy
            }
        }

        List<BracketMatch> matches = new ArrayList<>();
        int totalRounds = effectiveN - 1;

        for (int round = 0; round < totalRounds; round++) {
            int matchPos = 0;

            for (int i = 0; i < effectiveN / 2; i++) {
                int home = i;
                int away = effectiveN - 1 - i;

                TournamentParticipant p1 = circle.get(home);
                TournamentParticipant p2 = circle.get(away);

                // Skip pairings involving the BYE (null participant)
                if (p1 == null || p2 == null) {
                    continue;
                }

                BracketMatch match = new BracketMatch();
                match.setTournament(tournament);
                match.setParticipant1(p1);
                match.setParticipant2(p2);
                match.setRoundNumber(round + 1);
                match.setMatchPosition(matchPos);
                match.setIsBye(false);
                match.setBracketSide(BracketSide.MAIN);
                // No advancement in round robin
                match.setNextMatch(null);

                matches.add(match);
                matchPos++;
            }

            // Rotate: fix index 0, rotate the rest clockwise
            TournamentParticipant last = circle.remove(circle.size() - 1);
            circle.add(1, last);
        }

        return matches;
    }

    @Override
    public List<BracketMatch> advanceWinner(BracketMatch match, TournamentParticipant winner) {
        // No advancement in round robin
        return List.of();
    }

    @Override
    public boolean isComplete(List<BracketMatch> matches) {
        return matches.stream()
                .filter(m -> !m.getIsBye())
                .allMatch(m -> {
                    // Complete if has winner OR is a draw (both scores set and equal, no winner)
                    if (m.getWinner() != null) return true;
                    return m.getParticipant1Score() != null
                            && m.getParticipant2Score() != null
                            && m.getParticipant1Score().equals(m.getParticipant2Score());
                });
    }

    @Override
    public List<TournamentRecord> calculatePlacements(Tournament tournament,
                                                       List<BracketMatch> matches) {
        // Gather all participant IDs
        Set<Long> participantUserIds = new LinkedHashSet<>();
        for (BracketMatch match : matches) {
            if (match.getParticipant1() != null) {
                participantUserIds.add(match.getParticipant1().getUser().getId());
            }
            if (match.getParticipant2() != null) {
                participantUserIds.add(match.getParticipant2().getUser().getId());
            }
        }

        // Calculate stats per participant
        Map<Long, int[]> stats = new HashMap<>(); // [wins, losses, draws, points, scoreDiff]
        for (Long userId : participantUserIds) {
            stats.put(userId, new int[5]);
        }

        // Head-to-head results for tiebreaking
        Map<String, Integer> headToHead = new HashMap<>(); // "userId1-userId2" -> 1 if userId1 won, -1 if lost, 0 if draw

        for (BracketMatch match : matches) {
            if (match.getIsBye()) continue;
            if (match.getParticipant1() == null || match.getParticipant2() == null) continue;

            Long p1UserId = match.getParticipant1().getUser().getId();
            Long p2UserId = match.getParticipant2().getUser().getId();
            int p1Score = match.getParticipant1Score() != null ? match.getParticipant1Score() : 0;
            int p2Score = match.getParticipant2Score() != null ? match.getParticipant2Score() : 0;

            int[] p1Stats = stats.get(p1UserId);
            int[] p2Stats = stats.get(p2UserId);

            if (p1Stats == null || p2Stats == null) continue;

            // Score differential
            p1Stats[4] += (p1Score - p2Score);
            p2Stats[4] += (p2Score - p1Score);

            if (match.getWinner() != null) {
                Long winnerId = match.getWinner().getUser().getId();
                if (winnerId.equals(p1UserId)) {
                    p1Stats[0]++; // wins
                    p1Stats[3] += 3; // points
                    p2Stats[1]++; // losses
                    headToHead.put(p1UserId + "-" + p2UserId, 1);
                    headToHead.put(p2UserId + "-" + p1UserId, -1);
                } else {
                    p2Stats[0]++; // wins
                    p2Stats[3] += 3; // points
                    p1Stats[1]++; // losses
                    headToHead.put(p2UserId + "-" + p1UserId, 1);
                    headToHead.put(p1UserId + "-" + p2UserId, -1);
                }
            } else {
                // Draw
                p1Stats[2]++; // draws
                p1Stats[3] += 1; // points
                p2Stats[2]++; // draws
                p2Stats[3] += 1; // points
                headToHead.put(p1UserId + "-" + p2UserId, 0);
                headToHead.put(p2UserId + "-" + p1UserId, 0);
            }
        }

        // Sort by: points desc, head-to-head, score differential desc
        List<Long> ranked = new ArrayList<>(participantUserIds);
        ranked.sort((a, b) -> {
            int[] aStats = stats.get(a);
            int[] bStats = stats.get(b);

            // Points descending
            int cmp = Integer.compare(bStats[3], aStats[3]);
            if (cmp != 0) return cmp;

            // Head-to-head
            Integer h2h = headToHead.get(a + "-" + b);
            if (h2h != null && h2h != 0) {
                return h2h < 0 ? 1 : -1; // if a lost to b, a ranks lower
            }

            // Score differential descending
            cmp = Integer.compare(bStats[4], aStats[4]);
            if (cmp != 0) return cmp;

            // Fallback: by ID
            return Long.compare(a, b);
        });

        // Build records
        List<TournamentRecord> records = new ArrayList<>();
        for (int i = 0; i < ranked.size(); i++) {
            Long userId = ranked.get(i);
            int[] userStats = stats.get(userId);

            TournamentRecord record = new TournamentRecord();
            record.setTournament(tournament);
            record.setUser(findUserByIdInParticipants(tournament, userId));
            record.setPlacement(i + 1);
            record.setWins(userStats[0]);
            record.setLosses(userStats[1]);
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
