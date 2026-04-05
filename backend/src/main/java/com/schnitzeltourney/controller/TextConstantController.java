package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.TextConstantRequest;
import com.schnitzeltourney.dto.TextConstantResponse;
import com.schnitzeltourney.service.TextConstantService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/text-constants")
@Tag(name = "Text Constants")
@RequiredArgsConstructor
public class TextConstantController {

    private final TextConstantService textConstantService;

    @GetMapping
    public List<TextConstantResponse> findAll(@RequestParam(required = false) Long languageId) {
        if (languageId != null) {
            return textConstantService.findByLanguageId(languageId);
        }
        return textConstantService.findAll();
    }

    @PostMapping
    public ResponseEntity<TextConstantResponse> create(@Valid @RequestBody TextConstantRequest request) {
        TextConstantResponse response = textConstantService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public TextConstantResponse update(@PathVariable Long id, @Valid @RequestBody TextConstantRequest request) {
        return textConstantService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        textConstantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
