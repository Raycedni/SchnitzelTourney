package com.schnitzeltourney.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class TournamentRecordResponse {

    private Long id;
    private Long tournamentId;
    private String tournamentName;
    private Long userId;
    private String userName;
    private String userPictureUrl;
    private int placement;
    private int wins;
    private int losses;
    private LocalDateTime createdAt;
}
