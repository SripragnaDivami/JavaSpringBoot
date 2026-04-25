package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

/** Payload for PUT /api/users/me — updates display name and/or avatar URL. */
@Data
public class UpdateProfileRequest {

    @Size(max = 100, message = "Display name must be at most 100 characters")
    private String displayName;

    @Size(max = 500, message = "Avatar URL must be at most 500 characters")
    private String avatarUrl;
}
