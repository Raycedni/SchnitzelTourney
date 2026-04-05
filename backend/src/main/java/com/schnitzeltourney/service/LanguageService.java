package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.LanguageRequest;
import com.schnitzeltourney.dto.LanguageResponse;
import com.schnitzeltourney.entity.Language;
import com.schnitzeltourney.mapper.LanguageMapper;
import com.schnitzeltourney.repository.LanguageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LanguageService {

    private final LanguageRepository languageRepository;
    private final LanguageMapper languageMapper;

    public List<LanguageResponse> findAll() {
        return languageRepository.findAll().stream()
                .map(languageMapper::toResponse)
                .toList();
    }

    public LanguageResponse findById(Long id) {
        Language language = languageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Language not found"));
        return languageMapper.toResponse(language);
    }

    public LanguageResponse create(LanguageRequest request) {
        Language language = languageMapper.toEntity(request);
        language = languageRepository.save(language);
        return languageMapper.toResponse(language);
    }

    public LanguageResponse update(Long id, LanguageRequest request) {
        Language language = languageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Language not found"));
        languageMapper.updateEntity(request, language);
        language = languageRepository.save(language);
        return languageMapper.toResponse(language);
    }

    public void delete(Long id) {
        Language language = languageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Language not found"));
        languageRepository.delete(language);
    }
}
