package com.mct.dms.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @Value("${dms.base-folder-path}") // Path to save images
    private String uploadPath;


  @PostMapping("/{userId}/upload")
    public ResponseEntity<String> uploadProfileImageUpdate(
            @PathVariable Long userId,
            @RequestParam("file") MultipartFile file) {

        try {
            UserProfileEntity profileImage = profileImageService.uploadOrUpdateProfileImage(file, userId, uploadPath);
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
        return profileImageService.deleteProfileImage(userId);
    }

}
