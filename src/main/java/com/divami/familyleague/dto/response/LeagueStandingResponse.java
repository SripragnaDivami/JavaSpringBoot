package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Real-world team standing entry returned by the standings endpoint. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeagueStandingResponse {

    private Long teamId;
    private String teamName;
    private String shortCode;
    private String logoUrl;
    private Integer position;
    private Integer points;
    private Integer matchesPlayed;
    private Integer wins;
    private Integer losses;
    private Integer ties;
}
