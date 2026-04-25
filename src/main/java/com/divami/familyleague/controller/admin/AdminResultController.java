package com.divami.familyleague.controller.admin;

import com.divami.familyleague.dto.request.FinalResultRequest;
import com.divami.familyleague.dto.request.MatchResultRequest;
import com.divami.familyleague.dto.request.UpdateStandingsRequest;
import com.divami.familyleague.dto.response.*;
import com.divami.familyleague.service.LeaderboardService;
import com.divami.familyleague.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Results & Standings", description = "Publish results, update standings, view scores")
public class AdminResultController {

    private final ResultService resultService;
    private final LeaderboardService leaderboardService;

    public AdminResultController(ResultService resultService, LeaderboardService leaderboardService) {
        this.resultService = resultService;
        this.leaderboardService = leaderboardService;
    }

    @PostMapping("/matches/{id}/result")
    @Operation(summary = "Publish match result — triggers async scoring")
    public ResponseEntity<ApiResponse<MatchResultResponse>> publishResult(
            @PathVariable Long id,
            @RequestBody MatchResultRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(resultService.publishResult(id, request, userDetails.getUsername())));
    }

    @PutMapping("/matches/{id}/result")
    @Operation(summary = "Correct a published result")
    public ResponseEntity<ApiResponse<MatchResultResponse>> correctResult(
            @PathVariable Long id,
            @RequestBody MatchResultRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.correctResult(id, request, userDetails.getUsername())));
    }

    @PutMapping("/leagues/{id}/standings")
    @Operation(summary = "Update real team standings table")
    public ResponseEntity<ApiResponse<List<LeagueStandingResponse>>> updateStandings(
            @PathVariable Long id, @Valid @RequestBody UpdateStandingsRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.updateStandings(id, request)));
    }

    @PostMapping("/leagues/{id}/final-result")
    @Operation(summary = "Enter final league finishing positions")
    public ResponseEntity<ApiResponse<List<LeagueStandingResponse>>> submitFinalResult(
            @PathVariable Long id, @Valid @RequestBody FinalResultRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.submitFinalResult(id, request)));
    }

    @GetMapping("/leagues/{id}/scores")
    @Operation(summary = "View prediction scores for all matches in a league (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<PredictionScoreResponse>>> getLeagueScores(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                leaderboardService.getMatchScores(id, null,
                        PageRequest.of(page, size, Sort.by("calculatedAt").descending()))));
    }
}
