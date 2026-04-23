package com.divami.userexpensetracker.service;

import java.util.List;

import com.divami.userexpensetracker.dto.UserProfileDTO;

/**
 * Service interface for managing user profile details.
 * Each user has exactly one profile (one-to-one relationship).
 */
public interface UserProfileService {

    UserProfileDTO createUserProfile(UserProfileDTO dto);

    UserProfileDTO getUserProfileById(Long id);
    UserProfileDTO updateUserProfile(Long id, UserProfileDTO dto);
    void deleteUserProfile(Long id);

    List<UserProfileDTO> getAllUserProfiles();
    UserProfileDTO getUserProfileByUserId(Long userId);
}
