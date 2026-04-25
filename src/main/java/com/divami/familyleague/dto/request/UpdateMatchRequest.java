package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/** Payload for PUT /api/admin/matches/{id} — rescheduling or changing venue. */
@Data
public class UpdateMatchRequest {

    @Future(message = "Match must be rescheduled in the future")
    private LocalDateTime scheduledAt;

    @Size(max = 200, message = "Venue must be at most 200 characters")
    private String venue;
}
