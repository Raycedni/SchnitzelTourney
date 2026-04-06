package com.schnitzeltourney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSkillProficiencyResponse {

    private Long id;
    private Long userId;
    private Long skillId;
    private String skillNameKey;
    private Integer rating;
    private String userName;
    private String userPictureUrl;
}
