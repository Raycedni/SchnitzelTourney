package com.schnitzeltourney.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MatchResultRequest {

    @NotNull
    private Long winnerId;

    private Integer participant1Score;

    private Integer participant2Score;
}
