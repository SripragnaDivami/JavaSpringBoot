package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.AddTeamsToLeagueRequest;
import com.divami.familyleague.dto.request.CreateLeagueRequest;
import com.divami.familyleague.dto.request.InviteUsersRequest;
import com.divami.familyleague.dto.response.InviteResponse;
import com.divami.familyleague.dto.response.LeagueResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.TeamResponse;
import com.divami.familyleague.entity.enums.LeagueStatus;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Core service for league lifecycle management (admin) and league browsing (users).
 *
 * Invariants enforced here:
 * - CLOSED leagues cannot be modified by anyone.
 * - Teams can only be removed before the league transitions to ACTIVE.
 * - League predictions lock 4 hours before the first scheduled match.
 */
public interface LeagueService {

    // ---- Admin operations ----

    LeagueResponse createLeague(CreateLeagueRequest request, String adminUsername);

    LeagueResponse updateLeague(Long id, CreateLeagueRequest request);

    /** Adds one or more teams to the league's participating teams list. */
    List<TeamResponse> addTeams(Long leagueId, AddTeamsToLeagueRequest request);

    /** Removes a team from a league — only allowed before the league becomes ACTIVE. */
    void removeTeam(Long leagueId, Long teamId);

    /** Sends league invites to the specified users. Skips already-invited users. */
    void inviteUsers(Long leagueId, InviteUsersRequest request, String adminUsername);

    /** Permanently closes a league — no further writes are allowed after this call. */
    LeagueResponse closeLeague(Long leagueId);

    // ---- User operations ----

    /** Paginated list of leagues visible to users with optional search and status filter. */
    PagedResponse<LeagueResponse> getLeagues(LeagueStatus status, String search, Pageable pageable);

    LeagueResponse getLeagueById(Long id);

    List<TeamResponse> getLeagueTeams(Long leagueId);

    /** Joins the user as a league member (self-join). */
    void joinLeague(Long leagueId, String username);

    /** Returns all leagues the user has joined and is ACTIVE in. */
    PagedResponse<LeagueResponse> getMyLeagues(String username, Pageable pageable);

    /** Returns pending invites for the calling user. */
    PagedResponse<InviteResponse> getMyInvites(String username, Pageable pageable);

    /** Accepts or declines a pending invite. */
    InviteResponse respondToInvite(Long inviteId, boolean accept, String username);
}
