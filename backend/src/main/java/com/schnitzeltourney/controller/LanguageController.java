package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.LanguageRequest;
import com.schnitzeltourney.dto.LanguageResponse;
import com.schnitzeltourney.service.LanguageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/languages")
@Tag(name = "Languages")
@RequiredArgsConstructor
public class LanguageController {

    private final LanguageService languageService;

    @GetMapping
    public List<LanguageResponse> findAll() {
        return languageService.findAll();
    }

    @GetMapping("/{id}")
    public LanguageResponse findById(@PathVariable Long id) {
        return languageService.findById(id);
    }

    @PostMapping
    public ResponseEntity<LanguageResponse> create(@Valid @RequestBody LanguageRequest request) {
        LanguageResponse response = languageService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public LanguageResponse update(@PathVariable Long id, @Valid @RequestBody LanguageRequest request) {
        return languageService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        languageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
