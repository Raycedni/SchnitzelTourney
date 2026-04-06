package com.schnitzeltourney.format;

import com.schnitzeltourney.entity.TournamentFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FormatStrategyFactory {

    private final List<FormatStrategy> strategies;

    /**
     * Returns the format strategy implementation matching the given type.
     *
     * @param type the tournament format enum value
     * @return the matching strategy implementation
     * @throws IllegalArgumentException if no strategy matches the type
     */
    public FormatStrategy getStrategy(TournamentFormat type) {
        return strategies.stream()
                .filter(s -> s.getType() == type)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No format strategy found for type: " + type));
    }
}
