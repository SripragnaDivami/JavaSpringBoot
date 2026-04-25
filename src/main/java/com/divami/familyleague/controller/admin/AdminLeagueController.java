package com.divami.familyleague.controller.admin;

import com.divami.familyleague.dto.request.AddTeamsToLeagueRequest;
import com.divami.familyleague.dto.request.CreateLeagueRequest;
import com.divami.familyleague.dto.request.InviteUsersRequest;
import com.divami.familyleague.dto.response.*;
import com.divami.familyleague.service.LeagueService;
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
@RequestMapping("/api/admin/leagues")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Leagues", description = "Manage league seasons, teams, and invites")
public class AdminLeagueController {

    private final LeagueService leagueService;

    public AdminLeagueController(LeagueService leagueService) {
        this.leagueService = leagueService;
    }

    @PostMapping
    @Operation(summary = "Create a new league season")
    public ResponseEntity<ApiResponse<LeagueResponse>> createLeague(
            @Valid @RequestBody CreateLeagueRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(leagueService.createLeague(request, userDetails.getUsername())));
    }

    @GetMapping
    @Operation(summary = "List all leagues (paginated, filterable)")
    public ResponseEntity<ApiResponse<PagedResponse<LeagueResponse>>> getAllLeagues(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                leagueService.getLeagues(null, search, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get league detail")
    public ResponseEntity<ApiResponse<LeagueResponse>> getLeagueById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(leagueService.getLeagueById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update league info")
    public ResponseEntity<ApiResponse<LeagueResponse>> updateLeague(
            @PathVariable Long id, @Valid @RequestBody CreateLeagueRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(leagueService.updateLeague(id, request)));
    }

    @PostMapping("/{id}/teams")
    @Operation(summary = "Add teams to this league season")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> addTeams(
            @PathVariable Long id, @Valid @RequestBody AddTeamsToLeagueRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(leagueService.addTeams(id, request)));
    }

    @DeleteMapping("/{id}/teams/{teamId}")
    @Operation(summary = "Remove a team from a league (before it starts)")
    public ResponseEntity<ApiResponse<Void>> removeTeam(@PathVariable Long id, @PathVariable Long teamId) {
        leagueService.removeTeam(id, teamId);
        return ResponseEntity.ok(ApiResponse.ok("Team removed from league", null));
    }

    @PostMapping("/{id}/invites")
    @Operation(summary = "Invite users to the league")
    public ResponseEntity<ApiResponse<Void>> inviteUsers(
            @PathVariable Long id, @Valid @RequestBody InviteUsersRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        leagueService.inviteUsers(id, request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok("Invites sent", null));
    }

    @PutMapping("/{id}/close")
    @Operation(summary = "Close league — makes it permanently read-only")
    public ResponseEntity<ApiResponse<LeagueResponse>> closeLeague(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(leagueService.closeLeague(id)));
    }
}
