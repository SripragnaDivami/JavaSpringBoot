package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

/** Payload for POST /api/admin/leagues. */
@Data
public class CreateLeagueRequest {

    @NotNull(message = "Sport ID is required")
    private Long sportId;

    @NotBlank(message = "League name is required")
    @Size(max = 150, message = "League name must be at most 150 characters")
    private String name;

    @NotBlank(message = "Season is required")
    @Size(max = 20, message = "Season must be at most 20 characters")
    private String season;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    @NotNull(message = "Total teams count is required")
    @Min(value = 2, message = "A league must have at least 2 teams")
    @Max(value = 50, message = "A league cannot have more than 50 teams")
    private Integer totalTeams;
}
