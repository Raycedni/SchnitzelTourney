package com.schnitzeltourney.seeding;

import com.schnitzeltourney.entity.*;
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
public class SkillBasedSeedingStrategy implements SeedingStrategyInterface {

    private final UserSkillProficiencyRepository userSkillProficiencyRepository;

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

        // Calculate average rating per user across tournament skills
        Map<Long, Double> avgRatings = calculateAverageRatings(userIds, skillIds);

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

    /**
     * Calculates average skill rating per user for the given skills.
     * Users with no proficiency records get a default rating of 0.
     */
    Map<Long, Double> calculateAverageRatings(List<Long> userIds, List<Long> skillIds) {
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
