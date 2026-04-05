package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.UserCreateRequest;
import com.schnitzeltourney.dto.UserResponse;
import com.schnitzeltourney.dto.UserUpdateRequest;
import com.schnitzeltourney.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "picturePath", target = "pictureUrl", qualifiedByName = "toPictureUrl")
    UserResponse toResponse(User entity);

    User toEntity(UserCreateRequest dto);

    void updateEntity(UserUpdateRequest dto, @MappingTarget User entity);

    @Named("toPictureUrl")
    default String mapPictureUrl(String picturePath) {
        return picturePath != null ? "/api/files/" + picturePath : null;
    }
}
