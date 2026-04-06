package com.schnitzeltourney.seeding;

import com.schnitzeltourney.entity.*;
import com.schnitzeltourney.repository.TournamentSkillWeightRepository;
import com.schnitzeltourney.repository.UserSkillProficiencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SkillBasedSeedingStrategy implements SeedingStrategyInterface {

    private final UserSkillProficiencyRepository userSkillProficiencyRepository;
    private final TournamentSkillWeightRepository tournamentSkillWeightRepository;

    @Override
    public SeedingStrategy getType() {
        return SeedingStrategy.SKILL_BASED;
    }

    @Override
    public List<TournamentParticipant> seed(List<TournamentParticipant> participants, Tournament tournament) {
        List<Long> skillIds = tournament.getSkills().stream()
                .map(Skill::getId)
                .toList();

        List<Long> userIds = participants.stream()
                .map(p -> p.getUser().getId())
                .toList();

        // Load weights for this tournament
        Map<Long, Integer> weightsBySkillId = loadWeights(tournament.getId());

        // Calculate weighted or simple average rating per user
        Map<Long, Double> avgRatings = calculateAverageRatings(userIds, skillIds, weightsBySkillId);

        List<TournamentParticipant> sorted = new ArrayList<>(participants);
        sorted.sort(Comparator
                .comparingDouble((TournamentParticipant p) ->
                        avgRatings.getOrDefault(p.getUser().getId(), 0.0))
                .reversed()
                .thenComparingLong(p -> p.getUser().getId()));

        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setSeedPosition(i + 1);
        }

        return sorted;
    }

    private Map<Long, Integer> loadWeights(Long tournamentId) {
        List<TournamentSkillWeight> weights = tournamentSkillWeightRepository.findByTournamentId(tournamentId);
        return weights.stream()
                .collect(Collectors.toMap(
                        w -> w.getSkill().getId(),
                        TournamentSkillWeight::getWeight
                ));
    }

    /**
     * Calculates average skill rating per user for the given skills.
     * If weights are configured, uses weighted average: sum(rating * weight/100).
     * Otherwise falls back to simple average.
     * Users with no proficiency records get a default rating of 0.
     */
    Map<Long, Double> calculateAverageRatings(List<Long> userIds, List<Long> skillIds, Map<Long, Integer> weightsBySkillId) {
        if (skillIds.isEmpty() || userIds.isEmpty()) {
            return Map.of();
        }

        List<UserSkillProficiency> proficiencies =
                userSkillProficiencyRepository.findByUserIdInAndSkillIdIn(userIds, skillIds);

        boolean useWeights = !weightsBySkillId.isEmpty();

        if (useWeights) {
            // Weighted average: sum(rating * weight/100) per user
            Map<Long, Double> result = new HashMap<>();
            // Group proficiencies by user
            Map<Long, List<UserSkillProficiency>> byUser = proficiencies.stream()
                    .collect(Collectors.groupingBy(p -> p.getUser().getId()));

            for (Long userId : userIds) {
                List<UserSkillProficiency> userProfs = byUser.getOrDefault(userId, List.of());
                Map<Long, Integer> userRatingBySkill = userProfs.stream()
                        .collect(Collectors.toMap(
                                p -> p.getSkill().getId(),
                                UserSkillProficiency::getRating
                        ));

                double weightedSum = 0.0;
                for (Map.Entry<Long, Integer> entry : weightsBySkillId.entrySet()) {
                    Long skillId = entry.getKey();
                    int weight = entry.getValue();
                    int rating = userRatingBySkill.getOrDefault(skillId, 0);
                    weightedSum += rating * (weight / 100.0);
                }
                result.put(userId, weightedSum);
            }
            return result;
        } else {
            // Simple average (original behavior)
            return proficiencies.stream()
                    .collect(Collectors.groupingBy(
                            p -> p.getUser().getId(),
                            Collectors.averagingInt(UserSkillProficiency::getRating)
                    ));
        }
    }
}
