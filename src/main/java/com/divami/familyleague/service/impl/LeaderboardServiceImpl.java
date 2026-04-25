package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.response.LeaderboardEntryResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.PredictionScoreResponse;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.exception.ResourceNotFoundException;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.EmailService;
import com.divami.familyleague.service.LeaderboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class LeaderboardServiceImpl implements LeaderboardService {

    private static final Logger log = LoggerFactory.getLogger(LeaderboardServiceImpl.class);

    private final LeaderboardRepository leaderboardRepository;
    private final PredictionScoreRepository predictionScoreRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final MatchResultRepository matchResultRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final UserRepository userRepository;
    private final LeagueRepository leagueRepository;
    private final EmailService emailService;

    public LeaderboardServiceImpl(LeaderboardRepository leaderboardRepository,
                                   PredictionScoreRepository predictionScoreRepository,
                                   MatchPredictionRepository matchPredictionRepository,
                                   MatchResultRepository matchResultRepository,
                                   LeagueMemberRepository leagueMemberRepository,
                                   UserRepository userRepository,
                                   LeagueRepository leagueRepository,
                                   EmailService emailService) {
        this.leaderboardRepository = leaderboardRepository;
        this.predictionScoreRepository = predictionScoreRepository;
        this.matchPredictionRepository = matchPredictionRepository;
        this.matchResultRepository = matchResultRepository;
        this.leagueMemberRepository = leagueMemberRepository;
        this.userRepository = userRepository;
        this.leagueRepository = leagueRepository;
        this.emailService = emailService;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<LeaderboardEntryResponse> getLeaderboard(Long leagueId, Pageable pageable) {
        Page<Leaderboard> page = leaderboardRepository.findByLeagueIdOrderByRankAsc(leagueId, pageable);
        return PagedResponse.<LeaderboardEntryResponse>builder()
                .content(page.getContent().stream().map(this::toEntryResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public LeaderboardEntryResponse getMyRank(Long leagueId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        Leaderboard entry = leaderboardRepository.findByLeagueIdAndUserId(leagueId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No leaderboard entry found"));
        return toEntryResponse(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PredictionScoreResponse> getMatchScores(Long leagueId, Long matchId, Pageable pageable) {
        Page<PredictionScore> page = predictionScoreRepository.findByMatchId(matchId, pageable);
        return PagedResponse.<PredictionScoreResponse>builder()
                .content(page.getContent().stream().map(this::toScoreResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    /**
     * Async job that:
     * 1. Fetches the published result for {@code matchId}.
     * 2. Creates or updates a {@link PredictionScore} for each locked prediction.
     * 3. Recalculates total_points and rank for each league member in {@link Leaderboard}.
     * 4. Emails the admin a completion alert.
     */
    @Override
    @Async("taskExecutor")
    @Transactional
    public void recalculateLeaderboard(Long leagueId, Long matchId) {
        log.info("Starting leaderboard recalculation for league={} match={}", leagueId, matchId);

        MatchResult result = matchResultRepository.findByMatchId(matchId).orElse(null);
        if (result == null) {
            log.warn("No result found for match {} — skipping recalculation", matchId);
            return;
        }

        // Score each prediction for this match
        List<MatchPrediction> predictions = matchPredictionRepository.findByMatchId(matchId, Pageable.unpaged()).getContent();

        for (MatchPrediction prediction : predictions) {
            scoreMatchPrediction(prediction, result);
        }

        // Recalculate totals and ranks for all league members
        List<Leaderboard> entries = leaderboardRepository.findByLeagueIdOrderByTotalPointsDesc(leagueId);
        AtomicInteger rank = new AtomicInteger(1);

        for (Leaderboard entry : entries) {
            Integer total = predictionScoreRepository.sumTotalPointsByUserIdAndLeagueId(
                    entry.getUser().getId(), leagueId);
            entry.setTotalPoints(total != null ? total : 0);
            entry.setRank(rank.getAndIncrement());
            entry.setLastUpdatedAt(LocalDateTime.now());
            leaderboardRepository.save(entry);
        }

        log.info("Leaderboard recalculation complete for league={}", leagueId);

        // Notify admin
        leagueRepository.findById(leagueId).ifPresent(league ->
                emailService.sendLeaderboardUpdateAlert("admin", leagueId));
    }

    // ---- Private helpers ----

    private void scoreMatchPrediction(MatchPrediction prediction, MatchResult result) {
        int winnerPts = 0;
        int tossPts = 0;
        int potmPts = 0;

        // Winner points: tie counts as correct if user predicted either team
        if (Boolean.TRUE.equals(result.getIsTie())) {
            winnerPts = 1;
        } else if (result.getWinningTeam() != null && prediction.getPredictedWinner() != null
                && result.getWinningTeam().getId().equals(prediction.getPredictedWinner().getId())) {
            winnerPts = 1;
        }

        // Toss points
        if (result.getTossWinnerTeam() != null && prediction.getPredictedTossWinner() != null
                && result.getTossWinnerTeam().getId().equals(prediction.getPredictedTossWinner().getId())) {
            tossPts = 1;
        }

        // POTM points
        if (result.getPlayerOfMatch() != null && prediction.getPredictedPlayerOfMatch() != null
                && result.getPlayerOfMatch().getId().equals(prediction.getPredictedPlayerOfMatch().getId())) {
            potmPts = 1;
        }

        final int finalWinner = winnerPts, finalToss = tossPts, finalPotm = potmPts;
        PredictionScore score = PredictionScore.builder()
                .matchPrediction(prediction)
                .match(prediction.getMatch())
                .user(prediction.getUser())
                .winnerPoints(finalWinner)
                .tossPoints(finalToss)
                .potmPoints(finalPotm)
                .totalPoints(finalWinner + finalToss + finalPotm)
                .calculatedAt(LocalDateTime.now())
                .build();

        predictionScoreRepository.save(score);

        // Ensure a leaderboard entry exists for this user in this league
        Long leagueId = prediction.getMatch().getLeague().getId();
        leaderboardRepository.findByLeagueIdAndUserId(leagueId, prediction.getUser().getId())
                .orElseGet(() -> leaderboardRepository.save(Leaderboard.builder()
                        .league(prediction.getMatch().getLeague())
                        .user(prediction.getUser())
                        .totalPoints(0).rank(0).matchesPredicted(0)
                        .build()));
    }

    private LeaderboardEntryResponse toEntryResponse(Leaderboard lb) {
        return LeaderboardEntryResponse.builder()
                .userId(lb.getUser().getId())
                .displayName(lb.getUser().getDisplayName())
                .avatarUrl(lb.getUser().getAvatarUrl())
                .rank(lb.getRank()).totalPoints(lb.getTotalPoints())
                .matchesPredicted(lb.getMatchesPredicted()).build();
    }

    private PredictionScoreResponse toScoreResponse(PredictionScore ps) {
        return PredictionScoreResponse.builder()
                .id(ps.getId()).userId(ps.getUser().getId())
                .username(ps.getUser().getUsername()).matchId(ps.getMatch().getId())
                .winnerPoints(ps.getWinnerPoints()).tossPoints(ps.getTossPoints())
                .potmPoints(ps.getPotmPoints()).totalPoints(ps.getTotalPoints())
                .calculatedAt(ps.getCalculatedAt()).build();
    }
}
