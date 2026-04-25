package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** Response body for league prediction endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaguePredictionResponse {

    private Long id;
    private Long leagueId;
    private Long userId;
    private String username;
    private Boolean isLocked;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lockAt;

    /** Ordered list of team positions — index 0 = position 1 (champion). */
    private List<RankedTeamResponse> rankedTeams;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RankedTeamResponse {
        private Long teamId;
        private String teamName;
        private String shortCode;
        private Integer predictedPosition;
    }
}
