package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.TournamentParticipantResponse;
import com.schnitzeltourney.dto.UserSearchResult;
import com.schnitzeltourney.entity.Tournament;
import com.schnitzeltourney.entity.TournamentParticipant;
import com.schnitzeltourney.entity.TournamentStatus;
import com.schnitzeltourney.entity.User;
import com.schnitzeltourney.entity.UserSkillProficiency;
import com.schnitzeltourney.mapper.TournamentParticipantMapper;
import com.schnitzeltourney.repository.TournamentParticipantRepository;
import com.schnitzeltourney.repository.TournamentRepository;
import com.schnitzeltourney.repository.UserRepository;
import com.schnitzeltourney.repository.UserSkillProficiencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TournamentParticipantService {

    private final TournamentParticipantRepository participantRepository;
    private final TournamentRepository tournamentRepository;
    private final UserRepository userRepository;
    private final TournamentParticipantMapper participantMapper;
    private final UserSkillProficiencyRepository userSkillProficiencyRepository;

    public List<TournamentParticipantResponse> listParticipants(Long tournamentId) {
        return participantRepository.findByTournamentId(tournamentId).stream()
                .map(participantMapper::toResponse)
                .toList();
    }

    public TournamentParticipantResponse addParticipant(Long tournamentId, Long userId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        if (tournament.getStatus() != TournamentStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot modify participants after tournament is active");
        }

        if (participantRepository.existsByTournamentIdAndUserId(tournamentId, userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already a participant in this tournament");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        TournamentParticipant participant = new TournamentParticipant();
        participant.setTournament(tournament);
        participant.setUser(user);

        participant = participantRepository.save(participant);
        return participantMapper.toResponse(participant);
    }

    public void removeParticipant(Long tournamentId, Long participantId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        if (tournament.getStatus() != TournamentStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot modify participants after tournament is active");
        }

        TournamentParticipant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Participant not found"));

        if (!participant.getTournament().getId().equals(tournamentId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Participant does not belong to this tournament");
        }

        participantRepository.delete(participant);
    }

    public List<UserSearchResult> searchUsersForTournament(String query, Long tournamentId) {
        List<User> users = userRepository.searchByNameOrNickname(query);

        Tournament tournament = tournamentRepository.findWithDetailsById(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        List<Long> skillIds = tournament.getSkills().stream()
                .map(s -> s.getId())
                .toList();

        List<Long> userIds = users.stream()
                .map(User::getId)
                .toList();

        Map<Long, List<UserSkillProficiency>> proficiencyByUser = Map.of();
        if (!skillIds.isEmpty() && !userIds.isEmpty()) {
            proficiencyByUser = userSkillProficiencyRepository
                    .findByUserIdInAndSkillIdIn(userIds, skillIds)
                    .stream()
                    .collect(Collectors.groupingBy(usp -> usp.getUser().getId()));
        }

        final Map<Long, List<UserSkillProficiency>> profMap = proficiencyByUser;

        return users.stream()
                .limit(10)
                .map(user -> {
                    UserSearchResult result = new UserSearchResult();
                    result.setId(user.getId());
                    result.setName(user.getName());
                    result.setPictureUrl(user.getPicturePath() != null
                            ? "/api/files/" + user.getPicturePath() : null);

                    List<UserSearchResult.SkillRating> ratings = new ArrayList<>();
                    List<UserSkillProficiency> userProfs = profMap.getOrDefault(user.getId(), List.of());
                    for (UserSkillProficiency usp : userProfs) {
                        UserSearchResult.SkillRating sr = new UserSearchResult.SkillRating();
                        sr.setSkillId(usp.getSkill().getId());
                        sr.setSkillNameKey("skill." + usp.getSkill().getId() + ".name");
                        sr.setRating(usp.getRating());
                        ratings.add(sr);
                    }
                    result.setSkillRatings(ratings);

                    return result;
                })
                .toList();
    }
}
