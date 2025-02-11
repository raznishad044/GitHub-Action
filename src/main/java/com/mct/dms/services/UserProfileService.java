package com.mct.dms.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.entities.User;
import com.mct.dms.entities.UserProfileEntity;
import com.mct.dms.repositories.UserProfileRepository;
import com.mct.dms.repositories.UserRepository;

@Service
public class UserProfileService {

    @Autowired
    private UserProfileRepository profileImageRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${dms.base-folder-path}")
    private String uploadPath;

    public UserProfileEntity uploadOrUpdateProfileImage(MultipartFile file, Long userId, String uploadPath) throws IOException {
        // Check if the user exists
        User user = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate file path for the new image
        String fileName = userId + "_" + file.getOriginalFilename();
        Path newFilePath = Paths.get(uploadPath, fileName);

        // Retrieve the existing profile image (if any)
        UserProfileEntity existingProfileImage = profileImageRepository.findByUserId(userId).orElse(null).getProfileImage();

        if (existingProfileImage != null) {
            // Delete the old file if it exists
            Path oldFilePath = Paths.get(existingProfileImage.getImagePath());
            if (Files.exists(oldFilePath)) {
                Files.delete(oldFilePath);
            }

            // Update the existing profile entity
            existingProfileImage.setImagePath(newFilePath.toString());
            existingProfileImage.setUploadedAt(new Date());
            Files.copy(file.getInputStream(), newFilePath, StandardCopyOption.REPLACE_EXISTING);
            return profileImageRepository.save(existingProfileImage);
        }

        // If no existing profile, create a new one
        Files.copy(file.getInputStream(), newFilePath, StandardCopyOption.REPLACE_EXISTING);
        UserProfileEntity newProfileImage = new UserProfileEntity();
        newProfileImage.setImagePath(newFilePath.toString());
        newProfileImage.setUser(user);
        newProfileImage.setUploadedAt(new Date());

        return profileImageRepository.save(newProfileImage);
    }

    // Fetch the profile image by userId
    public ResponseEntity<byte[]> getProfileImage(Long userId) {
        try {
            // Retrieve the profile image entity by userId
            UserProfileEntity profileImage = profileImageRepository.findByUserId(userId).orElse(null).getProfileImage();
            if (profileImage == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            // Read the image file as a byte array
            Path filePath = Paths.get(profileImage.getImagePath());
            byte[] imageBytes = Files.readAllBytes(filePath);

            // Determine the content type of the image
            String fileExtension = getFileExtension(filePath.toString());
            String contentType = "image/jpeg"; // Default to jpeg, change if needed
            if (fileExtension.equals("png")) {
                contentType = "image/png";
            } else if (fileExtension.equals("jpg") || fileExtension.equals("jpeg")) {
                contentType = "image/jpeg";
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
            UserProfileEntity profileImage = profileImageRepository.findByUserId(userId).orElse(null).getProfileImage();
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
            profileImageRepository.delete(profileImage);

            return ResponseEntity.ok("Profile image deleted successfully for user ID: " + userId);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting profile image: " + e.getMessage());
        }
    }

}
