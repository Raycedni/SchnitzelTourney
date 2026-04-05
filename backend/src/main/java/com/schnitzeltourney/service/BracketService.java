package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.BracketMatchResponse;
import com.schnitzeltourney.dto.BracketResponse;
import com.schnitzeltourney.dto.MatchResultRequest;
import com.schnitzeltourney.entity.*;
import com.schnitzeltourney.mapper.BracketMatchMapper;
import com.schnitzeltourney.repository.BracketMatchRepository;
import com.schnitzeltourney.repository.TournamentRecordRepository;
import com.schnitzeltourney.repository.TournamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BracketService {

    private final TournamentRepository tournamentRepository;
    private final BracketMatchRepository bracketMatchRepository;
    private final TournamentRecordRepository tournamentRecordRepository;
    private final BracketGenerationService bracketGenerationService;
    private final BracketMatchMapper bracketMatchMapper;

    /**
     * Generates a bracket for the tournament with the configured seeding strategy.
     * Transitions tournament from DRAFT to ACTIVE.
     */
    @Transactional
    public BracketResponse generateBracket(Long tournamentId) {
        Tournament tournament = tournamentRepository.findWithDetailsById(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        if (tournament.getStatus() != TournamentStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Bracket can only be generated for tournaments in DRAFT status");
        }

        List<TournamentParticipant> participants = tournament.getParticipants();
        if (participants.size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "At least 2 participants are required to generate a bracket");
        }

        List<BracketMatch> matches = bracketGenerationService.generateBracket(tournament, participants);

        tournament.setStatus(TournamentStatus.ACTIVE);
        tournamentRepository.save(tournament);

        return buildBracketResponse(tournamentId, matches);
    }

    /**
     * Retrieves the current bracket for a tournament.
     */
    public BracketResponse getBracket(Long tournamentId) {
        List<BracketMatch> matches = bracketMatchRepository
                .findByTournamentIdOrderByRoundNumberAscMatchPositionAsc(tournamentId);

        if (matches.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No bracket found for this tournament");
        }

        return buildBracketResponse(tournamentId, matches);
    }

    /**
     * Deletes the bracket for a tournament and reverts status to DRAFT.
     */
    @Transactional
    public void deleteBracket(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        if (tournament.getStatus() != TournamentStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Can only delete bracket for tournaments in ACTIVE status");
        }

        if (tournamentRecordRepository.existsByTournamentId(tournamentId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot delete bracket for a completed tournament with records");
        }

        bracketMatchRepository.deleteByTournamentId(tournamentId);

        tournament.setStatus(TournamentStatus.DRAFT);
        tournamentRepository.save(tournament);
    }

    /**
     * Records a match result, sets the winner, and auto-advances to the next match.
     * If this is the final match and AUTO_COMPLETE is set, completes the tournament.
     */
    @Transactional
    public BracketMatchResponse recordMatchResult(Long tournamentId, Long matchId, MatchResultRequest request) {
        BracketMatch match = bracketMatchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));

        if (!match.getTournament().getId().equals(tournamentId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Match does not belong to this tournament");
        }

        if (match.getParticipant1() == null || match.getParticipant2() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot record result for a match with pending participants");
        }

        // Validate winner is one of the participants
        Long winnerId = request.getWinnerId();
        if (!winnerId.equals(match.getParticipant1().getId()) &&
                !winnerId.equals(match.getParticipant2().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Winner must be one of the match participants");
        }

        TournamentParticipant winner = winnerId.equals(match.getParticipant1().getId())
                ? match.getParticipant1() : match.getParticipant2();

        match.setWinner(winner);
        match.setParticipant1Score(request.getParticipant1Score());
        match.setParticipant2Score(request.getParticipant2Score());

        // Advance winner to next match
        if (match.getNextMatch() != null) {
            BracketMatch nextMatch = match.getNextMatch();
            if (match.getNextMatchSlot() == 1) {
                nextMatch.setParticipant1(winner);
            } else {
                nextMatch.setParticipant2(winner);
            }
            bracketMatchRepository.save(nextMatch);
        } else {
            // This is the final match -- check auto-complete
            Tournament tournament = match.getTournament();
            if (tournament.getCompletionMode() == CompletionMode.AUTO_COMPLETE) {
                completeTournament(tournamentId);
            }
        }

        bracketMatchRepository.save(match);
        return bracketMatchMapper.toResponse(match);
    }

    /**
     * Completes a tournament: validates all matches have winners, generates records,
     * and sets tournament status to COMPLETE.
     */
    @Transactional
    public void completeTournament(Long tournamentId) {
        Tournament tournament = tournamentRepository.findWithDetailsById(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        if (tournament.getStatus() != TournamentStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only active tournaments can be completed");
        }

        List<BracketMatch> matches = bracketMatchRepository
                .findByTournamentIdOrderByRoundNumberAscMatchPositionAsc(tournamentId);

        // Validate all non-BYE matches have winners
        boolean allResolved = matches.stream()
                .filter(m -> !m.getIsBye())
                .allMatch(m -> m.getWinner() != null);

        if (!allResolved) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "All matches must have a winner before completing the tournament");
        }

        // Generate placement records
        List<TournamentRecord> records = calculatePlacements(tournament, matches);
        tournamentRecordRepository.saveAll(records);

        tournament.setStatus(TournamentStatus.COMPLETE);
        tournamentRepository.save(tournament);
    }

    /**
     * Calculates placements for all participants based on the round they were eliminated.
     * Final winner gets placement 1, final loser gets 2, semi-final losers get 3, etc.
     */
    private List<TournamentRecord> calculatePlacements(Tournament tournament, List<BracketMatch> matches) {
        // Group matches by round
        int maxRound = matches.stream().mapToInt(BracketMatch::getRoundNumber).max().orElse(0);

        // Track each participant's elimination round and win count
        Map<Long, Integer> eliminationRound = new HashMap<>();
        Map<Long, Integer> winCounts = new HashMap<>();

        // Find the final match to determine winner
        BracketMatch finalMatch = matches.stream()
                .filter(m -> m.getRoundNumber() == maxRound)
                .findFirst()
                .orElseThrow();

        // The final match winner is never eliminated
        if (finalMatch.getWinner() != null) {
            // Track the tournament winner's userId
            Long winnerId = finalMatch.getWinner().getUser().getId();
            eliminationRound.put(winnerId, maxRound + 1); // Never eliminated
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

        // Sort participants by elimination round descending (later = better placement)
        List<Map.Entry<Long, Integer>> sortedEntries = eliminationRound.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry::getKey))
                .toList();

        // Assign placements: participants eliminated in the same round share a placement base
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
                record.setLosses(currentRound > maxRound ? 0 : 1); // Winner has 0 losses

                records.add(record);
                i++;
                placement++;
            }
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

    private BracketResponse buildBracketResponse(Long tournamentId, List<BracketMatch> matches) {
        int totalRounds = matches.stream()
                .mapToInt(BracketMatch::getRoundNumber)
                .max()
                .orElse(0);

        BracketResponse response = new BracketResponse();
        response.setTournamentId(tournamentId);
        response.setTotalRounds(totalRounds);
        response.setMatches(bracketMatchMapper.toResponseList(matches));
        return response;
    }
}
