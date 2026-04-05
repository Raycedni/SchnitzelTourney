package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.LeaderboardEntry;
import com.schnitzeltourney.dto.TournamentRecordResponse;
import com.schnitzeltourney.mapper.TournamentRecordMapper;
import com.schnitzeltourney.repository.TournamentRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final TournamentRecordRepository tournamentRecordRepository;
    private final TournamentRecordMapper tournamentRecordMapper;

    /**
     * Returns the leaderboard with aggregated stats per user.
     */
    public List<LeaderboardEntry> getLeaderboard() {
        return tournamentRecordRepository.findLeaderboard();
    }

    /**
     * Returns all tournament records for a specific user.
     */
    public List<TournamentRecordResponse> getUserRecords(Long userId) {
        return tournamentRecordMapper.toResponseList(
                tournamentRecordRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    /**
     * Returns all tournament records for a specific tournament.
     */
    public List<TournamentRecordResponse> getTournamentRecords(Long tournamentId) {
        return tournamentRecordMapper.toResponseList(
                tournamentRecordRepository.findByTournamentId(tournamentId));
    }
}
