package com.schnitzeltourney.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StandingsEntry {

    private Long participantId;
    private String userName;
    private String userPictureUrl;
    private int wins;
    private int losses;
    private int draws;
    private int points;
    private int scoreDifferential;
    private int rank;
}
