package com.schnitzeltourney.service;

import com.schnitzeltourney.repository.TextConstantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TranslationService {

    private final TextConstantRepository textConstantRepository;

    public Map<String, String> getTranslationsForLocale(String locale) {
        Map<String, String> translations = new LinkedHashMap<>();
        textConstantRepository.findByLanguageCode(locale)
                .forEach(tc -> translations.put(tc.getKey(), tc.getValue()));
        return translations;
    }
}
