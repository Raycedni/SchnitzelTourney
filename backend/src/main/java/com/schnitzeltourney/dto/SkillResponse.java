package com.schnitzeltourney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillResponse {

    private Long id;
    private String picturePath;
    private String pictureUrl;
    private String nameKey;
    private String descriptionKey;
    private LocalDateTime createdAt;
}
