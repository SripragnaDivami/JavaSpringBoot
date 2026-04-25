package com.divami.familyleague.controller;

import com.divami.familyleague.dto.response.ApiResponse;
import com.divami.familyleague.dto.response.MatchResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Tag(name = "Matches", description = "Browse match schedules and details")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping("/leagues/{leagueId}/matches")
    @Operation(summary = "All matches in a league (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<MatchResponse>>> getMatchesByLeague(
            @PathVariable Long leagueId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                matchService.getMatchesByLeague(leagueId,
                        PageRequest.of(page, size, Sort.by("scheduledAt")))));
    }

    @GetMapping("/matches/{id}")
    @Operation(summary = "Match detail — schedule, teams, status, result")
    public ResponseEntity<ApiResponse<MatchResponse>> getMatchById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(matchService.getMatchById(id)));
    }
}
