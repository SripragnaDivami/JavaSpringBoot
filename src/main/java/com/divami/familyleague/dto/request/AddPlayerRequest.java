package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Payload for POST /api/admin/teams/{id}/players. */
@Data
public class AddPlayerRequest {

    @NotBlank(message = "Player name is required")
    @Size(max = 100, message = "Player name must be at most 100 characters")
    private String name;

    @Size(max = 50, message = "Position must be at most 50 characters")
    private String position;
}
