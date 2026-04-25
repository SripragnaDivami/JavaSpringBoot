package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.LeaguePredictionRequest;
import com.divami.familyleague.dto.request.MatchPredictionRequest;
import com.divami.familyleague.dto.response.LeaguePredictionResponse;
import com.divami.familyleague.dto.response.MatchPredictionResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.exception.PredictionLockedException;
import com.divami.familyleague.exception.ResourceNotFoundException;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.PredictionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PredictionServiceImpl implements PredictionService {

    private final MatchPredictionRepository matchPredictionRepository;
    private final LeaguePredictionRepository leaguePredictionRepository;
    private final LeaguePredictionRankRepository rankRepository;
    private final MatchRepository matchRepository;
    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;

    public PredictionServiceImpl(MatchPredictionRepository matchPredictionRepository,
                                  LeaguePredictionRepository leaguePredictionRepository,
                                  LeaguePredictionRankRepository rankRepository,
                                  MatchRepository matchRepository,
                                  LeagueRepository leagueRepository,
                                  TeamRepository teamRepository,
                                  PlayerRepository playerRepository,
                                  UserRepository userRepository) {
        this.matchPredictionRepository = matchPredictionRepository;
        this.leaguePredictionRepository = leaguePredictionRepository;
        this.rankRepository = rankRepository;
        this.matchRepository = matchRepository;
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
        this.userRepository = userRepository;
    }

    // ---- Match predictions ----

    @Override
    public MatchPredictionResponse submitMatchPrediction(Long matchId, MatchPredictionRequest request, String username) {
        Match match = findMatch(matchId);
        enforcePredictionNotLocked(match);
        User user = findUser(username);

        if (matchPredictionRepository.findByMatchIdAndUserId(matchId, user.getId()).isPresent()) {
            throw new IllegalStateException("Prediction already exists — use PUT to update");
        }

        MatchPrediction prediction = MatchPrediction.builder()
                .match(match).user(user)
                .predictedWinner(resolveTeam(request.getPredictedWinnerId()))
                .predictedTossWinner(resolveTeam(request.getPredictedTossWinnerId()))
                .predictedPlayerOfMatch(resolvePlayer(request.getPredictedPlayerOfMatchId()))
                .submittedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isLocked(false)
                .build();

        return toMatchPredictionResponse(matchPredictionRepository.save(prediction), true);
    }

    @Override
    public MatchPredictionResponse updateMatchPrediction(Long matchId, MatchPredictionRequest request, String username) {
        Match match = findMatch(matchId);
        enforcePredictionNotLocked(match);
        User user = findUser(username);

        MatchPrediction prediction = matchPredictionRepository.findByMatchIdAndUserId(matchId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Prediction not found for this match"));

        if (Boolean.TRUE.equals(prediction.getIsLocked())) {
            throw new PredictionLockedException("Cannot update a locked prediction");
        }

        if (request.getPredictedWinnerId() != null)
            prediction.setPredictedWinner(resolveTeam(request.getPredictedWinnerId()));
        if (request.getPredictedTossWinnerId() != null)
            prediction.setPredictedTossWinner(resolveTeam(request.getPredictedTossWinnerId()));
        if (request.getPredictedPlayerOfMatchId() != null)
            prediction.setPredictedPlayerOfMatch(resolvePlayer(request.getPredictedPlayerOfMatchId()));

        prediction.setUpdatedAt(LocalDateTime.now());
        return toMatchPredictionResponse(matchPredictionRepository.save(prediction), true);
    }

    @Override
    @Transactional(readOnly = true)
    public MatchPredictionResponse getMyMatchPrediction(Long matchId, String username) {
        User user = findUser(username);
        MatchPrediction prediction = matchPredictionRepository.findByMatchIdAndUserId(matchId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No prediction found for this match"));
        return toMatchPredictionResponse(prediction, true);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<MatchPredictionResponse> getAllMatchPredictions(Long matchId, Pageable pageable) {
        Match match = findMatch(matchId);
        boolean windowClosed = LocalDateTime.now().isAfter(match.getPredictionLockAt());

        Page<MatchPrediction> page = matchPredictionRepository.findByMatchId(matchId, pageable);
        return PagedResponse.<MatchPredictionResponse>builder()
                .content(page.getContent().stream()
                        .map(p -> toMatchPredictionResponse(p, windowClosed))
                        .collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    // ---- League predictions ----

    @Override
    public LeaguePredictionResponse submitLeaguePrediction(Long leagueId, LeaguePredictionRequest request, String username) {
        League league = findLeague(leagueId);
        User user = findUser(username);

        LocalDateTime lockAt = computeLeagueLockAt(leagueId);
        if (lockAt != null && LocalDateTime.now().isAfter(lockAt)) {
            throw new PredictionLockedException("League prediction window is closed");
        }
        if (leaguePredictionRepository.findByLeagueIdAndUserId(leagueId, user.getId()).isPresent()) {
            throw new IllegalStateException("League prediction already exists — use PUT to update");
        }
        if (request.getRankedTeamIds().size() != league.getTotalTeams()) {
            throw new IllegalArgumentException("Must rank exactly " + league.getTotalTeams() + " teams");
        }

        LeaguePrediction prediction = LeaguePrediction.builder()
                .league(league).user(user).isLocked(false)
                .submittedAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .lockAt(lockAt).build();
        prediction = leaguePredictionRepository.save(prediction);

        List<LeaguePredictionRank> ranks = buildRanks(prediction, request.getRankedTeamIds());
        prediction.setRanks(ranks);
        return toLeaguePredictionResponse(leaguePredictionRepository.save(prediction));
    }

    @Override
    public LeaguePredictionResponse updateLeaguePrediction(Long leagueId, LeaguePredictionRequest request, String username) {
        User user = findUser(username);
        League league = findLeague(leagueId);

        LeaguePrediction prediction = leaguePredictionRepository.findByLeagueIdAndUserId(leagueId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("League prediction not found"));

        if (Boolean.TRUE.equals(prediction.getIsLocked())) {
            throw new PredictionLockedException("League prediction is locked");
        }
        if (request.getRankedTeamIds().size() != league.getTotalTeams()) {
            throw new IllegalArgumentException("Must rank exactly " + league.getTotalTeams() + " teams");
        }

        prediction.getRanks().clear();
        prediction.getRanks().addAll(buildRanks(prediction, request.getRankedTeamIds()));
        prediction.setUpdatedAt(LocalDateTime.now());
        return toLeaguePredictionResponse(leaguePredictionRepository.save(prediction));
    }

    @Override
    @Transactional(readOnly = true)
    public LeaguePredictionResponse getMyLeaguePrediction(Long leagueId, String username) {
        User user = findUser(username);
        LeaguePrediction prediction = leaguePredictionRepository.findByLeagueIdAndUserId(leagueId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("League prediction not found"));
        return toLeaguePredictionResponse(prediction);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<LeaguePredictionResponse> getAllLeaguePredictions(Long leagueId, Pageable pageable) {
        LocalDateTime lockAt = computeLeagueLockAt(leagueId);
        boolean windowClosed = lockAt != null && LocalDateTime.now().isAfter(lockAt);

        if (!windowClosed) {
            return PagedResponse.<LeaguePredictionResponse>builder()
                    .content(List.of()).currentPage(0).pageSize(0)
                    .totalElements(0).totalPages(0).last(true).build();
        }

        Page<LeaguePrediction> page = leaguePredictionRepository.findByLeagueId(leagueId, pageable);
        return PagedResponse.<LeaguePredictionResponse>builder()
                .content(page.getContent().stream().map(this::toLeaguePredictionResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    // ---- Private helpers ----

    private void enforcePredictionNotLocked(Match match) {
        if (LocalDateTime.now().isAfter(match.getPredictionLockAt())) {
            throw new PredictionLockedException("Prediction window for this match is closed");
        }
    }

    private LocalDateTime computeLeagueLockAt(Long leagueId) {
        return matchRepository.findFirstByLeagueIdOrderByScheduledAt(leagueId)
                .map(m -> m.getScheduledAt().minusHours(4))
                .orElse(null);
    }

    private List<LeaguePredictionRank> buildRanks(LeaguePrediction prediction, List<Long> rankedTeamIds) {
        List<LeaguePredictionRank> ranks = new ArrayList<>();
        for (int i = 0; i < rankedTeamIds.size(); i++) {
            Long teamId = rankedTeamIds.get(i);
            Team team = teamRepository.findById(teamId)
                    .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));
            ranks.add(LeaguePredictionRank.builder()
                    .leaguePrediction(prediction).team(team).predictedPosition(i + 1).build());
        }
        return rankRepository.saveAll(ranks);
    }

    private Team resolveTeam(Long id) {
        if (id == null) return null;
        return teamRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Team", id));
    }

    private Player resolvePlayer(Long id) {
        if (id == null) return null;
        return playerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Player", id));
    }

    private Match findMatch(Long id) {
        return matchRepository.findById(id).filter(m -> m.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Match", id));
    }

    private League findLeague(Long id) {
        return leagueRepository.findById(id).filter(l -> l.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("League", id));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    /** Masks prediction details if the window is still open (head-to-head visibility rule). */
    private MatchPredictionResponse toMatchPredictionResponse(MatchPrediction p, boolean showDetails) {
        MatchPredictionResponse.MatchPredictionResponseBuilder b = MatchPredictionResponse.builder()
                .id(p.getId()).matchId(p.getMatch().getId())
                .userId(p.getUser().getId()).username(p.getUser().getUsername())
                .submittedAt(p.getSubmittedAt()).updatedAt(p.getUpdatedAt())
                .isLocked(p.getIsLocked());

        if (showDetails) {
            if (p.getPredictedWinner() != null)
                b.predictedWinnerId(p.getPredictedWinner().getId())
                 .predictedWinnerName(p.getPredictedWinner().getName());
            if (p.getPredictedTossWinner() != null)
                b.predictedTossWinnerId(p.getPredictedTossWinner().getId())
                 .predictedTossWinnerName(p.getPredictedTossWinner().getName());
            if (p.getPredictedPlayerOfMatch() != null)
                b.predictedPlayerOfMatchId(p.getPredictedPlayerOfMatch().getId())
                 .predictedPlayerOfMatchName(p.getPredictedPlayerOfMatch().getName());
        }
        return b.build();
    }

    private LeaguePredictionResponse toLeaguePredictionResponse(LeaguePrediction p) {
        List<LeaguePredictionResponse.RankedTeamResponse> rankedTeams = p.getRanks().stream()
                .sorted((a, b) -> a.getPredictedPosition() - b.getPredictedPosition())
                .map(r -> LeaguePredictionResponse.RankedTeamResponse.builder()
                        .teamId(r.getTeam().getId()).teamName(r.getTeam().getName())
                        .shortCode(r.getTeam().getShortCode())
                        .predictedPosition(r.getPredictedPosition()).build())
                .collect(Collectors.toList());

        return LeaguePredictionResponse.builder()
                .id(p.getId()).leagueId(p.getLeague().getId())
                .userId(p.getUser().getId()).username(p.getUser().getUsername())
                .isLocked(p.getIsLocked()).submittedAt(p.getSubmittedAt())
                .updatedAt(p.getUpdatedAt()).lockAt(p.getLockAt())
                .rankedTeams(rankedTeams).build();
    }
}
