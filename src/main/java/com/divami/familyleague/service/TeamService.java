package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.AddPlayerRequest;
import com.divami.familyleague.dto.request.CreateTeamRequest;
import com.divami.familyleague.dto.request.UpdateTeamRequest;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.PlayerResponse;
import com.divami.familyleague.dto.response.TeamResponse;
import org.springframework.data.domain.Pageable;

/**
 * Admin-only service for managing teams and their players.
 * Teams are sport-scoped but league-independent — the same team entity can participate
 * in multiple league seasons without duplication.
 * Deletion is always soft (sets deletedAt) to preserve historical match and prediction data.
 */
public interface TeamService {

    TeamResponse createTeam(CreateTeamRequest request);

    /** Partial update — only non-null fields in the request are applied. */
    TeamResponse updateTeam(Long id, UpdateTeamRequest request);

    /** Paginated, searchable list of all teams across all sports. */
    PagedResponse<TeamResponse> getAllTeams(String search, Pageable pageable);

    TeamResponse getTeamById(Long id);

    /** Adds a new player to the specified team. */
    PlayerResponse addPlayer(Long teamId, AddPlayerRequest request);

    /** Paginated list of active players for a team. */
    PagedResponse<PlayerResponse> getPlayers(Long teamId, Pageable pageable);

    /** Soft-deletes a player record. */
    void deletePlayer(Long playerId);

    /** Updates player name/position. */
    PlayerResponse updatePlayer(Long playerId, AddPlayerRequest request);
}
