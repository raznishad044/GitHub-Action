package com.mct.dms.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import com.mct.dms.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.entities.UserProfileEntity;
import com.mct.dms.exceptions.FileFormatNotFoundException;
import com.mct.dms.repositories.UserProfileRepository;
import com.mct.dms.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class UserProfileService {

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${dms.base-folder-path.profile}")
    private String uploadPath;

    @Autowired
    private AuditLogService auditLogService;

    public UserProfileEntity uploadOrUpdateProfileImage(MultipartFile file, Long userId) throws IOException {

        if (!isSupportedImageFormat(file)) {
            throw new FileFormatNotFoundException("Unsupported image format. Only SVG, PNG, JPG, and JPEG are allowed.");
        }
        UserProfileEntity userProfile = userProfileRepository.findByUserIds(userId)
                .orElseGet(() -> {
                    UserProfileEntity newUserProfile = new UserProfileEntity();
                    newUserProfile.setUser(userRepository.findById(Math.toIntExact(userId)).orElseThrow(() ->
                            new EntityNotFoundException("User not found for ID: " + userId)));
                    return userProfileRepository.save(newUserProfile);
                });
        // Delete the old image file if it exists
        if (userProfile.getImagePath() != null) {
            Path oldFilePath = Paths.get(userProfile.getImagePath());
            if (Files.exists(oldFilePath)) {
                Files.delete(oldFilePath);
            }
        }

        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        String fileName = userId + "_" + file.getOriginalFilename();
        Path filePath = uploadDir.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        userProfile.setImagePath(filePath.toString());
        UserProfileEntity savedProfile = userProfileRepository.save(userProfile);

        // Log the upload or update action
        auditLogService.logAction("Profile image uploaded/updated", "UserProfile", userId, getLoggedInUserEmail());

        return savedProfile;
    }


    private boolean isSupportedImageFormat(MultipartFile file) {
        String contentType = file.getContentType();
        return "image/svg+xml".equals(contentType) ||
                "image/png".equals(contentType) ||
                "image/jpeg".equals(contentType) ||
                "image/jpg".equals(contentType);
    }

    // Fetch the profile image by userId
    public ResponseEntity<byte[]> getProfileImage(Long userId) {
        try {
            // Retrieve the profile image entity by userId
            UserProfileEntity profileImage = userProfileRepository.findByUserId(userId);
            if (profileImage == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            // Read the image file as a byte array
            Path filePath = Paths.get(profileImage.getImagePath());
            byte[] imageBytes = Files.readAllBytes(filePath);

            // Determine the content type of the image
            String fileExtension = getFileExtension(filePath.toString());
            String contentType = "image/jpeg"; // Default to jpeg
            if (fileExtension.equalsIgnoreCase("png")) {
                contentType = "image/png";
            } else if (fileExtension.equalsIgnoreCase("jpg") || fileExtension.equalsIgnoreCase("jpeg")) {
                contentType = "image/jpeg";
            } else if (fileExtension.equalsIgnoreCase("svg")) {
                contentType = "image/svg+xml";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.valueOf(contentType))
                    .body(imageBytes);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Utility method to extract file extension
    private String getFileExtension(String filePath) {
        String fileName = Paths.get(filePath).getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex == -1 ? "" : fileName.substring(dotIndex + 1);
    }

    // Delete profile picture API
    public ResponseEntity<String> deleteProfileImage(Long userId) {
        try {
            // Retrieve the profile image entity by userId
            UserProfileEntity profileImage = userProfileRepository.findByUserId(userId);
            if (profileImage == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Profile image not found for user ID: " + userId);
            }

            // Delete the file from the file system
            Path filePath = Paths.get(profileImage.getImagePath());
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }

            // Delete the profile image record from the database
            userProfileRepository.delete(profileImage);
            auditLogService.logAction("Profile image deleted", "UserProfile", userId, getLoggedInUserEmail());

            return ResponseEntity.ok("Profile image deleted successfully for user ID: " + userId);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting profile image: " + e.getMessage());
        }
    }
    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

}
