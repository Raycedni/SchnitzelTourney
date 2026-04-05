package com.schnitzeltourney.repository;

import com.schnitzeltourney.entity.BracketMatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BracketMatchRepository extends JpaRepository<BracketMatch, Long> {

    List<BracketMatch> findByTournamentIdOrderByRoundNumberAscMatchPositionAsc(Long tournamentId);

    void deleteByTournamentId(Long tournamentId);

    long countByTournamentId(Long tournamentId);

    Optional<BracketMatch> findByTournamentIdAndNextMatchIsNull(Long tournamentId);
}
