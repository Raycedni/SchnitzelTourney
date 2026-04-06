package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.UserSkillProficiencyRequest;
import com.schnitzeltourney.dto.UserSkillProficiencyResponse;
import com.schnitzeltourney.service.UserSkillProficiencyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skills/{skillId}/proficiencies")
@Tag(name = "Skill Proficiency")
@RequiredArgsConstructor
public class SkillProficiencyController {

    private final UserSkillProficiencyService proficiencyService;

    @GetMapping
    public List<UserSkillProficiencyResponse> findBySkillId(@PathVariable Long skillId) {
        return proficiencyService.findBySkillId(skillId);
    }

    @PostMapping
    public ResponseEntity<UserSkillProficiencyResponse> assign(
            @PathVariable Long skillId,
            @Valid @RequestBody SkillProficiencyRequest request) {
        UserSkillProficiencyResponse response = proficiencyService.assignBySkill(skillId, request.getUserId(), request.getRating());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> remove(@PathVariable Long skillId, @PathVariable Long userId) {
        proficiencyService.removeBySkill(skillId, userId);
        return ResponseEntity.noContent().build();
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SkillProficiencyRequest {
        @jakarta.validation.constraints.NotNull
        private Long userId;

        @jakarta.validation.constraints.NotNull
        @jakarta.validation.constraints.Min(0)
        @jakarta.validation.constraints.Max(100)
        private Integer rating;
    }
}
