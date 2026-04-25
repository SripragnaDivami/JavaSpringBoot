package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * Payload for POST /api/leagues/{id}/prediction and PUT /api/leagues/{id}/prediction.
 * The {@code rankedTeamIds} list must contain all teams in the league, ordered from
 * position 1 (champion, index 0) to position n (last place, index n-1).
 */
@Data
public class LeaguePredictionRequest {

    @NotEmpty(message = "Team rankings must not be empty")
    private List<Long> rankedTeamIds;
}
