package com.schnitzeltourney.repository;

import com.schnitzeltourney.entity.TextConstant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TextConstantRepository extends JpaRepository<TextConstant, Long> {
    List<TextConstant> findByLanguageCode(String code);

    List<TextConstant> findByKeyStartingWith(String prefix);

    Optional<TextConstant> findByLanguageIdAndKey(Long languageId, String key);

    void deleteByKeyStartingWith(String prefix);
}
