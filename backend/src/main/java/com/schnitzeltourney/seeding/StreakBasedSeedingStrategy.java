package com.schnitzeltourney.seeding;

import com.schnitzeltourney.entity.*;
import com.schnitzeltourney.repository.TournamentRecordRepository;
import com.schnitzeltourney.repository.UserSkillProficiencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StreakBasedSeedingStrategy implements SeedingStrategyInterface {

    private final TournamentRecordRepository tournamentRecordRepository;
    private final UserSkillProficiencyRepository userSkillProficiencyRepository;

    @Override
    public SeedingStrategy getType() {
        return SeedingStrategy.STREAK_BASED;
    }

    @Override
    public List<TournamentParticipant> seed(List<TournamentParticipant> participants, Tournament tournament) {
        List<Long> skillIds = tournament.getSkills().stream()
                .map(Skill::getId)
                .toList();

        List<Long> userIds = participants.stream()
                .map(p -> p.getUser().getId())
                .toList();

        // Pre-calculate skill-based fallback ratings for cold-start users
        Map<Long, Double> skillRatings = calculateSkillFallbackRatings(userIds, skillIds);

        // Calculate streak score for each participant
        Map<Long, Double> streakScores = participants.stream()
                .collect(Collectors.toMap(
                        p -> p.getUser().getId(),
                        p -> calculateStreakScore(p.getUser().getId(), skillRatings)
                ));

        List<TournamentParticipant> sorted = new ArrayList<>(participants);
        sorted.sort(Comparator
                .comparingDouble((TournamentParticipant p) ->
                        streakScores.getOrDefault(p.getUser().getId(), 0.0))
                .reversed()
                .thenComparingLong(p -> p.getUser().getId()));

        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setSeedPosition(i + 1);
        }

        return sorted;
    }

    /**
     * Calculates streak score for a user based on their last 5 tournament records.
     * Cold start fallback (SEED-06, D-08): if user has no records, falls back to
     * average skill proficiency rating. If no skills either, returns 0.
     */
    private double calculateStreakScore(Long userId, Map<Long, Double> skillRatings) {
        List<TournamentRecord> records = tournamentRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);

        if (records.isEmpty()) {
            // Cold start fallback: use skill-based rating
            return skillRatings.getOrDefault(userId, 0.0);
        }

        // Take last 5 records and sum (wins - losses) for streak score
        return records.stream()
                .limit(5)
                .mapToInt(r -> r.getWins() - r.getLosses())
                .sum();
    }

    /**
     * Calculates average skill ratings for fallback seeding (same logic as SkillBasedSeedingStrategy).
     */
    private Map<Long, Double> calculateSkillFallbackRatings(List<Long> userIds, List<Long> skillIds) {
        if (skillIds.isEmpty() || userIds.isEmpty()) {
            return Map.of();
        }

        List<UserSkillProficiency> proficiencies =
                userSkillProficiencyRepository.findByUserIdInAndSkillIdIn(userIds, skillIds);

        return proficiencies.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getUser().getId(),
                        Collectors.averagingInt(UserSkillProficiency::getRating)
                ));
    }
}
