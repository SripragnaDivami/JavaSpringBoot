package com.divami.userexpensetracker.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.divami.userexpensetracker.dto.UserProfileDTO;
import com.divami.userexpensetracker.service.UserProfileService;

@RestController
@RequestMapping("/api/user-profile")
public class UserProfileController {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @PostMapping
    public ResponseEntity<UserProfileDTO> createUserProfile(@RequestBody UserProfileDTO dto) {
        logger.info("Received request to create user profile for userId: {}", dto.getUserId());
        return ResponseEntity.ok(userProfileService.createUserProfile(dto));
    }

    @GetMapping
    public ResponseEntity<List<UserProfileDTO>> getAllUserProfiles() {
        logger.info("Received request to fetch all user profiles");
        return ResponseEntity.ok(userProfileService.getAllUserProfiles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileDTO> getUserProfileById(@PathVariable Long id) {
        logger.info("Received request to fetch user profile by id: {}", id);
        return ResponseEntity.ok(userProfileService.getUserProfileById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<UserProfileDTO> getUserProfileByUserId(@PathVariable Long userId) {
        logger.info("Received request to fetch user profile by userId: {}", userId);
        return ResponseEntity.ok(userProfileService.getUserProfileByUserId(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserProfileDTO> updateUserProfile(@PathVariable Long id, @RequestBody UserProfileDTO dto) {
        logger.info("Received request to update user profile id: {}", id);
        return ResponseEntity.ok(userProfileService.updateUserProfile(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUserProfile(@PathVariable Long id) {
        logger.info("Received request to delete user profile id: {}", id);
        userProfileService.deleteUserProfile(id);
        return ResponseEntity.ok("User profile deleted successfully with id: " + id);
    }
}
