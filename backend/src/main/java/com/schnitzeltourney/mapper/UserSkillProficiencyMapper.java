package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.UserSkillProficiencyResponse;
import com.schnitzeltourney.entity.UserSkillProficiency;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserSkillProficiencyMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "skill.id", target = "skillId")
    @Mapping(target = "skillNameKey", ignore = true)
    @Mapping(target = "userName", ignore = true)
    @Mapping(target = "userPictureUrl", ignore = true)
    UserSkillProficiencyResponse toResponse(UserSkillProficiency entity);
}
