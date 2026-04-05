package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.TournamentCreateRequest;
import com.schnitzeltourney.dto.TournamentResponse;
import com.schnitzeltourney.dto.TournamentUpdateRequest;
import com.schnitzeltourney.entity.Tournament;
import com.schnitzeltourney.entity.TournamentStatus;
import com.schnitzeltourney.mapper.TournamentMapper;
import com.schnitzeltourney.mapper.TournamentParticipantMapper;
import com.schnitzeltourney.repository.BracketMatchRepository;
import com.schnitzeltourney.repository.SkillRepository;
import com.schnitzeltourney.repository.TournamentRepository;
import com.schnitzeltourney.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final TournamentMapper tournamentMapper;
    private final TournamentParticipantMapper participantMapper;
    private final SkillRepository skillRepository;
    private final FileStorageService fileStorageService;
    private final BracketMatchRepository bracketMatchRepository;

    public List<TournamentResponse> findAll(String search) {
        List<Tournament> tournaments;
        if (search == null || search.isBlank()) {
            tournaments = tournamentRepository.findAll();
        } else {
            tournaments = tournamentRepository.findByNameContainingIgnoreCase(search);
        }
        return tournaments.stream()
                .map(tournamentMapper::toListResponse)
                .toList();
    }

    public TournamentResponse findById(Long id) {
        Tournament tournament = tournamentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));
        TournamentResponse response = tournamentMapper.toDetailResponse(tournament);
        response.setParticipants(
                tournament.getParticipants().stream()
                        .map(participantMapper::toResponse)
                        .toList()
        );
        return response;
    }

    public TournamentResponse create(TournamentCreateRequest request, MultipartFile picture) {
        Tournament tournament = tournamentMapper.toEntity(request);

        if (picture != null && !picture.isEmpty()) {
            try {
                String filename = fileStorageService.store(picture);
                tournament.setPicturePath(filename);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store picture");
            }
        }

        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            tournament.setSkills(new HashSet<>(skillRepository.findAllById(request.getSkillIds())));
        }

        tournament = tournamentRepository.save(tournament);
        return tournamentMapper.toDetailResponse(tournament);
    }

    public TournamentResponse update(Long id, TournamentUpdateRequest request, MultipartFile picture) {
        Tournament tournament = tournamentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        if (picture != null && !picture.isEmpty()) {
            try {
                fileStorageService.delete(tournament.getPicturePath());
                String filename = fileStorageService.store(picture);
                tournament.setPicturePath(filename);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update picture");
            }
        }

        tournamentMapper.updateEntity(request, tournament);

        tournament.getSkills().clear();
        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            tournament.getSkills().addAll(skillRepository.findAllById(request.getSkillIds()));
        }

        tournament = tournamentRepository.save(tournament);
        TournamentResponse response = tournamentMapper.toDetailResponse(tournament);
        response.setParticipants(
                tournament.getParticipants().stream()
                        .map(participantMapper::toResponse)
                        .toList()
        );
        return response;
    }

    public void delete(Long id) {
        Tournament tournament = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        try {
            fileStorageService.delete(tournament.getPicturePath());
        } catch (IOException e) {
            // Log but don't fail deletion if picture cleanup fails
        }

        tournamentRepository.delete(tournament);
    }

    public TournamentResponse updateStatus(Long id, TournamentStatus newStatus) {
        Tournament tournament = tournamentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));

        TournamentStatus currentStatus = tournament.getStatus();

        switch (currentStatus) {
            case DRAFT:
                if (newStatus != TournamentStatus.ACTIVE) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Invalid status transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case ACTIVE:
                if (newStatus == TournamentStatus.DRAFT) {
                    if (bracketMatchRepository.countByTournamentId(id) > 0) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Delete the bracket before reverting to Draft");
                    }
                } else if (newStatus != TournamentStatus.COMPLETE) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Invalid status transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case COMPLETE:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Complete tournaments cannot change status");
            default:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid status transition from " + currentStatus + " to " + newStatus);
        }

        tournament.setStatus(newStatus);
        tournament = tournamentRepository.save(tournament);
        TournamentResponse response = tournamentMapper.toDetailResponse(tournament);
        response.setParticipants(
                tournament.getParticipants().stream()
                        .map(participantMapper::toResponse)
                        .toList()
        );
        return response;
    }
}
