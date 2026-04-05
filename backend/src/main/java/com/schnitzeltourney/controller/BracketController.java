package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.BracketMatchResponse;
import com.schnitzeltourney.dto.BracketResponse;
import com.schnitzeltourney.dto.MatchResultRequest;
import com.schnitzeltourney.service.BracketService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tournaments/{tournamentId}")
@Tag(name = "Brackets")
@RequiredArgsConstructor
public class BracketController {

    private final BracketService bracketService;

    @PostMapping("/bracket")
    public ResponseEntity<BracketResponse> generateBracket(@PathVariable Long tournamentId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bracketService.generateBracket(tournamentId));
    }

    @GetMapping("/bracket")
    public BracketResponse getBracket(@PathVariable Long tournamentId) {
        return bracketService.getBracket(tournamentId);
    }

    @DeleteMapping("/bracket")
    public ResponseEntity<Void> deleteBracket(@PathVariable Long tournamentId) {
        bracketService.deleteBracket(tournamentId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/matches/{matchId}")
    public BracketMatchResponse recordMatchResult(
            @PathVariable Long tournamentId,
            @PathVariable Long matchId,
            @Valid @RequestBody MatchResultRequest request) {
        return bracketService.recordMatchResult(tournamentId, matchId, request);
    }

    @PostMapping("/complete")
    public ResponseEntity<Void> completeTournament(@PathVariable Long tournamentId) {
        bracketService.completeTournament(tournamentId);
        return ResponseEntity.ok().build();
    }
}
