package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

/** Payload for PUT /api/admin/teams/{id}. All fields are optional — only non-null fields are patched. */
@Data
public class UpdateTeamRequest {

    @Size(max = 150, message = "Team name must be at most 150 characters")
    private String name;

    @Size(max = 5, message = "Short code must be at most 5 characters")
    private String shortCode;

    @Size(max = 500, message = "Logo URL must be at most 500 characters")
    private String logoUrl;
}
