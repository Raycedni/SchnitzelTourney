package com.schnitzeltourney.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentCreateRequest {

    @NotBlank
    private String name;

    private String seedingStrategy;

    private String completionMode;

    private String format;

    private Boolean bracketResetEnabled;

    private Set<Long> skillIds;

    private List<TournamentSkillWeightRequest> skillWeights;
}
