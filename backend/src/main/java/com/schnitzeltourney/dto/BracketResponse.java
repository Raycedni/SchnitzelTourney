package com.schnitzeltourney.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class BracketResponse {

    private Long tournamentId;
    private int totalRounds;
    private List<BracketMatchResponse> matches;
}
