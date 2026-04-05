package com.schnitzeltourney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchResult {

    private Long id;
    private String name;
    private String pictureUrl;
    private List<SkillRating> skillRatings;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillRating {
        private Long skillId;
        private String skillNameKey;
        private Integer rating;
    }
}
