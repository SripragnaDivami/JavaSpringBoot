package com.divami.familyleague.controller;

import com.divami.familyleague.dto.response.*;
import com.divami.familyleague.service.LeaderboardService;
import com.divami.familyleague.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leagues/{leagueId}")
@Tag(name = "Leaderboard & Standings", description = "Rankings, scores, and real-world standings")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;
    private final ResultService resultService;

    public LeaderboardController(LeaderboardService leaderboardService, ResultService resultService) {
        this.leaderboardService = leaderboardService;
        this.resultService = resultService;
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Full leaderboard for a league (paginated, ordered by rank)")
    public ResponseEntity<ApiResponse<PagedResponse<LeaderboardEntryResponse>>> getLeaderboard(
            @PathVariable Long leagueId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                leaderboardService.getLeaderboard(leagueId, PageRequest.of(page, size))));
    }

    @GetMapping("/leaderboard/me")
    @Operation(summary = "My rank and total score in this league")
    public ResponseEntity<ApiResponse<LeaderboardEntryResponse>> getMyRank(
            @PathVariable Long leagueId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(
                leaderboardService.getMyRank(leagueId, userDetails.getUsername())));
    }

    @GetMapping("/matches/{matchId}/scores")
    @Operation(summary = "Point breakdown per user for one match")
    public ResponseEntity<ApiResponse<PagedResponse<PredictionScoreResponse>>> getMatchScores(
            @PathVariable Long leagueId,
            @PathVariable Long matchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                leaderboardService.getMatchScores(leagueId, matchId, PageRequest.of(page, size))));
    }

    @GetMapping("/standings")
    @Operation(summary = "Real team standings table for the league")
    public ResponseEntity<ApiResponse<List<LeagueStandingResponse>>> getStandings(@PathVariable Long leagueId) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.getStandings(leagueId)));
    }
}
