package com.schnitzeltourney.repository;

import com.schnitzeltourney.entity.TournamentSkillWeight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TournamentSkillWeightRepository extends JpaRepository<TournamentSkillWeight, Long> {

    List<TournamentSkillWeight> findByTournamentId(Long tournamentId);

    void deleteByTournamentId(Long tournamentId);
}
