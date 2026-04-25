package com.divami.familyleague.controller.admin;

import com.divami.familyleague.dto.request.AddPlayerRequest;
import com.divami.familyleague.dto.request.CreateTeamRequest;
import com.divami.familyleague.dto.request.UpdateTeamRequest;
import com.divami.familyleague.dto.response.*;
import com.divami.familyleague.service.TeamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Teams & Players", description = "Manage teams and their players")
public class AdminTeamController {

    private final TeamService teamService;

    public AdminTeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping("/teams")
    @Operation(summary = "Create a new team")
    public ResponseEntity<ApiResponse<TeamResponse>> createTeam(@Valid @RequestBody CreateTeamRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(teamService.createTeam(request)));
    }

    @GetMapping("/teams")
    @Operation(summary = "List all teams (paginated, searchable)")
    public ResponseEntity<ApiResponse<PagedResponse<TeamResponse>>> getAllTeams(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                teamService.getAllTeams(search, PageRequest.of(page, size, Sort.by("name")))));
    }

    @PutMapping("/teams/{id}")
    @Operation(summary = "Update team info and logo")
    public ResponseEntity<ApiResponse<TeamResponse>> updateTeam(
            @PathVariable Long id, @Valid @RequestBody UpdateTeamRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(teamService.updateTeam(id, request)));
    }

    @PostMapping("/teams/{id}/players")
    @Operation(summary = "Add a player to a team")
    public ResponseEntity<ApiResponse<PlayerResponse>> addPlayer(
            @PathVariable Long id, @Valid @RequestBody AddPlayerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(teamService.addPlayer(id, request)));
    }

    @GetMapping("/teams/{id}/players")
    @Operation(summary = "List players in a team")
    public ResponseEntity<ApiResponse<PagedResponse<PlayerResponse>>> getPlayers(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                teamService.getPlayers(id, PageRequest.of(page, size, Sort.by("name")))));
    }

    @PutMapping("/players/{id}")
    @Operation(summary = "Update player details")
    public ResponseEntity<ApiResponse<PlayerResponse>> updatePlayer(
            @PathVariable Long id, @Valid @RequestBody AddPlayerRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(teamService.updatePlayer(id, request)));
    }

    @DeleteMapping("/players/{id}")
    @Operation(summary = "Soft-delete a player")
    public ResponseEntity<ApiResponse<Void>> deletePlayer(@PathVariable Long id) {
        teamService.deletePlayer(id);
        return ResponseEntity.ok(ApiResponse.ok("Player deleted", null));
    }
}
