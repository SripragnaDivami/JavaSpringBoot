package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.FinalResultRequest;
import com.divami.familyleague.dto.request.MatchResultRequest;
import com.divami.familyleague.dto.request.UpdateStandingsRequest;
import com.divami.familyleague.dto.response.LeagueStandingResponse;
import com.divami.familyleague.dto.response.MatchResultResponse;

import java.util.List;

/**
 * Handles admin operations for publishing match results and updating standings.
 *
 * Publishing a result (or correcting one) triggers the async scoring job which:
 * 1. Calculates/updates PredictionScore rows for all predictions on that match.
 * 2. Recalculates Leaderboard entries for all league members.
 * 3. Sends an email alert to the admin confirming recalculation is complete.
 */
public interface ResultService {

    /**
     * Publishes a new match result.
     * After persisting the result the async scoring job is dispatched.
     */
    MatchResultResponse publishResult(Long matchId, MatchResultRequest request, String adminUsername);

    /**
     * Corrects an already-published result.
     * Triggers a full re-calculation of affected PredictionScore and Leaderboard rows.
     */
    MatchResultResponse correctResult(Long matchId, MatchResultRequest request, String adminUsername);

    /** Replaces the real-world league standings table (called after each match result). */
    List<LeagueStandingResponse> updateStandings(Long leagueId, UpdateStandingsRequest request);

    /** Submits final league finishing positions, triggers final leaderboard scoring. */
    List<LeagueStandingResponse> submitFinalResult(Long leagueId, FinalResultRequest request);

    /** Returns current standings for a league. */
    List<LeagueStandingResponse> getStandings(Long leagueId);
}
