package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/** Payload for POST /api/admin/leagues/{id}/matches. */
@Data
public class CreateMatchRequest {

    @NotNull(message = "Home team ID is required")
    private Long homeTeamId;

    @NotNull(message = "Away team ID is required")
    private Long awayTeamId;

    @NotNull(message = "Scheduled date/time is required")
    @Future(message = "Match must be scheduled in the future")
    private LocalDateTime scheduledAt;

    @Size(max = 200, message = "Venue must be at most 200 characters")
    private String venue;
}
