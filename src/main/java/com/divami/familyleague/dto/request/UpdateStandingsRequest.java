package com.divami.familyleague.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/** Payload for PUT /api/admin/leagues/{id}/standings — replaces the full standings table. */
@Data
public class UpdateStandingsRequest {

    @NotEmpty(message = "At least one standing entry is required")
    @Valid
    private List<StandingEntryRequest> standings;
}
