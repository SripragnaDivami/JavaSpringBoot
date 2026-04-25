package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/** Payload for POST /api/admin/leagues/{id}/teams — batch-add multiple teams. */
@Data
public class AddTeamsToLeagueRequest {

    @NotEmpty(message = "At least one team ID must be provided")
    private List<Long> teamIds;
}
