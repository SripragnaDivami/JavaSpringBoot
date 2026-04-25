package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Payload for POST /api/admin/sports. */
@Data
public class CreateSportRequest {

    @NotBlank(message = "Sport name is required")
    @Size(max = 100, message = "Sport name must be at most 100 characters")
    private String name;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;
}
