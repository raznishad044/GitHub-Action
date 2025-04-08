package com.mct.dms.controller;

import java.io.IOException;

import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.services.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.entities.UserProfileEntity;
import com.mct.dms.services.UserProfileService;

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
        return profileImageService.getProfileImage(userId);
    }

    // DELETE API for deleting profile image
    @DeleteMapping("/{userId}/image")
    public ResponseEntity<String> deleteProfileImage(@PathVariable Long userId) {
        // Log the deletion action
        auditLogService.logAction("DELETE_PROFILE_IMAGE", "UserProfile", userId, getLoggedInUserEmail());

        return profileImageService.deleteProfileImage(userId);
    }


    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }
}
