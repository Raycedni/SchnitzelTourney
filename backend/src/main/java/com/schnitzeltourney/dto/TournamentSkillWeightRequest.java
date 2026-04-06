package com.schnitzeltourney.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentSkillWeightRequest {

    @NotNull
    private Long skillId;

    @NotNull
    @Min(1)
    @Max(100)
    private Integer weight;
}
