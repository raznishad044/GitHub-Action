package com.mct.dms.controller;

import com.mct.dms.entities.User;
import com.mct.dms.entities.UserProfileEntity;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.services.AuditLogService;
import com.mct.dms.services.UserProfileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService profileImageService;

    @Value("${dms.base-folder-path.profile}") // Path to save images
    private String uploadPath;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/{userId}/upload")
    public ResponseEntity<String> uploadProfileImageUpdate(
            @PathVariable Long userId,
            @RequestParam("file") MultipartFile file) {

        try {
            UserProfileEntity profileImage = profileImageService.uploadOrUpdateProfileImage(file, userId);
            // Retrieve the logged-in user's email

            // Log the upload action
            auditLogService.logAction("UPLOAD_PROFILE_IMAGE", "UserProfile", userId, getLoggedInUserEmail());

            return ResponseEntity.ok("Profile image uploaded successfully. Path: " + profileImage.getImagePath());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error uploading profile image: " + e.getMessage());
        }
    }

    @GetMapping("/{userId}/image")
    public ResponseEntity<byte[]> getProfileImage(@PathVariable Long userId) {
        try {
            return profileImageService.getProfileImage(userId);
        } catch (Exception e) {
            log.error("Error fetching profile image for user ID {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // DELETE API for deleting profile image
    @DeleteMapping("/{userId}/image")
    public ResponseEntity<String> deleteProfileImage(@PathVariable Long userId) {
        try {
            auditLogService.logAction("DELETE_PROFILE_IMAGE", "UserProfile", userId, getLoggedInUserEmail());
            return profileImageService.deleteProfileImage(userId);
        } catch (Exception e) {
            log.error("Error deleting profile image for user ID {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred while deleting the profile image.");
        }
    }


    private String getLoggedInUserEmail() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String adUserPrincipalName = authentication.getName(); // Assuming the username is the email

            return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                    .map(User::getEmail) // Assuming User entity has a getEmail() method
                    .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
        } catch (Exception e) {
            log.error("Error retrieving logged-in user email: {}", e.getMessage(), e);
            throw new RuntimeException("An error occurred while retrieving the logged-in user's email.");
        }
    }
}
