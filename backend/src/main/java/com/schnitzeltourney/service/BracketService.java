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

import java.util.List;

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
        return response;
    }
}
