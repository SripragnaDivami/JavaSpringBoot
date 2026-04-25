package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** A single team standing entry within a {@link UpdateStandingsRequest}. */
@Data
public class StandingEntryRequest {

    @NotNull(message = "Team ID is required")
    private Long teamId;

    @NotNull(message = "Position is required")
    @Min(value = 1, message = "Position must be at least 1")
    private Integer position;

    @Min(value = 0, message = "Points cannot be negative")
    private Integer points = 0;

    @Min(value = 0, message = "Matches played cannot be negative")
    private Integer matchesPlayed = 0;

    private Integer wins = 0;
    private Integer losses = 0;
    private Integer ties = 0;
}
