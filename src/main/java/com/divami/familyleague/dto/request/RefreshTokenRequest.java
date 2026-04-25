package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Payload for POST /api/auth/refresh. */
@Data
public class RefreshTokenRequest {

    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}
