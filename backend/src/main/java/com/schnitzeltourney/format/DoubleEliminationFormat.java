package com.schnitzeltourney.format;

import com.schnitzeltourney.entity.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

/**
 * Double elimination format. Participants must lose twice to be eliminated.
 * Generates a Winners bracket, Losers bracket (alternating minor/major rounds),
 * and a Grand Final (with optional bracket reset).
 */
@Component
public class DoubleEliminationFormat implements FormatStrategy {

    private final SingleEliminationFormat singleElim = new SingleEliminationFormat();

    @Override
    public TournamentFormat getType() {
        return TournamentFormat.DOUBLE_ELIMINATION;
    }

    @Override
    public List<BracketMatch> generateMatches(Tournament tournament,
                                               List<TournamentParticipant> seededParticipants) {
        int n = seededParticipants.size();
        if (n < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "At least 2 participants required");
        }

        int bracketSize = singleElim.calculateBracketSize(n);
        int wRounds = (int) (Math.log(bracketSize) / Math.log(2));

        // --- 1. Winners Bracket ---
        List<BracketMatch> winnersMatches = singleElim.generateMatches(tournament, seededParticipants);
        for (BracketMatch m : winnersMatches) {
            m.setBracketSide(BracketSide.WINNERS);
        }

        // Organize winners matches by round for later referencing
        Map<Integer, List<BracketMatch>> winnersByRound = new TreeMap<>();
        for (BracketMatch m : winnersMatches) {
            winnersByRound.computeIfAbsent(m.getRoundNumber(), k -> new ArrayList<>()).add(m);
        }
        // Sort each round by match position
        for (List<BracketMatch> roundMatches : winnersByRound.values()) {
            roundMatches.sort(Comparator.comparingInt(BracketMatch::getMatchPosition));
        }

        // --- 2. Losers Bracket ---
        // Losers bracket has 2 * (wRounds - 1) rounds
        // Odd LB rounds (minor): LB survivors play each other
        // Even LB rounds (major): LB survivors face dropdowns from winners bracket
        List<BracketMatch> losersMatches = new ArrayList<>();
        int lbRound = 0;

        // Number of players dropping from winners round R: that round has bracketSize / 2^R matches
        // The losers bracket builds up from these dropdowns

        // Track current LB round survivors
        List<BracketMatch> currentLBMatches = null;

        for (int wRound = 1; wRound <= wRounds; wRound++) {
            List<BracketMatch> winnersRoundMatches = winnersByRound.getOrDefault(wRound, List.of());
            int dropdownCount = winnersRoundMatches.size();

            if (wRound == 1) {
                // First winners round losers create the initial LB major round
                lbRound++;
                List<BracketMatch> majorMatches = new ArrayList<>();

                // Reverse fold direction for round 1 to avoid rematches
                List<BracketMatch> reversed = new ArrayList<>(winnersRoundMatches);
                Collections.reverse(reversed);

                for (int i = 0; i < dropdownCount; i += 2) {
                    BracketMatch lbMatch = new BracketMatch();
                    lbMatch.setTournament(tournament);
                    lbMatch.setRoundNumber(lbRound);
                    lbMatch.setMatchPosition(i / 2);
                    lbMatch.setIsBye(false);
                    lbMatch.setBracketSide(BracketSide.LOSERS);
                    // Both participants come from WB losers, set via loserNextMatch
                    majorMatches.add(lbMatch);
                }

                // Set loserNextMatch on winners round 1 matches
                for (int i = 0; i < winnersRoundMatches.size(); i++) {
                    BracketMatch wMatch = winnersRoundMatches.get(i);
                    // Reverse fold: match i goes to LB match (dropdownCount/2 - 1 - i/2) or similar
                    int lbIdx = i / 2;
                    int slot = (i % 2 == 0) ? 1 : 2;
                    // Apply reverse fold for first round
                    int foldedIdx = majorMatches.size() - 1 - lbIdx;
                    wMatch.setLoserNextMatch(majorMatches.get(foldedIdx));
                    wMatch.setLoserNextMatchSlot(slot);
                }

                losersMatches.addAll(majorMatches);
                currentLBMatches = majorMatches;
            } else {
                // Minor round: LB survivors play each other (halve the bracket)
                if (currentLBMatches != null && currentLBMatches.size() > 1) {
                    lbRound++;
                    List<BracketMatch> minorMatches = new ArrayList<>();

                    for (int i = 0; i < currentLBMatches.size(); i += 2) {
                        BracketMatch lbMatch = new BracketMatch();
                        lbMatch.setTournament(tournament);
                        lbMatch.setRoundNumber(lbRound);
                        lbMatch.setMatchPosition(i / 2);
                        lbMatch.setIsBye(false);
                        lbMatch.setBracketSide(BracketSide.LOSERS);

                        currentLBMatches.get(i).setNextMatch(lbMatch);
                        currentLBMatches.get(i).setNextMatchSlot(1);
                        if (i + 1 < currentLBMatches.size()) {
                            currentLBMatches.get(i + 1).setNextMatch(lbMatch);
                            currentLBMatches.get(i + 1).setNextMatchSlot(2);
                        }

                        minorMatches.add(lbMatch);
                    }

                    losersMatches.addAll(minorMatches);
                    currentLBMatches = minorMatches;
                }

                // Major round: LB survivors face dropdowns from this winners round
                if (dropdownCount > 0 && currentLBMatches != null) {
                    lbRound++;
                    List<BracketMatch> majorMatches = new ArrayList<>();

                    int numMajorMatches = currentLBMatches.size();
                    for (int i = 0; i < numMajorMatches; i++) {
                        BracketMatch lbMatch = new BracketMatch();
                        lbMatch.setTournament(tournament);
                        lbMatch.setRoundNumber(lbRound);
                        lbMatch.setMatchPosition(i);
                        lbMatch.setIsBye(false);
                        lbMatch.setBracketSide(BracketSide.LOSERS);

                        // LB survivor goes to slot 1
                        currentLBMatches.get(i).setNextMatch(lbMatch);
                        currentLBMatches.get(i).setNextMatchSlot(1);

                        majorMatches.add(lbMatch);
                    }

                    // Set loserNextMatch on winners round matches for dropdown
                    // Alternate fold direction for each major round to avoid rematches
                    boolean reverseFold = (wRound % 2 == 0);
                    for (int i = 0; i < winnersRoundMatches.size() && i < majorMatches.size(); i++) {
                        BracketMatch wMatch = winnersRoundMatches.get(i);
                        int targetIdx = reverseFold ? (majorMatches.size() - 1 - i) : i;
                        wMatch.setLoserNextMatch(majorMatches.get(targetIdx));
                        wMatch.setLoserNextMatchSlot(2); // dropdown fills slot 2
                    }

                    losersMatches.addAll(majorMatches);
                    currentLBMatches = majorMatches;
                }
            }
        }

        // If there's more than 1 LB match remaining, do final minor rounds to get to LB final
        while (currentLBMatches != null && currentLBMatches.size() > 1) {
            lbRound++;
            List<BracketMatch> minorMatches = new ArrayList<>();
            for (int i = 0; i < currentLBMatches.size(); i += 2) {
                BracketMatch lbMatch = new BracketMatch();
                lbMatch.setTournament(tournament);
                lbMatch.setRoundNumber(lbRound);
                lbMatch.setMatchPosition(i / 2);
                lbMatch.setIsBye(false);
                lbMatch.setBracketSide(BracketSide.LOSERS);

                currentLBMatches.get(i).setNextMatch(lbMatch);
                currentLBMatches.get(i).setNextMatchSlot(1);
                if (i + 1 < currentLBMatches.size()) {
                    currentLBMatches.get(i + 1).setNextMatch(lbMatch);
                    currentLBMatches.get(i + 1).setNextMatchSlot(2);
                }

                minorMatches.add(lbMatch);
            }
            losersMatches.addAll(minorMatches);
            currentLBMatches = minorMatches;
        }

        // --- 3. Grand Final ---
        int grandFinalRound = lbRound + 1;
        BracketMatch grandFinal = new BracketMatch();
        grandFinal.setTournament(tournament);
        grandFinal.setRoundNumber(grandFinalRound);
        grandFinal.setMatchPosition(0);
        grandFinal.setIsBye(false);
        grandFinal.setBracketSide(BracketSide.GRAND_FINAL);

        // Winners bracket final -> grand final participant1
        BracketMatch winnersFinal = winnersByRound.get(wRounds).get(0);
        winnersFinal.setNextMatch(grandFinal);
        winnersFinal.setNextMatchSlot(1);

        // Losers bracket final -> grand final participant2
        if (currentLBMatches != null && !currentLBMatches.isEmpty()) {
            BracketMatch losersFinal = currentLBMatches.get(0);
            losersFinal.setNextMatch(grandFinal);
            losersFinal.setNextMatchSlot(2);
        }

        // --- 4. Optional Reset Match ---
        BracketMatch resetMatch = null;
        if (Boolean.TRUE.equals(tournament.getBracketResetEnabled())) {
            resetMatch = new BracketMatch();
            resetMatch.setTournament(tournament);
            resetMatch.setRoundNumber(grandFinalRound + 1);
            resetMatch.setMatchPosition(0);
            resetMatch.setIsBye(false);
            resetMatch.setBracketSide(BracketSide.GRAND_FINAL);

            grandFinal.setNextMatch(resetMatch);
            grandFinal.setNextMatchSlot(1); // will be handled at result time
        }

        // --- 5. Assemble in FK-safe save order ---
        List<BracketMatch> allMatches = new ArrayList<>();

        // Reset match first (if exists, referenced by grand final)
        if (resetMatch != null) {
            allMatches.add(resetMatch);
        }

        // Grand final next (referenced by winners/losers finals)
        allMatches.add(grandFinal);

        // Losers bracket in reverse order (later rounds first)
        List<BracketMatch> losersReversed = new ArrayList<>(losersMatches);
        Collections.reverse(losersReversed);
        allMatches.addAll(losersReversed);

        // Winners bracket (already in top-down save order from SingleEliminationFormat)
        allMatches.addAll(winnersMatches);

        // Auto-resolve BYE matches in losers bracket
        autoResolveByes(allMatches);

        return allMatches;
    }

    @Override
    public List<BracketMatch> advanceWinner(BracketMatch match, TournamentParticipant winner) {
        List<BracketMatch> modified = new ArrayList<>();

        if (match.getNextMatch() != null) {
            BracketMatch nextMatch = match.getNextMatch();

            if (nextMatch.getBracketSide() == BracketSide.GRAND_FINAL) {
                // Winners bracket final winner -> grand final participant1
                if (match.getBracketSide() == BracketSide.WINNERS) {
                    nextMatch.setParticipant1(winner);
                }
                // Losers bracket final winner -> grand final participant2
                else if (match.getBracketSide() == BracketSide.LOSERS) {
                    nextMatch.setParticipant2(winner);
                }
                // Grand final -> reset match (both slots handled at result recording time)
                else if (match.getBracketSide() == BracketSide.GRAND_FINAL) {
                    if (match.getNextMatchSlot() == 1) {
                        nextMatch.setParticipant1(winner);
                    } else {
                        nextMatch.setParticipant2(winner);
                    }
                }
            } else {
                // Standard advancement within brackets
                if (match.getNextMatchSlot() == 1) {
                    nextMatch.setParticipant1(winner);
                } else {
                    nextMatch.setParticipant2(winner);
                }
            }
            modified.add(nextMatch);
        }

        return modified;
    }

    @Override
    public void handleLoser(BracketMatch match, TournamentParticipant loser) {
        // Only winners bracket matches route losers to losers bracket
        if (match.getBracketSide() == BracketSide.WINNERS && match.getLoserNextMatch() != null) {
            BracketMatch lbMatch = match.getLoserNextMatch();
            if (match.getLoserNextMatchSlot() == 1) {
                lbMatch.setParticipant1(loser);
            } else {
                lbMatch.setParticipant2(loser);
            }
        }
        // Losers bracket losers are simply eliminated (no further routing)
    }

    @Override
    public boolean isComplete(List<BracketMatch> matches) {
        // Find all non-BYE matches
        List<BracketMatch> nonByeMatches = matches.stream()
                .filter(m -> !m.getIsBye())
                .toList();

        // Find grand final matches
        List<BracketMatch> grandFinalMatches = nonByeMatches.stream()
                .filter(m -> m.getBracketSide() == BracketSide.GRAND_FINAL)
                .sorted(Comparator.comparingInt(BracketMatch::getRoundNumber))
                .toList();

        if (grandFinalMatches.isEmpty()) {
            return nonByeMatches.stream().allMatch(m -> m.getWinner() != null);
        }

        // Check all non-grand-final matches are complete
        boolean regularComplete = nonByeMatches.stream()
                .filter(m -> m.getBracketSide() != BracketSide.GRAND_FINAL)
                .allMatch(m -> m.getWinner() != null);

        if (!regularComplete) return false;

        BracketMatch firstGrandFinal = grandFinalMatches.get(0);
        if (firstGrandFinal.getWinner() == null) return false;

        // If there's a reset match
        if (grandFinalMatches.size() > 1) {
            BracketMatch resetMatch = grandFinalMatches.get(1);
            // Reset is needed if losers bracket champion (participant2) won the first grand final
            if (firstGrandFinal.getWinner() != null && firstGrandFinal.getParticipant2() != null
                    && firstGrandFinal.getWinner().getId().equals(firstGrandFinal.getParticipant2().getId())) {
                // LB champion won -- reset match must be played
                return resetMatch.getWinner() != null;
            }
            // WB champion won -- reset not needed, tournament is complete
            return true;
        }

        return true;
    }

    @Override
    public List<TournamentRecord> calculatePlacements(Tournament tournament,
                                                       List<BracketMatch> matches) {
        Map<Long, Integer> placementMap = new LinkedHashMap<>();
        Map<Long, Integer> winCounts = new HashMap<>();
        Map<Long, Integer> lossCounts = new HashMap<>();

        // Count wins and losses
        for (BracketMatch match : matches) {
            if (match.getWinner() == null || match.getIsBye()) continue;

            Long winnerId = match.getWinner().getUser().getId();
            winCounts.merge(winnerId, 1, Integer::sum);

            if (match.getParticipant1() != null && match.getParticipant2() != null) {
                TournamentParticipant loser = match.getWinner().getId().equals(match.getParticipant1().getId())
                        ? match.getParticipant2() : match.getParticipant1();
                lossCounts.merge(loser.getUser().getId(), 1, Integer::sum);
            }
        }

        // Find grand final matches
        List<BracketMatch> grandFinals = matches.stream()
                .filter(m -> m.getBracketSide() == BracketSide.GRAND_FINAL)
                .sorted(Comparator.comparingInt(BracketMatch::getRoundNumber))
                .toList();

        // Determine 1st and 2nd from grand final (or reset)
        BracketMatch decidingMatch = grandFinals.isEmpty() ? null : grandFinals.get(0);
        if (grandFinals.size() > 1) {
            BracketMatch resetMatch = grandFinals.get(1);
            if (resetMatch.getWinner() != null) {
                decidingMatch = resetMatch;
            }
        }

        if (decidingMatch != null && decidingMatch.getWinner() != null) {
            placementMap.put(decidingMatch.getWinner().getUser().getId(), 1);
            if (decidingMatch.getParticipant1() != null && decidingMatch.getParticipant2() != null) {
                TournamentParticipant finalist = decidingMatch.getWinner().getId()
                        .equals(decidingMatch.getParticipant1().getId())
                        ? decidingMatch.getParticipant2() : decidingMatch.getParticipant1();
                placementMap.put(finalist.getUser().getId(), 2);
            }
        }

        // Remaining: sorted by elimination order (round eliminated, with LB rounds interleaved)
        // Players eliminated later get better placement
        Map<Long, Integer> eliminationRound = new HashMap<>();
        for (BracketMatch match : matches) {
            if (match.getWinner() == null || match.getIsBye()) continue;
            if (match.getBracketSide() == BracketSide.GRAND_FINAL) continue;

            TournamentParticipant loser = match.getWinner().getId().equals(match.getParticipant1().getId())
                    ? match.getParticipant2() : match.getParticipant1();
            if (loser == null) continue;
            Long loserUserId = loser.getUser().getId();

            if (!placementMap.containsKey(loserUserId)) {
                // Use a composite score: LB elimination > WB elimination for same round number
                int score = match.getRoundNumber() * 10;
                if (match.getBracketSide() == BracketSide.LOSERS) {
                    score += 5; // LB rounds happen after WB rounds of same logical phase
                }
                eliminationRound.merge(loserUserId, score, Math::max);
            }
        }

        // Sort remaining by elimination score descending (later = better placement)
        List<Map.Entry<Long, Integer>> sorted = eliminationRound.entrySet().stream()
                .filter(e -> !placementMap.containsKey(e.getKey()))
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry::getKey))
                .toList();

        int nextPlacement = 3;
        int idx = 0;
        while (idx < sorted.size()) {
            int currentScore = sorted.get(idx).getValue();
            int startPlacement = nextPlacement;
            while (idx < sorted.size() && sorted.get(idx).getValue() == currentScore) {
                placementMap.put(sorted.get(idx).getKey(), startPlacement);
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
            record.setLosses(lossCounts.getOrDefault(entry.getKey(), 0));
            records.add(record);
        }

        return records;
    }

    /**
     * Auto-resolve BYE matches: if only one participant is set, they win automatically
     * and advance.
     */
    private void autoResolveByes(List<BracketMatch> matches) {
        for (BracketMatch match : matches) {
            if (match.getIsBye() && match.getWinner() == null) {
                TournamentParticipant byeWinner = match.getParticipant1() != null
                        ? match.getParticipant1() : match.getParticipant2();

                if (byeWinner != null) {
                    match.setWinner(byeWinner);
                    if (match.getNextMatch() != null) {
                        BracketMatch next = match.getNextMatch();
                        if (match.getNextMatchSlot() == 1) {
                            next.setParticipant1(byeWinner);
                        } else {
                            next.setParticipant2(byeWinner);
                        }
                    }
                }
            }
        }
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
