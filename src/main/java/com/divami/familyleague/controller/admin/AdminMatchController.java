package com.divami.familyleague.controller.admin;

import com.divami.familyleague.dto.request.CreateMatchRequest;
import com.divami.familyleague.dto.request.UpdateMatchRequest;
import com.divami.familyleague.dto.response.ApiResponse;
import com.divami.familyleague.dto.response.MatchResponse;
import com.divami.familyleague.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Matches", description = "Create and update match schedules")
public class AdminMatchController {

    private final MatchService matchService;

    public AdminMatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/leagues/{leagueId}/matches")
    @Operation(summary = "Create a match in the league schedule")
    public ResponseEntity<ApiResponse<MatchResponse>> createMatch(
            @PathVariable Long leagueId,
            @Valid @RequestBody CreateMatchRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(matchService.createMatch(leagueId, request, userDetails.getUsername())));
    }

    @PutMapping("/matches/{id}")
    @Operation(summary = "Update match schedule and/or venue")
    public ResponseEntity<ApiResponse<MatchResponse>> updateMatch(
            @PathVariable Long id, @Valid @RequestBody UpdateMatchRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(matchService.updateMatch(id, request)));
    }
}
