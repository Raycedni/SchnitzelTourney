package com.schnitzeltourney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentSkillWeightResponse {

    private Long skillId;
    private Integer weight;
}
