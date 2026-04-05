package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.TextConstantResponse;
import com.schnitzeltourney.entity.TextConstant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TextConstantMapper {

    @Mapping(source = "language.id", target = "languageId")
    @Mapping(source = "language.code", target = "languageCode")
    TextConstantResponse toResponse(TextConstant entity);
}
