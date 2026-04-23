package com.divami.userexpensetracker.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.divami.userexpensetracker.dto.UserProfileDTO;
import com.divami.userexpensetracker.entity.User;
import com.divami.userexpensetracker.entity.UserProfile;
import com.divami.userexpensetracker.exception.ResourceNotFoundException;
import com.divami.userexpensetracker.repository.UserProfileRepository;
import com.divami.userexpensetracker.repository.UserRepository;
import com.divami.userexpensetracker.service.BaseService;
import com.divami.userexpensetracker.service.UserProfileService;

@Service
public class UserProfileServiceImpl extends BaseService implements UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;

    public UserProfileServiceImpl(UserProfileRepository userProfileRepository, UserRepository userRepository) {
        this.userProfileRepository = userProfileRepository;
        this.userRepository = userRepository;
    }

    @Override
    public UserProfileDTO createUserProfile(UserProfileDTO dto) {
        logger.info("Creating user profile for userId: {}", dto.getUserId());
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> {
                    logger.warn("User not found with id: {}", dto.getUserId());
                    return new ResourceNotFoundException("User not found with id: " + dto.getUserId());
                });
        UserProfile profile = new UserProfile();
        profile.setAddress(dto.getAddress());
        profile.setPhoneNumber(dto.getPhoneNumber());
        profile.setGender(dto.getGender());
        profile.setBio(dto.getBio());
        profile.setUser(user);
        UserProfile saved = userProfileRepository.save(profile);
        user.setUserProfile(saved);
        userRepository.save(user);
        logger.info("User profile created successfully with id: {}", saved.getId());
        return mapToDTO(saved);
    }

    @Override
    public UserProfileDTO getUserProfileById(Long id) {
        logger.info("Fetching user profile by id: {}", id);
        UserProfile profile = userProfileRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User profile not found with id: {}", id);
                    return new ResourceNotFoundException("User profile not found with id: " + id);
                });
        logger.info("User profile found with id: {}", id);
        return mapToDTO(profile);
    }

    @Override
    public UserProfileDTO updateUserProfile(Long id, UserProfileDTO dto) {
        logger.info("Updating user profile with id: {}", id);
        UserProfile profile = userProfileRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User profile not found with id: {}", id);
                    return new ResourceNotFoundException("User profile not found with id: " + id);
                });
        profile.setAddress(dto.getAddress());
        profile.setPhoneNumber(dto.getPhoneNumber());
        profile.setGender(dto.getGender());
        profile.setBio(dto.getBio());
        UserProfile updated = userProfileRepository.save(profile);
        logger.info("User profile updated successfully with id: {}", updated.getId());
        return mapToDTO(updated);
    }

    @Override
    public void deleteUserProfile(Long id) {
        logger.info("Deleting user profile with id: {}", id);
        UserProfile profile = userProfileRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User profile not found with id: {}", id);
                    return new ResourceNotFoundException("User profile not found with id: " + id);
                });
        userProfileRepository.delete(profile);
        logger.info("User profile deleted successfully with id: {}", id);
    }

    @Override
    public List<UserProfileDTO> getAllUserProfiles() {
        logger.info("Fetching all user profiles");
        List<UserProfileDTO> profiles = userProfileRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
        logger.info("Total user profiles found: {}", profiles.size());
        return profiles;
    }

    @Override
    public UserProfileDTO getUserProfileByUserId(Long userId) {
        logger.info("Fetching user profile by userId: {}", userId);
        UserProfile profile = userProfileRepository.findByUserId(userId);
        if (profile == null) {
            logger.warn("User profile not found for userId: {}", userId);
            throw new ResourceNotFoundException("User profile not found for userId: " + userId);
        }
        logger.info("User profile found for userId: {}", userId);
        return mapToDTO(profile);
    }

    private UserProfileDTO mapToDTO(UserProfile profile) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(profile.getId());
        dto.setAddress(profile.getAddress());
        dto.setPhoneNumber(profile.getPhoneNumber());
        dto.setGender(profile.getGender());
        dto.setBio(profile.getBio());
        dto.setUserId(profile.getUser() != null ? profile.getUser().getId() : null);
        dto.setUserName(profile.getUser() != null ? profile.getUser().getName() : null);
        return dto;
    }
}
