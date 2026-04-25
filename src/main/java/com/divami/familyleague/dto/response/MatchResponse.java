package com.divami.familyleague.dto.response;

import com.divami.familyleague.entity.enums.MatchStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Response body for match-related endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchResponse {

    private Long id;
    private Long leagueId;
    private String leagueName;
    private TeamResponse homeTeam;
    private TeamResponse awayTeam;
    private LocalDateTime scheduledAt;
    private LocalDateTime predictionLockAt;
    private String venue;
    private MatchStatus status;

    /** Populated once admin publishes the result. */
    private MatchResultResponse result;
}
