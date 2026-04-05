package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.LeaderboardEntry;
import com.schnitzeltourney.dto.TournamentRecordResponse;
import com.schnitzeltourney.service.RecordService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
@Tag(name = "Records")
@RequiredArgsConstructor
public class RecordController {

    private final RecordService recordService;

    @GetMapping
    public List<LeaderboardEntry> getLeaderboard() {
        return recordService.getLeaderboard();
    }

    @GetMapping("/users/{userId}")
    public List<TournamentRecordResponse> getUserRecords(@PathVariable Long userId) {
        return recordService.getUserRecords(userId);
    }

    @GetMapping("/tournaments/{tournamentId}")
    public List<TournamentRecordResponse> getTournamentRecords(@PathVariable Long tournamentId) {
        return recordService.getTournamentRecords(tournamentId);
    }
}
