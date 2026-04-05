package com.schnitzeltourney.repository;

import com.schnitzeltourney.dto.LeaderboardEntry;
import com.schnitzeltourney.entity.TournamentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TournamentRecordRepository extends JpaRepository<TournamentRecord, Long> {

    List<TournamentRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<TournamentRecord> findByTournamentId(Long tournamentId);

    boolean existsByTournamentId(Long tournamentId);

    @Query("""
        SELECT new com.schnitzeltourney.dto.LeaderboardEntry(
            r.user.id,
            r.user.name,
            r.user.picturePath,
            SUM(r.wins),
            SUM(r.losses),
            COUNT(r),
            CASE WHEN (SUM(r.wins) + SUM(r.losses)) > 0
                THEN CAST(SUM(r.wins) AS double) / (SUM(r.wins) + SUM(r.losses)) * 100.0
                ELSE 0.0
            END
        )
        FROM TournamentRecord r
        GROUP BY r.user.id, r.user.name, r.user.picturePath
        ORDER BY SUM(r.wins) DESC
    """)
    List<LeaderboardEntry> findLeaderboard();
}
