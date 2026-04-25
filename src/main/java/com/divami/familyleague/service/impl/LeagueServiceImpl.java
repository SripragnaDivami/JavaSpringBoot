package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.AddTeamsToLeagueRequest;
import com.divami.familyleague.dto.request.CreateLeagueRequest;
import com.divami.familyleague.dto.request.InviteUsersRequest;
import com.divami.familyleague.dto.response.*;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.entity.enums.*;
import com.divami.familyleague.exception.*;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.LeagueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeagueServiceImpl implements LeagueService {

    private static final Logger log = LoggerFactory.getLogger(LeagueServiceImpl.class);

    private final LeagueRepository leagueRepository;
    private final LeagueTeamRepository leagueTeamRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final LeagueInviteRepository leagueInviteRepository;
    private final SportRepository sportRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public LeagueServiceImpl(LeagueRepository leagueRepository,
                              LeagueTeamRepository leagueTeamRepository,
                              LeagueMemberRepository leagueMemberRepository,
                              LeagueInviteRepository leagueInviteRepository,
                              SportRepository sportRepository,
                              TeamRepository teamRepository,
                              UserRepository userRepository) {
        this.leagueRepository = leagueRepository;
        this.leagueTeamRepository = leagueTeamRepository;
        this.leagueMemberRepository = leagueMemberRepository;
        this.leagueInviteRepository = leagueInviteRepository;
        this.sportRepository = sportRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    @Override
    public LeagueResponse createLeague(CreateLeagueRequest request, String adminUsername) {
        Sport sport = sportRepository.findById(request.getSportId())
                .orElseThrow(() -> new ResourceNotFoundException("Sport", request.getSportId()));

        League league = League.builder()
                .sport(sport).name(request.getName())
                .season(request.getSeason()).description(request.getDescription())
                .totalTeams(request.getTotalTeams()).status(LeagueStatus.UPCOMING)
                .build();

        return toResponse(leagueRepository.save(league));
    }

    @Override
    public LeagueResponse updateLeague(Long id, CreateLeagueRequest request) {
        League league = findOpenLeague(id);
        league.setName(request.getName());
        league.setSeason(request.getSeason());
        league.setDescription(request.getDescription());
        league.setTotalTeams(request.getTotalTeams());
        return toResponse(leagueRepository.save(league));
    }

    @Override
    public List<TeamResponse> addTeams(Long leagueId, AddTeamsToLeagueRequest request) {
        League league = findOpenLeague(leagueId);

        return request.getTeamIds().stream().map(teamId -> {
            Team team = teamRepository.findById(teamId)
                    .filter(t -> t.getDeletedAt() == null)
                    .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));

            if (!leagueTeamRepository.existsByLeagueIdAndTeamId(leagueId, teamId)) {
                LeagueTeam lt = LeagueTeam.builder().league(league).team(team).build();
                leagueTeamRepository.save(lt);
            }
            return toTeamResponse(team);
        }).collect(Collectors.toList());
    }

    @Override
    public void removeTeam(Long leagueId, Long teamId) {
        League league = findOpenLeague(leagueId);
        if (league.getStatus() == LeagueStatus.ACTIVE) {
            throw new IllegalStateException("Teams cannot be removed from an ACTIVE league");
        }
        LeagueTeam lt = leagueTeamRepository.findByLeagueIdAndTeamId(leagueId, teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not in league: " + teamId));
        leagueTeamRepository.delete(lt);
    }

    @Override
    public void inviteUsers(Long leagueId, InviteUsersRequest request, String adminUsername) {
        League league = findOpenLeague(leagueId);
        User admin = findUser(adminUsername);

        request.getUserIds().forEach(userId -> {
            if (!leagueInviteRepository.existsByLeagueIdAndInvitedUserIdAndStatus(
                    leagueId, userId, InviteStatus.PENDING)) {
                User target = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User", userId));
                LeagueInvite invite = LeagueInvite.builder()
                        .league(league).invitedBy(admin).invitedUser(target)
                        .status(InviteStatus.PENDING).build();
                leagueInviteRepository.save(invite);
            }
        });
    }

    @Override
    public LeagueResponse closeLeague(Long leagueId) {
        League league = leagueRepository.findById(leagueId)
                .filter(l -> l.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("League", leagueId));
        league.setStatus(LeagueStatus.CLOSED);
        log.info("League closed: {}", leagueId);
        return toResponse(leagueRepository.save(league));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<LeagueResponse> getLeagues(LeagueStatus status, String search, Pageable pageable) {
        Page<League> page = leagueRepository.findAllWithFilters(status, search, pageable);
        return toPagedResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public LeagueResponse getLeagueById(Long id) {
        League league = leagueRepository.findById(id)
                .filter(l -> l.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("League", id));
        List<TeamResponse> teams = leagueTeamRepository.findByLeagueId(id)
                .stream().map(lt -> toTeamResponse(lt.getTeam())).collect(Collectors.toList());
        LeagueResponse response = toResponse(league);
        response.setTeams(teams);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamResponse> getLeagueTeams(Long leagueId) {
        return leagueTeamRepository.findByLeagueId(leagueId)
                .stream().map(lt -> toTeamResponse(lt.getTeam())).collect(Collectors.toList());
    }

    @Override
    public void joinLeague(Long leagueId, String username) {
        League league = leagueRepository.findById(leagueId)
                .filter(l -> l.getDeletedAt() == null && l.getStatus() != LeagueStatus.CLOSED)
                .orElseThrow(() -> new ResourceNotFoundException("League", leagueId));
        User user = findUser(username);

        if (leagueMemberRepository.existsByLeagueIdAndUserId(leagueId, user.getId())) {
            throw new DuplicateResourceException("Already a member of this league");
        }
        leagueMemberRepository.save(LeagueMember.builder()
                .league(league).user(user).status(MemberStatus.ACTIVE).build());
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<LeagueResponse> getMyLeagues(String username, Pageable pageable) {
        User user = findUser(username);
        Page<LeagueMember> page = leagueMemberRepository.findByUserIdAndStatus(
                user.getId(), MemberStatus.ACTIVE, pageable);
        return PagedResponse.<LeagueResponse>builder()
                .content(page.getContent().stream().map(m -> toResponse(m.getLeague())).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<InviteResponse> getMyInvites(String username, Pageable pageable) {
        User user = findUser(username);
        Page<LeagueInvite> page = leagueInviteRepository.findByInvitedUserIdAndStatus(
                user.getId(), InviteStatus.PENDING, pageable);
        return PagedResponse.<InviteResponse>builder()
                .content(page.getContent().stream().map(this::toInviteResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    @Override
    public InviteResponse respondToInvite(Long inviteId, boolean accept, String username) {
        User user = findUser(username);
        LeagueInvite invite = leagueInviteRepository.findById(inviteId)
                .orElseThrow(() -> new ResourceNotFoundException("Invite", inviteId));

        if (!invite.getInvitedUser().getId().equals(user.getId())) {
            throw new IllegalStateException("This invite does not belong to you");
        }
        if (invite.getStatus() != InviteStatus.PENDING) {
            throw new IllegalStateException("Invite has already been responded to");
        }

        invite.setStatus(accept ? InviteStatus.ACCEPTED : InviteStatus.DECLINED);
        invite.setRespondedAt(java.time.LocalDateTime.now());
        leagueInviteRepository.save(invite);

        if (accept) {
            leagueMemberRepository.save(LeagueMember.builder()
                    .league(invite.getLeague()).user(user).status(MemberStatus.ACTIVE).build());
        }

        return toInviteResponse(invite);
    }

    // ---- Private helpers ----

    private League findOpenLeague(Long leagueId) {
        League league = leagueRepository.findById(leagueId)
                .filter(l -> l.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("League", leagueId));
        if (league.getStatus() == LeagueStatus.CLOSED) {
            throw new LeagueClosedException(leagueId);
        }
        return league;
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    private TeamResponse toTeamResponse(Team team) {
        return TeamResponse.builder()
                .id(team.getId()).sportId(team.getSport().getId())
                .sportName(team.getSport().getName()).name(team.getName())
                .shortCode(team.getShortCode()).logoUrl(team.getLogoUrl())
                .isActive(team.getIsActive()).build();
    }

    private LeagueResponse toResponse(League league) {
        return LeagueResponse.builder()
                .id(league.getId()).sportId(league.getSport().getId())
                .sportName(league.getSport().getName()).name(league.getName())
                .season(league.getSeason()).description(league.getDescription())
                .status(league.getStatus()).totalTeams(league.getTotalTeams())
                .createdAt(league.getCreatedAt()).build();
    }

    private InviteResponse toInviteResponse(LeagueInvite invite) {
        return InviteResponse.builder()
                .id(invite.getId()).leagueId(invite.getLeague().getId())
                .leagueName(invite.getLeague().getName())
                .invitedByUserId(invite.getInvitedBy().getId())
                .invitedByUsername(invite.getInvitedBy().getUsername())
                .status(invite.getStatus()).invitedAt(invite.getInvitedAt())
                .respondedAt(invite.getRespondedAt()).build();
    }

    private PagedResponse<LeagueResponse> toPagedResponse(Page<League> page) {
        return PagedResponse.<LeagueResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }
}
