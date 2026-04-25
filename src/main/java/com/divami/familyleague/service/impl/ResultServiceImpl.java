package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.FinalResultRequest;
import com.divami.familyleague.dto.request.MatchResultRequest;
import com.divami.familyleague.dto.request.UpdateStandingsRequest;
import com.divami.familyleague.dto.response.LeagueStandingResponse;
import com.divami.familyleague.dto.response.MatchResultResponse;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.entity.enums.MatchStatus;
import com.divami.familyleague.exception.ResourceNotFoundException;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.LeaderboardService;
import com.divami.familyleague.service.ResultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ResultServiceImpl implements ResultService {

    private static final Logger log = LoggerFactory.getLogger(ResultServiceImpl.class);

    private final MatchResultRepository matchResultRepository;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;
    private final LeagueRepository leagueRepository;
    private final LeagueStandingRepository standingRepository;
    private final LeaderboardService leaderboardService;

    public ResultServiceImpl(MatchResultRepository matchResultRepository,
                              MatchRepository matchRepository,
                              TeamRepository teamRepository,
                              PlayerRepository playerRepository,
                              UserRepository userRepository,
                              LeagueRepository leagueRepository,
                              LeagueStandingRepository standingRepository,
                              LeaderboardService leaderboardService) {
        this.matchResultRepository = matchResultRepository;
        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
        this.userRepository = userRepository;
        this.leagueRepository = leagueRepository;
        this.standingRepository = standingRepository;
        this.leaderboardService = leaderboardService;
    }

    @Override
    public MatchResultResponse publishResult(Long matchId, MatchResultRequest request, String adminUsername) {
        Match match = findActiveMatch(matchId);
        User admin = findUser(adminUsername);

        if (matchResultRepository.existsByMatchId(matchId)) {
            throw new IllegalStateException("Result already published — use PUT to correct");
        }

        MatchResult result = buildResult(match, request, admin);
        result = matchResultRepository.save(result);
        match.setStatus(MatchStatus.COMPLETED);
        matchRepository.save(match);

        log.info("Result published for match {} by admin {}", matchId, adminUsername);

        // Trigger async leaderboard recalculation
        leaderboardService.recalculateLeaderboard(match.getLeague().getId(), matchId);

        return toResponse(result);
    }

    @Override
    public MatchResultResponse correctResult(Long matchId, MatchResultRequest request, String adminUsername) {
        Match match = findActiveMatch(matchId);
        User admin = findUser(adminUsername);

        MatchResult result = matchResultRepository.findByMatchId(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("No result found for match: " + matchId));

        applyResultFields(result, match, request, admin);
        result = matchResultRepository.save(result);

        log.info("Result corrected for match {} by admin {}", matchId, adminUsername);
        leaderboardService.recalculateLeaderboard(match.getLeague().getId(), matchId);

        return toResponse(result);
    }

    @Override
    public List<LeagueStandingResponse> updateStandings(Long leagueId, UpdateStandingsRequest request) {
        // Load the league entity properly to avoid detached entity issues
        League league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> new ResourceNotFoundException("League", leagueId));

        request.getStandings().forEach(entry -> {
            Team team = teamRepository.findById(entry.getTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Team", entry.getTeamId()));

            LeagueStanding standing = standingRepository
                    .findByLeagueIdAndTeamId(leagueId, team.getId())
                    .orElseGet(() -> LeagueStanding.builder().league(league).team(team).build());

            standing.setPosition(entry.getPosition());
            standing.setPoints(entry.getPoints());
            standing.setMatchesPlayed(entry.getMatchesPlayed());
            standing.setWins(entry.getWins());
            standing.setLosses(entry.getLosses());
            standing.setTies(entry.getTies());
            standing.setUpdatedAt(LocalDateTime.now());
            standingRepository.save(standing);
        });

        return getStandings(leagueId);
    }

    @Override
    public List<LeagueStandingResponse> submitFinalResult(Long leagueId, FinalResultRequest request) {
        UpdateStandingsRequest standingsRequest = new UpdateStandingsRequest();
        standingsRequest.setStandings(request.getFinalStandings());
        return updateStandings(leagueId, standingsRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeagueStandingResponse> getStandings(Long leagueId) {
        return standingRepository.findByLeagueIdOrderByPosition(leagueId)
                .stream().map(this::toStandingResponse).collect(Collectors.toList());
    }

    // ---- Private helpers ----

    private MatchResult buildResult(Match match, MatchResultRequest request, User admin) {
        MatchResult result = new MatchResult();
        applyResultFields(result, match, request, admin);
        return result;
    }

    private void applyResultFields(MatchResult result, Match match, MatchResultRequest request, User admin) {
        result.setMatch(match);
        result.setIsTie(Boolean.TRUE.equals(request.getIsTie()));
        result.setResultNotes(request.getResultNotes());
        result.setResultDeclaredAt(LocalDateTime.now());
        result.setDeclaredBy(admin);
        result.setIsVerified(false);

        if (!result.getIsTie() && request.getWinningTeamId() != null) {
            result.setWinningTeam(teamRepository.findById(request.getWinningTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Team", request.getWinningTeamId())));
        }
        if (request.getTossWinnerTeamId() != null) {
            result.setTossWinnerTeam(teamRepository.findById(request.getTossWinnerTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Team", request.getTossWinnerTeamId())));
        }
        if (request.getPlayerOfMatchId() != null) {
            result.setPlayerOfMatch(playerRepository.findById(request.getPlayerOfMatchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Player", request.getPlayerOfMatchId())));
        }
    }

    private Match findActiveMatch(Long matchId) {
        return matchRepository.findById(matchId)
                .filter(m -> m.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Match", matchId));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    private MatchResultResponse toResponse(MatchResult r) {
        return MatchResultResponse.builder()
                .id(r.getId()).matchId(r.getMatch().getId())
                .winningTeamId(r.getWinningTeam() != null ? r.getWinningTeam().getId() : null)
                .winningTeamName(r.getWinningTeam() != null ? r.getWinningTeam().getName() : null)
                .tossWinnerTeamId(r.getTossWinnerTeam() != null ? r.getTossWinnerTeam().getId() : null)
                .tossWinnerTeamName(r.getTossWinnerTeam() != null ? r.getTossWinnerTeam().getName() : null)
                .playerOfMatchId(r.getPlayerOfMatch() != null ? r.getPlayerOfMatch().getId() : null)
                .playerOfMatchName(r.getPlayerOfMatch() != null ? r.getPlayerOfMatch().getName() : null)
                .isTie(r.getIsTie()).resultNotes(r.getResultNotes())
                .resultDeclaredAt(r.getResultDeclaredAt()).isVerified(r.getIsVerified())
                .build();
    }

    private LeagueStandingResponse toStandingResponse(LeagueStanding s) {
        return LeagueStandingResponse.builder()
                .teamId(s.getTeam().getId()).teamName(s.getTeam().getName())
                .shortCode(s.getTeam().getShortCode()).logoUrl(s.getTeam().getLogoUrl())
                .position(s.getPosition()).points(s.getPoints())
                .matchesPlayed(s.getMatchesPlayed()).wins(s.getWins())
                .losses(s.getLosses()).ties(s.getTies()).build();
    }
}
