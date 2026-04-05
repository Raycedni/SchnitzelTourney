package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.TournamentCreateRequest;
import com.schnitzeltourney.dto.TournamentResponse;
import com.schnitzeltourney.dto.TournamentUpdateRequest;
import com.schnitzeltourney.entity.Tournament;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = TournamentParticipantMapper.class)
public interface TournamentMapper {

    @Mapping(source = "picturePath", target = "pictureUrl", qualifiedByName = "toPictureUrl")
    @Mapping(target = "skillIds", expression = "java(entity.getSkills().stream().map(s -> s.getId()).collect(java.util.stream.Collectors.toSet()))")
    @Mapping(target = "participantCount", expression = "java(entity.getParticipants().size())")
    @Mapping(target = "skillCount", expression = "java(entity.getSkills().size())")
    @Mapping(target = "participants", ignore = true)
    TournamentResponse toListResponse(Tournament entity);

    @Mapping(source = "picturePath", target = "pictureUrl", qualifiedByName = "toPictureUrl")
    @Mapping(target = "skillIds", expression = "java(entity.getSkills().stream().map(s -> s.getId()).collect(java.util.stream.Collectors.toSet()))")
    @Mapping(target = "participantCount", expression = "java(entity.getParticipants().size())")
    @Mapping(target = "skillCount", expression = "java(entity.getSkills().size())")
    TournamentResponse toDetailResponse(Tournament entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "participants", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "picturePath", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Tournament toEntity(TournamentCreateRequest dto);

    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "participants", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "picturePath", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateEntity(TournamentUpdateRequest dto, @MappingTarget Tournament entity);

    @Named("toPictureUrl")
    default String mapPictureUrl(String picturePath) {
        return picturePath != null ? "/api/files/" + picturePath : null;
    }
}
