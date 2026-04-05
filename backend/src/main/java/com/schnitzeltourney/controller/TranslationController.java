package com.schnitzeltourney.controller;

import com.schnitzeltourney.service.TranslationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/translations")
@Tag(name = "Translations")
@RequiredArgsConstructor
public class TranslationController {

    private final TranslationService translationService;

    @GetMapping("/{locale}")
    public Map<String, String> getTranslations(@PathVariable String locale) {
        return translationService.getTranslationsForLocale(locale);
    }
}
