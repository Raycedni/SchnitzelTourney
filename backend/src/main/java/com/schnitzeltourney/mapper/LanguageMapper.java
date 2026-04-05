package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.LanguageRequest;
import com.schnitzeltourney.dto.LanguageResponse;
import com.schnitzeltourney.entity.Language;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LanguageMapper {

    LanguageResponse toResponse(Language entity);

    Language toEntity(LanguageRequest dto);

    void updateEntity(LanguageRequest dto, @MappingTarget Language entity);
}
