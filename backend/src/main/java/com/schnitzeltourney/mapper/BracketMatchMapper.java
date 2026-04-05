package com.schnitzeltourney.mapper;

import com.schnitzeltourney.dto.BracketMatchResponse;
import com.schnitzeltourney.entity.BracketMatch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = TournamentParticipantMapper.class)
public interface BracketMatchMapper {

    @Mapping(source = "nextMatch.id", target = "nextMatchId")
    @Mapping(source = "nextMatchSlot", target = "nextMatchSlot")
    BracketMatchResponse toResponse(BracketMatch entity);

    List<BracketMatchResponse> toResponseList(List<BracketMatch> entities);
}
