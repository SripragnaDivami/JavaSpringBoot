package com.divami.familyleague.controller;

import com.divami.familyleague.dto.response.*;
import com.divami.familyleague.entity.enums.LeagueStatus;
import com.divami.familyleague.service.LeagueService;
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
@Tag(name = "Leagues", description = "Browse leagues, join, manage invites and memberships")
public class LeagueController {

    private final LeagueService leagueService;

    public LeagueController(LeagueService leagueService) {
        this.leagueService = leagueService;
    }

    @GetMapping("/api/leagues")
    @Operation(summary = "Browse available leagues (paginated, searchable)")
    public ResponseEntity<ApiResponse<PagedResponse<LeagueResponse>>> getLeagues(
            @RequestParam(required = false) LeagueStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                leagueService.getLeagues(status, search, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/api/leagues/{id}")
    @Operation(summary = "League detail with teams and schedule")
    public ResponseEntity<ApiResponse<LeagueResponse>> getLeagueById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(leagueService.getLeagueById(id)));
    }

    @GetMapping("/api/leagues/{id}/teams")
    @Operation(summary = "Teams playing in this league")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> getLeagueTeams(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(leagueService.getLeagueTeams(id)));
    }

    @PostMapping("/api/leagues/{id}/join")
    @Operation(summary = "Self-join a league")
    public ResponseEntity<ApiResponse<Void>> joinLeague(
            @PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        leagueService.joinLeague(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok("Joined league successfully", null));
    }

    @GetMapping("/api/my-leagues")
    @Operation(summary = "Leagues I have joined")
    public ResponseEntity<ApiResponse<PagedResponse<LeagueResponse>>> getMyLeagues(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                leagueService.getMyLeagues(userDetails.getUsername(), PageRequest.of(page, size))));
    }

    @GetMapping("/api/invites")
    @Operation(summary = "View my pending league invites")
    public ResponseEntity<ApiResponse<PagedResponse<InviteResponse>>> getMyInvites(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                leagueService.getMyInvites(userDetails.getUsername(), PageRequest.of(page, size))));
    }

    @PutMapping("/api/invites/{id}/respond")
    @Operation(summary = "Accept or decline a league invite")
    public ResponseEntity<ApiResponse<InviteResponse>> respondToInvite(
            @PathVariable Long id,
            @RequestParam boolean accept,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(leagueService.respondToInvite(id, accept, userDetails.getUsername())));
    }
}
