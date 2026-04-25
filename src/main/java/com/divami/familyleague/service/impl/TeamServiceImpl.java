package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.AddPlayerRequest;
import com.divami.familyleague.dto.request.CreateTeamRequest;
import com.divami.familyleague.dto.request.UpdateTeamRequest;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.PlayerResponse;
import com.divami.familyleague.dto.response.TeamResponse;
import com.divami.familyleague.entity.Player;
import com.divami.familyleague.entity.Sport;
import com.divami.familyleague.entity.Team;
import com.divami.familyleague.exception.ResourceNotFoundException;
import com.divami.familyleague.repository.PlayerRepository;
import com.divami.familyleague.repository.SportRepository;
import com.divami.familyleague.repository.TeamRepository;
import com.divami.familyleague.service.TeamService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@Transactional
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final SportRepository sportRepository;
    private final PlayerRepository playerRepository;

    public TeamServiceImpl(TeamRepository teamRepository, SportRepository sportRepository,
                           PlayerRepository playerRepository) {
        this.teamRepository = teamRepository;
        this.sportRepository = sportRepository;
        this.playerRepository = playerRepository;
    }

    @Override
    public TeamResponse createTeam(CreateTeamRequest request) {
        Sport sport = sportRepository.findById(request.getSportId())
                .orElseThrow(() -> new ResourceNotFoundException("Sport", request.getSportId()));

        Team team = Team.builder()
                .sport(sport)
                .name(request.getName())
                .shortCode(request.getShortCode())
                .logoUrl(request.getLogoUrl())
                .isActive(true)
                .build();

        return toResponse(teamRepository.save(team));
    }

    @Override
    public TeamResponse updateTeam(Long id, UpdateTeamRequest request) {
        Team team = findActiveTeam(id);

        if (request.getName() != null) team.setName(request.getName());
        if (request.getShortCode() != null) team.setShortCode(request.getShortCode());
        if (request.getLogoUrl() != null) team.setLogoUrl(request.getLogoUrl());

        return toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TeamResponse> getAllTeams(String search, Pageable pageable) {
        Page<Team> page = teamRepository.findAllActiveWithSearch(search, pageable);
        return toPagedResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponse getTeamById(Long id) {
        return toResponse(findActiveTeam(id));
    }

    @Override
    public PlayerResponse addPlayer(Long teamId, AddPlayerRequest request) {
        Team team = findActiveTeam(teamId);

        Player player = Player.builder()
                .team(team)
                .name(request.getName())
                .position(request.getPosition())
                .isActive(true)
                .build();

        return toPlayerResponse(playerRepository.save(player));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PlayerResponse> getPlayers(Long teamId, Pageable pageable) {
        Page<Player> page = playerRepository.findByTeamIdAndDeletedAtIsNull(teamId, pageable);
        return PagedResponse.<PlayerResponse>builder()
                .content(page.getContent().stream().map(this::toPlayerResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    @Override
    public void deletePlayer(Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));
        player.setDeletedAt(LocalDateTime.now());
        playerRepository.save(player);
    }

    @Override
    public PlayerResponse updatePlayer(Long playerId, AddPlayerRequest request) {
        Player player = playerRepository.findById(playerId)
                .filter(p -> p.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));

        if (request.getName() != null) player.setName(request.getName());
        if (request.getPosition() != null) player.setPosition(request.getPosition());

        return toPlayerResponse(playerRepository.save(player));
    }

    private Team findActiveTeam(Long id) {
        return teamRepository.findById(id)
                .filter(t -> t.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));
    }

    private TeamResponse toResponse(Team team) {
        return TeamResponse.builder()
                .id(team.getId())
                .sportId(team.getSport().getId())
                .sportName(team.getSport().getName())
                .name(team.getName())
                .shortCode(team.getShortCode())
                .logoUrl(team.getLogoUrl())
                .isActive(team.getIsActive())
                .build();
    }

    private PlayerResponse toPlayerResponse(Player player) {
        return PlayerResponse.builder()
                .id(player.getId())
                .teamId(player.getTeam().getId())
                .teamName(player.getTeam().getName())
                .name(player.getName())
                .position(player.getPosition())
                .isActive(player.getIsActive())
                .build();
    }

    private PagedResponse<TeamResponse> toPagedResponse(Page<Team> page) {
        return PagedResponse.<TeamResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }
}
