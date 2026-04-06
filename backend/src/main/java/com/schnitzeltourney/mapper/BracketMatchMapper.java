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
    @Mapping(source = "bracketSide", target = "bracketSide")
    @Mapping(source = "loserNextMatch.id", target = "loserNextMatchId")
    @Mapping(source = "loserNextMatchSlot", target = "loserNextMatchSlot")
    @Mapping(target = "isDraw", expression = "java(entity.getWinner() == null && entity.getParticipant1Score() != null && entity.getParticipant2Score() != null && entity.getParticipant1Score().equals(entity.getParticipant2Score()))")
    BracketMatchResponse toResponse(BracketMatch entity);

    List<BracketMatchResponse> toResponseList(List<BracketMatch> entities);
}
