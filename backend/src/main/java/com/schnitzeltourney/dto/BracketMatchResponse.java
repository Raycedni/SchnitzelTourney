package com.schnitzeltourney.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BracketMatchResponse {

    private Long id;
    private int roundNumber;
    private int matchPosition;
    private TournamentParticipantResponse participant1;
    private TournamentParticipantResponse participant2;
    private TournamentParticipantResponse winner;
    private Integer participant1Score;
    private Integer participant2Score;
    private boolean isBye;
    private String bracketSide;
    private boolean isDraw;
    private Long nextMatchId;
    private Integer nextMatchSlot;
    private Long loserNextMatchId;
    private Integer loserNextMatchSlot;
}
