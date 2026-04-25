package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A single entry on the league leaderboard, representing one user's standing. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardEntryResponse {

    private Long userId;
    private String displayName;
    private String avatarUrl;
    private Integer rank;
    private Integer totalPoints;
    private Integer matchesPredicted;
}
