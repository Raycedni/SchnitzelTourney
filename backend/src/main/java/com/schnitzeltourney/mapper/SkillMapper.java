package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.SkillResponse;
import com.schnitzeltourney.entity.Skill;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface SkillMapper {

    @Mapping(source = "picturePath", target = "pictureUrl", qualifiedByName = "toPictureUrl")
    @Mapping(target = "nameKey", ignore = true)
    @Mapping(target = "descriptionKey", ignore = true)
    SkillResponse toResponse(Skill entity);

    @Named("toPictureUrl")
    default String mapPictureUrl(String picturePath) {
        return picturePath != null ? "/api/files/" + picturePath : null;
    }
}
