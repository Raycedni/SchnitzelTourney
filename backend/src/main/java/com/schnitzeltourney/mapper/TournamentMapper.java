package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.TournamentCreateRequest;
import com.schnitzeltourney.dto.TournamentResponse;
import com.schnitzeltourney.dto.TournamentUpdateRequest;
import com.schnitzeltourney.entity.CompletionMode;
import com.schnitzeltourney.entity.SeedingStrategy;
import com.schnitzeltourney.entity.Tournament;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = TournamentParticipantMapper.class, imports = {SeedingStrategy.class, CompletionMode.class})
public interface TournamentMapper {

    @Mapping(source = "picturePath", target = "pictureUrl", qualifiedByName = "toPictureUrl")
    @Mapping(target = "skillIds", expression = "java(entity.getSkills().stream().map(s -> s.getId()).collect(java.util.stream.Collectors.toSet()))")
    @Mapping(target = "participantCount", expression = "java(entity.getParticipants().size())")
    @Mapping(target = "skillCount", expression = "java(entity.getSkills().size())")
    @Mapping(target = "participants", ignore = true)
    @Mapping(target = "seedingStrategy", expression = "java(entity.getSeedingStrategy() != null ? entity.getSeedingStrategy().name() : null)")
    @Mapping(target = "completionMode", expression = "java(entity.getCompletionMode() != null ? entity.getCompletionMode().name() : null)")
    TournamentResponse toListResponse(Tournament entity);

    @Mapping(source = "picturePath", target = "pictureUrl", qualifiedByName = "toPictureUrl")
    @Mapping(target = "skillIds", expression = "java(entity.getSkills().stream().map(s -> s.getId()).collect(java.util.stream.Collectors.toSet()))")
    @Mapping(target = "participantCount", expression = "java(entity.getParticipants().size())")
    @Mapping(target = "skillCount", expression = "java(entity.getSkills().size())")
    @Mapping(target = "seedingStrategy", expression = "java(entity.getSeedingStrategy() != null ? entity.getSeedingStrategy().name() : null)")
    @Mapping(target = "completionMode", expression = "java(entity.getCompletionMode() != null ? entity.getCompletionMode().name() : null)")
    TournamentResponse toDetailResponse(Tournament entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "participants", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "picturePath", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "seedingStrategy", expression = "java(dto.getSeedingStrategy() != null ? SeedingStrategy.valueOf(dto.getSeedingStrategy()) : SeedingStrategy.RANDOM)")
    @Mapping(target = "completionMode", expression = "java(dto.getCompletionMode() != null ? CompletionMode.valueOf(dto.getCompletionMode()) : CompletionMode.AUTO_COMPLETE)")
    Tournament toEntity(TournamentCreateRequest dto);

    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "participants", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "picturePath", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "seedingStrategy", expression = "java(dto.getSeedingStrategy() != null ? SeedingStrategy.valueOf(dto.getSeedingStrategy()) : entity.getSeedingStrategy())")
    @Mapping(target = "completionMode", expression = "java(dto.getCompletionMode() != null ? CompletionMode.valueOf(dto.getCompletionMode()) : entity.getCompletionMode())")
    void updateEntity(TournamentUpdateRequest dto, @MappingTarget Tournament entity);

    @Named("toPictureUrl")
    default String mapPictureUrl(String picturePath) {
        return picturePath != null ? "/api/files/" + picturePath : null;
    }
}
