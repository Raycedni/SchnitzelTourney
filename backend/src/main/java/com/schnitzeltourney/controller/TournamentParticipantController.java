package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.TournamentParticipantRequest;
import com.schnitzeltourney.dto.TournamentParticipantResponse;
import com.schnitzeltourney.dto.UserSearchResult;
import com.schnitzeltourney.service.TournamentParticipantService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tournaments/{tournamentId}/participants")
@Tag(name = "Tournament Participants")
@RequiredArgsConstructor
public class TournamentParticipantController {

    private final TournamentParticipantService participantService;

    @GetMapping
    public List<TournamentParticipantResponse> list(@PathVariable Long tournamentId) {
        return participantService.listParticipants(tournamentId);
    }

    @PostMapping
    public ResponseEntity<TournamentParticipantResponse> add(
            @PathVariable Long tournamentId,
            @Valid @RequestBody TournamentParticipantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(participantService.addParticipant(tournamentId, request.getUserId()));
    }

    @DeleteMapping("/{participantId}")
    public ResponseEntity<Void> remove(
            @PathVariable Long tournamentId,
            @PathVariable Long participantId) {
        participantService.removeParticipant(tournamentId, participantId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<UserSearchResult> searchUsers(
            @PathVariable Long tournamentId,
            @RequestParam String query) {
        return participantService.searchUsersForTournament(query, tournamentId);
    }
}
