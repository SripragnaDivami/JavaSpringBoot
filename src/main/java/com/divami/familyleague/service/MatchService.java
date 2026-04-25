package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.CreateMatchRequest;
import com.divami.familyleague.dto.request.UpdateMatchRequest;
import com.divami.familyleague.dto.response.MatchResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import org.springframework.data.domain.Pageable;

/**
 * Service for match scheduling (admin) and match browsing (users).
 * On match creation the prediction lock time is automatically computed as scheduledAt - 1 hour.
 * When the first match for a league is created the league-prediction lock time is also updated.
 */
public interface MatchService {

    /** Creates a match in the league and auto-computes predictionLockAt. */
    MatchResponse createMatch(Long leagueId, CreateMatchRequest request, String adminUsername);

    /** Updates schedule/venue — recalculates predictionLockAt if scheduledAt changes. */
    MatchResponse updateMatch(Long matchId, UpdateMatchRequest request);

    MatchResponse getMatchById(Long matchId);

    /** Paginated list of all matches in a league. */
    PagedResponse<MatchResponse> getMatchesByLeague(Long leagueId, Pageable pageable);
}
