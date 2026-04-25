package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Response body for POST /api/auth/login and POST /api/auth/refresh. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private Long userId;
    private String username;
    private String email;
    private String accessToken;
    private String refreshToken;

    /** Token type — always "Bearer". */
    @Builder.Default
    private String tokenType = "Bearer";

    /** Access token validity in milliseconds. */
    private Long expiresIn;
}
