package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Payload for POST /api/admin/teams. */
@Data
public class CreateTeamRequest {

    @NotNull(message = "Sport ID is required")
    private Long sportId;

    @NotBlank(message = "Team name is required")
    @Size(max = 150, message = "Team name must be at most 150 characters")
    private String name;

    @Size(max = 5, message = "Short code must be at most 5 characters")
    private String shortCode;

    @Size(max = 500, message = "Logo URL must be at most 500 characters")
    private String logoUrl;
}
