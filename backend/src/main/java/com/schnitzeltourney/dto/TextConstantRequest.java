package com.schnitzeltourney.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextConstantRequest {

    @NotNull
    private Long languageId;

    @NotBlank
    @Size(max = 255)
    private String key;

    @NotBlank
    private String value;
}
