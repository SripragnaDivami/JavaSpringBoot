package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Response body for match prediction endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchPredictionResponse {

    private Long id;
    private Long matchId;
    private Long userId;
    private String username;

    /** Null until the prediction window closes (head-to-head visibility rule). */
    private Long predictedWinnerId;
    private String predictedWinnerName;
    private Long predictedTossWinnerId;
    private String predictedTossWinnerName;
    private Long predictedPlayerOfMatchId;
    private String predictedPlayerOfMatchName;

    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    private Boolean isLocked;
}
