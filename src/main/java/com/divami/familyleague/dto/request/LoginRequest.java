package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Payload for POST /api/auth/login. Accepts username or email as the identifier. */
@Data
public class LoginRequest {

    @NotBlank(message = "Username or email is required")
    private String usernameOrEmail;

    @NotBlank(message = "Password is required")
    private String password;
}
