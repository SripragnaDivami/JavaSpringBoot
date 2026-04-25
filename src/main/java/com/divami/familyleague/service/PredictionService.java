package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.LeaguePredictionRequest;
import com.divami.familyleague.dto.request.MatchPredictionRequest;
import com.divami.familyleague.dto.response.LeaguePredictionResponse;
import com.divami.familyleague.dto.response.MatchPredictionResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import org.springframework.data.domain.Pageable;

/**
 * Manages match-level and league-level predictions.
 *
 * Visibility rules:
 * - A user can always see their own predictions.
 * - Other users' predictions are only visible after the prediction window closes.
 *
 * Lock enforcement:
 * - Match predictions: locked 1 hour before scheduledAt.
 * - League predictions: locked 4 hours before the first match's scheduledAt.
 */
public interface PredictionService {

    // ---- Match predictions ----

    /** Submits a new match prediction. Throws PredictionLockedException if window is closed. */
    MatchPredictionResponse submitMatchPrediction(Long matchId, MatchPredictionRequest request, String username);

    /** Updates an existing match prediction. Throws PredictionLockedException if locked. */
    MatchPredictionResponse updateMatchPrediction(Long matchId, MatchPredictionRequest request, String username);

    /** Returns the calling user's prediction for a match. */
    MatchPredictionResponse getMyMatchPrediction(Long matchId, String username);

    /**
     * Returns all users' predictions for a match.
     * Only accessible after the prediction lock; predictions are masked until then.
     */
    PagedResponse<MatchPredictionResponse> getAllMatchPredictions(Long matchId, Pageable pageable);

    // ---- League predictions ----

    LeaguePredictionResponse submitLeaguePrediction(Long leagueId, LeaguePredictionRequest request, String username);

    LeaguePredictionResponse updateLeaguePrediction(Long leagueId, LeaguePredictionRequest request, String username);

    LeaguePredictionResponse getMyLeaguePrediction(Long leagueId, String username);

    /**
     * Returns all users' league predictions.
     * Only accessible after the 4-hour pre-match lock.
     */
    PagedResponse<LeaguePredictionResponse> getAllLeaguePredictions(Long leagueId, Pageable pageable);
}
