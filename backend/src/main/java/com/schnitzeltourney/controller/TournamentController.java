package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.TournamentCreateRequest;
import com.schnitzeltourney.dto.TournamentResponse;
import com.schnitzeltourney.dto.TournamentStatusRequest;
import com.schnitzeltourney.dto.TournamentUpdateRequest;
import com.schnitzeltourney.service.TournamentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
@Tag(name = "Tournaments")
@RequiredArgsConstructor
public class TournamentController {

    private final TournamentService tournamentService;

    @GetMapping
    public List<TournamentResponse> findAll(@RequestParam(required = false) String search) {
        return tournamentService.findAll(search);
    }

    @GetMapping("/{id}")
    public TournamentResponse findById(@PathVariable Long id) {
        return tournamentService.findById(id);
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<TournamentResponse> create(
            @Valid @RequestPart("tournament") TournamentCreateRequest request,
            @RequestPart(value = "picture", required = false) MultipartFile picture) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tournamentService.create(request, picture));
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public TournamentResponse update(
            @PathVariable Long id,
            @Valid @RequestPart("tournament") TournamentUpdateRequest request,
            @RequestPart(value = "picture", required = false) MultipartFile picture) {
        return tournamentService.update(id, request, picture);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tournamentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public TournamentResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TournamentStatusRequest request) {
        return tournamentService.updateStatus(id, request.getStatus());
    }
}
