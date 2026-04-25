package com.divami.familyleague.dto.request;

import lombok.Data;

/**
 * Payload for POST /api/admin/matches/{id}/result and PUT /api/admin/matches/{id}/result.
 * At least one of {@code winningTeamId} or {@code isTie} must be provided.
 */
@Data
public class MatchResultRequest {

    /** Null when the match is a tie — use isTie flag instead. */
    private Long winningTeamId;

    private Long tossWinnerTeamId;

    private Long playerOfMatchId;

    /** When true both teams are treated as winners for scoring. */
    private Boolean isTie = false;

    private String resultNotes;
}
