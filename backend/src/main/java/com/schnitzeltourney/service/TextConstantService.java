package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.TextConstantRequest;
import com.schnitzeltourney.dto.TextConstantResponse;
import com.schnitzeltourney.entity.Language;
import com.schnitzeltourney.entity.TextConstant;
import com.schnitzeltourney.mapper.TextConstantMapper;
import com.schnitzeltourney.repository.LanguageRepository;
import com.schnitzeltourney.repository.TextConstantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TextConstantService {

    private final TextConstantRepository textConstantRepository;
    private final LanguageRepository languageRepository;
    private final TextConstantMapper textConstantMapper;

    public List<TextConstantResponse> findAll() {
        return textConstantRepository.findAll().stream()
                .map(textConstantMapper::toResponse)
                .toList();
    }

    public List<TextConstantResponse> findByLanguageId(Long languageId) {
        return textConstantRepository.findAll().stream()
                .filter(tc -> tc.getLanguage().getId().equals(languageId))
                .map(textConstantMapper::toResponse)
                .toList();
    }

    public TextConstantResponse create(TextConstantRequest request) {
        Language language = languageRepository.findById(request.getLanguageId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Language not found"));

        TextConstant textConstant = new TextConstant();
        textConstant.setLanguage(language);
        textConstant.setKey(request.getKey());
        textConstant.setValue(request.getValue());

        textConstant = textConstantRepository.save(textConstant);
        return textConstantMapper.toResponse(textConstant);
    }

    public TextConstantResponse update(Long id, TextConstantRequest request) {
        TextConstant textConstant = textConstantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Text constant not found"));

        Language language = languageRepository.findById(request.getLanguageId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Language not found"));

        textConstant.setLanguage(language);
        textConstant.setKey(request.getKey());
        textConstant.setValue(request.getValue());

        textConstant = textConstantRepository.save(textConstant);
        return textConstantMapper.toResponse(textConstant);
    }

    public void delete(Long id) {
        TextConstant textConstant = textConstantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Text constant not found"));
        textConstantRepository.delete(textConstant);
    }
}
