package com.schnitzeltourney.repository;

import com.schnitzeltourney.entity.Tournament;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {

    List<Tournament> findByNameContainingIgnoreCase(String name);

    @EntityGraph(attributePaths = {"skills", "participants", "participants.user"})
    Optional<Tournament> findWithDetailsById(Long id);
}
