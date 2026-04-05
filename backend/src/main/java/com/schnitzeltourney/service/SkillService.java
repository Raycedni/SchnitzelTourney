package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.SkillCreateRequest;
import com.schnitzeltourney.dto.SkillResponse;
import com.schnitzeltourney.entity.Language;
import com.schnitzeltourney.entity.Skill;
import com.schnitzeltourney.entity.TextConstant;
import com.schnitzeltourney.mapper.SkillMapper;
import com.schnitzeltourney.repository.LanguageRepository;
import com.schnitzeltourney.repository.TextConstantRepository;
import com.schnitzeltourney.repository.SkillRepository;
import com.schnitzeltourney.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;
    private final LanguageRepository languageRepository;
    private final TextConstantRepository textConstantRepository;
    private final SkillMapper skillMapper;
    private final FileStorageService fileStorageService;

    public List<SkillResponse> findAll() {
        return skillRepository.findAll().stream()
                .map(this::toResponseWithKeys)
                .toList();
    }

    public SkillResponse findById(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found"));
        return toResponseWithKeys(skill);
    }

    @Transactional
    public SkillResponse create(SkillCreateRequest request, MultipartFile picture) {
        Skill skill = new Skill();

        if (picture != null && !picture.isEmpty()) {
            try {
                String filename = fileStorageService.store(picture);
                skill.setPicturePath(filename);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store picture");
            }
        }

        skill = skillRepository.save(skill);

        // Create translation keys for all active languages
        List<Language> allLanguages = languageRepository.findAll();
        for (Language language : allLanguages) {
            String nameValue = request.getNames() != null
                    ? request.getNames().getOrDefault(language.getCode(), "")
                    : "";
            String descValue = request.getDescriptions() != null
                    ? request.getDescriptions().getOrDefault(language.getCode(), "")
                    : "";

            createTextConstant(language, "skill." + skill.getId() + ".name", nameValue);
            createTextConstant(language, "skill." + skill.getId() + ".description", descValue);
        }

        return toResponseWithKeys(skill);
    }

    @Transactional
    public SkillResponse update(Long id, SkillCreateRequest request, MultipartFile picture) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found"));

        if (picture != null && !picture.isEmpty()) {
            try {
                fileStorageService.delete(skill.getPicturePath());
                String filename = fileStorageService.store(picture);
                skill.setPicturePath(filename);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update picture");
            }
        }

        skill = skillRepository.save(skill);

        // Update translation keys
        if (request.getNames() != null) {
            for (var entry : request.getNames().entrySet()) {
                Language language = languageRepository.findByCode(entry.getKey()).orElse(null);
                if (language != null) {
                    upsertTextConstant(language, "skill." + id + ".name", entry.getValue());
                }
            }
        }
        if (request.getDescriptions() != null) {
            for (var entry : request.getDescriptions().entrySet()) {
                Language language = languageRepository.findByCode(entry.getKey()).orElse(null);
                if (language != null) {
                    upsertTextConstant(language, "skill." + id + ".description", entry.getValue());
                }
            }
        }

        return toResponseWithKeys(skill);
    }

    @Transactional
    public void delete(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found"));

        try {
            fileStorageService.delete(skill.getPicturePath());
        } catch (IOException e) {
            // Log but don't fail deletion if picture cleanup fails
        }

        // Delete all translation keys for this skill using find + deleteAll
        // (derived delete with StartingWith may not work in all JPA implementations)
        List<TextConstant> textConstants = textConstantRepository.findByKeyStartingWith("skill." + id + ".");
        textConstantRepository.deleteAll(textConstants);

        skillRepository.delete(skill);
    }

    private SkillResponse toResponseWithKeys(Skill skill) {
        SkillResponse response = skillMapper.toResponse(skill);
        response.setNameKey("skill." + skill.getId() + ".name");
        response.setDescriptionKey("skill." + skill.getId() + ".description");
        return response;
    }

    private void createTextConstant(Language language, String key, String value) {
        TextConstant tc = new TextConstant();
        tc.setLanguage(language);
        tc.setKey(key);
        tc.setValue(value);
        textConstantRepository.save(tc);
    }

    private void upsertTextConstant(Language language, String key, String value) {
        TextConstant tc = textConstantRepository.findByLanguageIdAndKey(language.getId(), key)
                .orElseGet(() -> {
                    TextConstant newTc = new TextConstant();
                    newTc.setLanguage(language);
                    newTc.setKey(key);
                    return newTc;
                });
        tc.setValue(value);
        textConstantRepository.save(tc);
    }
}
