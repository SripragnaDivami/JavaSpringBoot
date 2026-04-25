package com.divami.familyleague.dto.request;

import lombok.Data;

/**
 * Payload for POST /api/matches/{id}/prediction and PUT /api/matches/{id}/prediction.
 * All three prediction fields are optional — a user may submit a partial prediction,
 * but only dimensions they supply will earn points if correct.
 */
@Data
public class MatchPredictionRequest {

    private Long predictedWinnerId;

    private Long predictedTossWinnerId;

    private Long predictedPlayerOfMatchId;
}
