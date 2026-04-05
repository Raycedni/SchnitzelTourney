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
@RequestMapping("/api/users/{userId}/skills")
@Tag(name = "User Skill Proficiency")
@RequiredArgsConstructor
public class UserSkillProficiencyController {

    private final UserSkillProficiencyService proficiencyService;

    @GetMapping
    public List<UserSkillProficiencyResponse> findByUserId(@PathVariable Long userId) {
        return proficiencyService.findByUserId(userId);
    }

    @PostMapping
    public ResponseEntity<UserSkillProficiencyResponse> assign(
            @PathVariable Long userId,
            @Valid @RequestBody UserSkillProficiencyRequest request) {
        UserSkillProficiencyResponse response = proficiencyService.assign(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{skillId}")
    public ResponseEntity<Void> remove(@PathVariable Long userId, @PathVariable Long skillId) {
        proficiencyService.remove(userId, skillId);
        return ResponseEntity.noContent().build();
    }
}
