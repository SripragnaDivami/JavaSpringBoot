package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.CreateMatchRequest;
import com.divami.familyleague.dto.request.UpdateMatchRequest;
import com.divami.familyleague.dto.response.MatchResponse;
import com.divami.familyleague.dto.response.MatchResultResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.TeamResponse;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.entity.enums.LeagueStatus;
import com.divami.familyleague.entity.enums.MatchStatus;
import com.divami.familyleague.exception.LeagueClosedException;
import com.divami.familyleague.exception.ResourceNotFoundException;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.MatchService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@Transactional
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final MatchResultRepository matchResultRepository;

    public MatchServiceImpl(MatchRepository matchRepository, LeagueRepository leagueRepository,
                            TeamRepository teamRepository, UserRepository userRepository,
                            MatchResultRepository matchResultRepository) {
        this.matchRepository = matchRepository;
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.matchResultRepository = matchResultRepository;
    }

    @Override
    public MatchResponse createMatch(Long leagueId, CreateMatchRequest request, String adminUsername) {
        League league = findOpenLeague(leagueId);

        Team homeTeam = findActiveTeam(request.getHomeTeamId());
        Team awayTeam = findActiveTeam(request.getAwayTeamId());
        User admin = findUser(adminUsername);

        // Prediction window closes 1 hour before the match starts
        LocalDateTime lockAt = request.getScheduledAt().minusHours(1);

        Match match = Match.builder()
                .league(league)
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .scheduledAt(request.getScheduledAt())
                .predictionLockAt(lockAt)
                .venue(request.getVenue())
                .status(MatchStatus.SCHEDULED)
                .createdBy(admin.getId())
                .build();

        return toResponse(matchRepository.save(match));
    }

    @Override
    public MatchResponse updateMatch(Long matchId, UpdateMatchRequest request) {
        Match match = findActiveMatch(matchId);
        findOpenLeague(match.getLeague().getId());

        if (request.getScheduledAt() != null) {
            match.setScheduledAt(request.getScheduledAt());
            match.setPredictionLockAt(request.getScheduledAt().minusHours(1));
        }
        if (request.getVenue() != null) {
            match.setVenue(request.getVenue());
        }

        return toResponse(matchRepository.save(match));
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResponse getMatchById(Long matchId) {
        return toResponse(findActiveMatch(matchId));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<MatchResponse> getMatchesByLeague(Long leagueId, Pageable pageable) {
        Page<Match> page = matchRepository.findByLeagueIdAndDeletedAtIsNull(leagueId, pageable);
        return PagedResponse.<MatchResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    private League findOpenLeague(Long leagueId) {
        League league = leagueRepository.findById(leagueId)
                .filter(l -> l.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("League", leagueId));
        if (league.getStatus() == LeagueStatus.CLOSED) {
            throw new LeagueClosedException(leagueId);
        }
        return league;
    }

    private Match findActiveMatch(Long matchId) {
        return matchRepository.findById(matchId)
                .filter(m -> m.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Match", matchId));
    }

    private Team findActiveTeam(Long teamId) {
        return teamRepository.findById(teamId)
                .filter(t -> t.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));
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

    private MatchResponse toResponse(Match match) {
        MatchResponse.MatchResponseBuilder builder = MatchResponse.builder()
                .id(match.getId())
                .leagueId(match.getLeague().getId())
                .leagueName(match.getLeague().getName())
                .homeTeam(toTeamResponse(match.getHomeTeam()))
                .awayTeam(toTeamResponse(match.getAwayTeam()))
                .scheduledAt(match.getScheduledAt())
                .predictionLockAt(match.getPredictionLockAt())
                .venue(match.getVenue())
                .status(match.getStatus());

        matchResultRepository.findByMatchId(match.getId()).ifPresent(result ->
                builder.result(MatchResultResponse.builder()
                        .id(result.getId())
                        .matchId(match.getId())
                        .winningTeamId(result.getWinningTeam() != null ? result.getWinningTeam().getId() : null)
                        .winningTeamName(result.getWinningTeam() != null ? result.getWinningTeam().getName() : null)
                        .tossWinnerTeamId(result.getTossWinnerTeam() != null ? result.getTossWinnerTeam().getId() : null)
                        .tossWinnerTeamName(result.getTossWinnerTeam() != null ? result.getTossWinnerTeam().getName() : null)
                        .playerOfMatchId(result.getPlayerOfMatch() != null ? result.getPlayerOfMatch().getId() : null)
                        .playerOfMatchName(result.getPlayerOfMatch() != null ? result.getPlayerOfMatch().getName() : null)
                        .isTie(result.getIsTie())
                        .resultNotes(result.getResultNotes())
                        .resultDeclaredAt(result.getResultDeclaredAt())
                        .isVerified(result.getIsVerified())
                        .build()));

        return builder.build();
    }
}
