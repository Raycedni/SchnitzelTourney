package com.schnitzeltourney.dto;

import com.schnitzeltourney.entity.TournamentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentResponse {

    private Long id;
    private String name;
    private String picturePath;
    private String pictureUrl;
    private TournamentStatus status;
    private String seedingStrategy;
    private String completionMode;
    private String format;
    private Boolean bracketResetEnabled;
    private Set<Long> skillIds;
    private List<TournamentSkillWeightResponse> skillWeights;
    private List<TournamentParticipantResponse> participants;
    private int participantCount;
    private int skillCount;
    private LocalDateTime createdAt;
}
