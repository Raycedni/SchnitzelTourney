package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.TournamentRecordResponse;
import com.schnitzeltourney.entity.TournamentRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TournamentRecordMapper {

    @Mapping(source = "tournament.id", target = "tournamentId")
    @Mapping(source = "tournament.name", target = "tournamentName")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.name", target = "userName")
    @Mapping(source = "user.picturePath", target = "userPictureUrl", qualifiedByName = "toRecordPictureUrl")
    TournamentRecordResponse toResponse(TournamentRecord entity);

    List<TournamentRecordResponse> toResponseList(List<TournamentRecord> entities);

    @Named("toRecordPictureUrl")
    default String mapPictureUrl(String picturePath) {
        return picturePath != null ? "/api/files/" + picturePath : null;
    }
}
