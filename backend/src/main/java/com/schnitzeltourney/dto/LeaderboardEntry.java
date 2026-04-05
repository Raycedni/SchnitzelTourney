package com.schnitzeltourney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaderboardEntry {

    private Long userId;
    private String userName;
    private String userPictureUrl;
    private long totalWins;
    private long totalLosses;
    private long tournamentsPlayed;
    private Double winRate;
}
