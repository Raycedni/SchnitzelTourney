package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.SkillCreateRequest;
import com.schnitzeltourney.dto.SkillResponse;
import com.schnitzeltourney.service.SkillService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
@Tag(name = "Skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    @GetMapping
    public List<SkillResponse> findAll() {
        return skillService.findAll();
    }

    @GetMapping("/{id}")
    public SkillResponse findById(@PathVariable Long id) {
        return skillService.findById(id);
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<SkillResponse> create(
            @Valid @RequestPart("skill") SkillCreateRequest request,
            @RequestPart(value = "picture", required = false) MultipartFile picture) {
        SkillResponse response = skillService.create(request, picture);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public SkillResponse update(
            @PathVariable Long id,
            @Valid @RequestPart("skill") SkillCreateRequest request,
            @RequestPart(value = "picture", required = false) MultipartFile picture) {
        return skillService.update(id, request, picture);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        skillService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
