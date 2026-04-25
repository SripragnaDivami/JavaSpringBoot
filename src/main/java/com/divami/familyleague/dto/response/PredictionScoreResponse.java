package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Score breakdown for a single match prediction — shown on match score pages. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionScoreResponse {

    private Long id;
    private Long userId;
    private String username;
    private Long matchId;
    private Integer winnerPoints;
    private Integer tossPoints;
    private Integer potmPoints;
    private Integer totalPoints;
    private LocalDateTime calculatedAt;
}
