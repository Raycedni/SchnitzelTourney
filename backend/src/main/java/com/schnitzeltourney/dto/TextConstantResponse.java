package com.schnitzeltourney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextConstantResponse {

    private Long id;
    private Long languageId;
    private String languageCode;
    private String key;
    private String value;
}
