package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.TournamentParticipantResponse;
import com.schnitzeltourney.entity.TournamentParticipant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface TournamentParticipantMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.name", target = "userName")
    @Mapping(source = "user.picturePath", target = "userPictureUrl", qualifiedByName = "toParticipantPictureUrl")
    TournamentParticipantResponse toResponse(TournamentParticipant entity);

    @Named("toParticipantPictureUrl")
    default String mapPictureUrl(String picturePath) {
        return picturePath != null ? "/api/files/" + picturePath : null;
    }
}
