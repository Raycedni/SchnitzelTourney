package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.BracketMatchResponse;
import com.schnitzeltourney.dto.BracketResponse;
import com.schnitzeltourney.dto.MatchResultRequest;
import com.schnitzeltourney.entity.*;
import com.schnitzeltourney.format.FormatStrategy;
import com.schnitzeltourney.format.FormatStrategyFactory;
import com.schnitzeltourney.mapper.BracketMatchMapper;
import com.schnitzeltourney.repository.BracketMatchRepository;
import com.schnitzeltourney.repository.TournamentRecordRepository;
import com.schnitzeltourney.repository.TournamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.schnitzeltourney.dto.StandingsEntry;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BracketService {

    private final TournamentRepository tournamentRepository;
    private final BracketMatchRepository bracketMatchRepository;
    private final TournamentRecordRepository tournamentRecordRepository;
    private final BracketGenerationService bracketGenerationService;
    private final BracketMatchMapper bracketMatchMapper;
    private final FormatStrategyFactory formatStrategyFactory;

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

        return buildBracketResponse(tournament, matches);
    }

    /**
     * Retrieves the current bracket for a tournament.
     */
    public BracketResponse getBracket(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        List<BracketMatch> matches = bracketMatchRepository
                .findByTournamentIdOrderByRoundNumberAscMatchPositionAsc(tournamentId);

        if (matches.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No bracket found for this tournament");
        }

        return buildBracketResponse(tournament, matches);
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
     * Supports draws for formats that allow them (winnerId may be null).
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

        Tournament tournament = match.getTournament();
        FormatStrategy formatStrategy = formatStrategyFactory.getStrategy(tournament.getFormat());

        Long winnerId = request.getWinnerId();

        if (winnerId == null) {
            // Draw scenario
            if (!formatStrategy.supportsDraw()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "This tournament format does not support draws");
            }
            if (request.getParticipant1Score() == null || request.getParticipant2Score() == null
                    || !request.getParticipant1Score().equals(request.getParticipant2Score())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Draw requires both scores to be set and equal");
            }

            match.setParticipant1Score(request.getParticipant1Score());
            match.setParticipant2Score(request.getParticipant2Score());
            // No winner, no advancement
        } else {
            // Winner scenario
            if (!winnerId.equals(match.getParticipant1().getId()) &&
                    !winnerId.equals(match.getParticipant2().getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Winner must be one of the match participants");
            }

            TournamentParticipant winner = winnerId.equals(match.getParticipant1().getId())
                    ? match.getParticipant1() : match.getParticipant2();
            TournamentParticipant loser = winnerId.equals(match.getParticipant1().getId())
                    ? match.getParticipant2() : match.getParticipant1();

            match.setWinner(winner);
            match.setParticipant1Score(request.getParticipant1Score());
            match.setParticipant2Score(request.getParticipant2Score());

            // Delegate advancement to format strategy
            List<BracketMatch> advancedMatches = formatStrategy.advanceWinner(match, winner);
            for (BracketMatch m : advancedMatches) {
                bracketMatchRepository.save(m);
            }

            // Handle loser routing (e.g., to losers bracket)
            formatStrategy.handleLoser(match, loser);

            // Check auto-complete on final match
            if (match.getNextMatch() == null) {
                if (tournament.getCompletionMode() == CompletionMode.AUTO_COMPLETE) {
                    completeTournament(tournamentId);
                }
            }
        }

        bracketMatchRepository.save(match);
        return bracketMatchMapper.toResponse(match);
    }

    /**
     * Completes a tournament: validates all matches are resolved, generates records,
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

        FormatStrategy formatStrategy = formatStrategyFactory.getStrategy(tournament.getFormat());

        if (!formatStrategy.isComplete(matches)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "All matches must be resolved before completing the tournament");
        }

        // Generate placement records via format strategy
        List<TournamentRecord> records = formatStrategy.calculatePlacements(tournament, matches);
        tournamentRecordRepository.saveAll(records);

        tournament.setStatus(TournamentStatus.COMPLETE);
        tournamentRepository.save(tournament);
    }

    private BracketResponse buildBracketResponse(Tournament tournament, List<BracketMatch> matches) {
        int totalRounds = matches.stream()
                .mapToInt(BracketMatch::getRoundNumber)
                .max()
                .orElse(0);

        BracketResponse response = new BracketResponse();
        response.setTournamentId(tournament.getId());
        response.setTotalRounds(totalRounds);
        response.setFormat(tournament.getFormat().name());
        response.setMatches(bracketMatchMapper.toResponseList(matches));

        // Populate standings for round robin format
        if (tournament.getFormat() == TournamentFormat.ROUND_ROBIN) {
            response.setStandings(calculateStandings(matches, tournament));
        }

        return response;
    }

    /**
     * Calculates round robin standings from match results.
     * Points: 3 per win, 1 per draw, 0 per loss.
     * Ranking: points desc, head-to-head, score differential desc.
     */
    private List<StandingsEntry> calculateStandings(List<BracketMatch> matches, Tournament tournament) {
        // Gather all participant user IDs
        Set<Long> participantUserIds = new LinkedHashSet<>();
        Map<Long, TournamentParticipant> participantMap = new HashMap<>();
        for (BracketMatch match : matches) {
            if (match.getParticipant1() != null) {
                Long uid = match.getParticipant1().getUser().getId();
                participantUserIds.add(uid);
                participantMap.put(uid, match.getParticipant1());
            }
            if (match.getParticipant2() != null) {
                Long uid = match.getParticipant2().getUser().getId();
                participantUserIds.add(uid);
                participantMap.put(uid, match.getParticipant2());
            }
        }

        // Stats: [wins, losses, draws, points, scoreDiff]
        Map<Long, int[]> stats = new HashMap<>();
        for (Long uid : participantUserIds) {
            stats.put(uid, new int[5]);
        }

        Map<String, Integer> headToHead = new HashMap<>();

        for (BracketMatch match : matches) {
            if (match.getIsBye() || match.getParticipant1() == null || match.getParticipant2() == null) continue;

            Long p1Id = match.getParticipant1().getUser().getId();
            Long p2Id = match.getParticipant2().getUser().getId();
            int p1Score = match.getParticipant1Score() != null ? match.getParticipant1Score() : 0;
            int p2Score = match.getParticipant2Score() != null ? match.getParticipant2Score() : 0;

            int[] p1Stats = stats.get(p1Id);
            int[] p2Stats = stats.get(p2Id);
            if (p1Stats == null || p2Stats == null) continue;

            p1Stats[4] += (p1Score - p2Score);
            p2Stats[4] += (p2Score - p1Score);

            if (match.getWinner() != null) {
                Long winnerId = match.getWinner().getUser().getId();
                if (winnerId.equals(p1Id)) {
                    p1Stats[0]++; p1Stats[3] += 3;
                    p2Stats[1]++;
                    headToHead.put(p1Id + "-" + p2Id, 1);
                    headToHead.put(p2Id + "-" + p1Id, -1);
                } else {
                    p2Stats[0]++; p2Stats[3] += 3;
                    p1Stats[1]++;
                    headToHead.put(p2Id + "-" + p1Id, 1);
                    headToHead.put(p1Id + "-" + p2Id, -1);
                }
            } else if (match.getParticipant1Score() != null && match.getParticipant2Score() != null
                    && match.getParticipant1Score().equals(match.getParticipant2Score())) {
                p1Stats[2]++; p1Stats[3] += 1;
                p2Stats[2]++; p2Stats[3] += 1;
                headToHead.put(p1Id + "-" + p2Id, 0);
                headToHead.put(p2Id + "-" + p1Id, 0);
            }
        }

        // Sort
        List<Long> ranked = new ArrayList<>(participantUserIds);
        ranked.sort((a, b) -> {
            int[] aS = stats.get(a);
            int[] bS = stats.get(b);
            int cmp = Integer.compare(bS[3], aS[3]);
            if (cmp != 0) return cmp;
            Integer h2h = headToHead.get(a + "-" + b);
            if (h2h != null && h2h != 0) return h2h < 0 ? 1 : -1;
            cmp = Integer.compare(bS[4], aS[4]);
            if (cmp != 0) return cmp;
            return Long.compare(a, b);
        });

        // Build entries
        List<StandingsEntry> entries = new ArrayList<>();
        for (int i = 0; i < ranked.size(); i++) {
            Long uid = ranked.get(i);
            int[] s = stats.get(uid);
            TournamentParticipant tp = participantMap.get(uid);

            StandingsEntry entry = new StandingsEntry();
            entry.setParticipantId(tp.getId());
            entry.setUserName(tp.getUser().getName());
            entry.setUserPictureUrl(tp.getUser().getPicturePath());
            entry.setWins(s[0]);
            entry.setLosses(s[1]);
            entry.setDraws(s[2]);
            entry.setPoints(s[3]);
            entry.setScoreDifferential(s[4]);
            entry.setRank(i + 1);
            entries.add(entry);
        }

        return entries;
    }
}
