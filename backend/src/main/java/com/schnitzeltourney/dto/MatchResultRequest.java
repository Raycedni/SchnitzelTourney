package com.schnitzeltourney.dto;

import lombok.Data;

@Data
public class MatchResultRequest {

    private Long winnerId;

    private Integer participant1Score;

    private Integer participant2Score;
}
