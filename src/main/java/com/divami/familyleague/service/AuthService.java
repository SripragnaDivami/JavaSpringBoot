package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.LoginRequest;
import com.divami.familyleague.dto.request.RefreshTokenRequest;
import com.divami.familyleague.dto.request.RegisterRequest;
import com.divami.familyleague.dto.response.AuthResponse;

/**
 * Handles user registration, login, token refresh, and logout.
 * Passwords are never stored in plaintext; BCrypt hashing is applied before persistence.
 */
public interface AuthService {

    /**
     * Registers a new user with ROLE_USER.
     * Throws {@link com.divami.familyleague.exception.DuplicateResourceException} if
     * username or email is already taken.
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authenticates a user by username/email + password and issues a JWT pair.
     * Throws {@link org.springframework.security.authentication.BadCredentialsException}
     * on invalid credentials.
     */
    AuthResponse login(LoginRequest request);

    /** Issues a new access token using a valid refresh token. */
    AuthResponse refresh(RefreshTokenRequest request);

    /** Invalidates the calling user's tokens (server-side blacklist or token rotation). */
    void logout(String username);
}
