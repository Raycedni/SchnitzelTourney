package com.schnitzeltourney.seeding;

import com.schnitzeltourney.entity.SeedingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SeedingStrategyFactory {

    private final List<SeedingStrategyInterface> strategies;

    /**
     * Returns the seeding strategy implementation matching the given type.
     *
     * @param type the seeding strategy enum value
     * @return the matching strategy implementation
     * @throws IllegalArgumentException if no strategy matches the type
     */
    public SeedingStrategyInterface getStrategy(SeedingStrategy type) {
        return strategies.stream()
                .filter(s -> s.getType() == type)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No seeding strategy found for type: " + type));
    }
}
