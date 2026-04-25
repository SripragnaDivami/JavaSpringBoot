package com.divami.familyleague.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * Payload for POST /api/admin/leagues/{id}/final-result.
 * Submits the official finishing positions for all teams, triggering
 * final league-prediction scoring and leaderboard recalculation.
 */
@Data
public class FinalResultRequest {

    @NotEmpty(message = "Final standings entries are required")
    @Valid
    private List<StandingEntryRequest> finalStandings;
}
