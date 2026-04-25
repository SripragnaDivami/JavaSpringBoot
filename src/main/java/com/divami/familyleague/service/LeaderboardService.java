package com.divami.familyleague.service;

import com.divami.familyleague.dto.response.LeaderboardEntryResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.PredictionScoreResponse;
import org.springframework.data.domain.Pageable;

/**
 * Provides leaderboard and scoring data to users.
 * Leaderboard is recalculated asynchronously after each result;
 * this service only reads the pre-computed {@link com.divami.familyleague.entity.Leaderboard} rows.
 */
public interface LeaderboardService {

    /** Full leaderboard for a league, paginated and ordered by rank. */
    PagedResponse<LeaderboardEntryResponse> getLeaderboard(Long leagueId, Pageable pageable);

    /** The calling user's own rank and total score in a league. */
    LeaderboardEntryResponse getMyRank(Long leagueId, String username);

    /** Point breakdown per user for a single match — visible to all league members. */
    PagedResponse<PredictionScoreResponse> getMatchScores(Long leagueId, Long matchId, Pageable pageable);

    /**
     * Async recalculation job triggered after a result is published.
     * Re-sums all PredictionScore.totalPoints per user and re-ranks the leaderboard.
     * Sends an email notification to admin when complete.
     */
    void recalculateLeaderboard(Long leagueId, Long matchId);
}
