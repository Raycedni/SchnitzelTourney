package com.schnitzeltourney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillCreateRequest {

    private Map<String, String> names = new HashMap<>();

    private Map<String, String> descriptions = new HashMap<>();
}
