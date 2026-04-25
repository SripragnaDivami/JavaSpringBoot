package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.UpdateProfileRequest;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.UserProfileResponse;
import org.springframework.data.domain.Pageable;

/**
 * Manages user profile retrieval and updates.
 * Only the authenticated user can update their own profile (PUT /api/users/me).
 * Public profile view is available to all authenticated users (GET /api/users/{id}).
 */
public interface UserService {

    /** Returns the full profile of the currently authenticated user. */
    UserProfileResponse getMyProfile(String username);

    /** Updates display name and/or avatar URL for the currently authenticated user. */
    UserProfileResponse updateMyProfile(String username, UpdateProfileRequest request);

    /** Returns the public profile of any user by their ID. */
    UserProfileResponse getUserById(Long id);

    /** Admin endpoint — paginated list of all non-deleted users for notification targeting. */
    PagedResponse<UserProfileResponse> getAllUsers(Pageable pageable);
}
