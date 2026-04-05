package com.schnitzeltourney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentParticipantResponse {

    private Long id;
    private Long userId;
    private String userName;
    private String userPictureUrl;
    private Integer seedPosition;
}
