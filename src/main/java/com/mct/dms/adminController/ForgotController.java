package com.mct.dms.adminController;

import java.io.UnsupportedEncodingException;

import com.mct.dms.requestDto.ForgotPasswordRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mct.dms.AdminServices.ForgotPasswordService;

import jakarta.mail.MessagingException;
// @CrossOrigin(origins = "*", maxAge = 3600)
@Slf4j
@RestController
@RequestMapping("/forgotPassword")
public class ForgotController {

    @Autowired
    private ForgotPasswordService forgotService;

    @PostMapping("/sent-verification")
    public ResponseEntity<String> sendVerificationEmail(@RequestParam String email) {
        if (forgotService.isEmailRegistered(email)) {
            try {
                forgotService.sendEmailVerify(email);
                log.info("Verification email sent to: {}", email);
                return ResponseEntity.ok("Verification email sent.");
            } catch (UnsupportedEncodingException | MessagingException e) {
                log.error("Failed to send verification email to: {}", email, e);
                return ResponseEntity.status(500).body("Failed to send verification email.");
            }
        } else {
            return ResponseEntity.badRequest().body("Email is not registered.");
        }

    }

    @PostMapping("/verifyCode")
    public ResponseEntity<String> verifyCode(@RequestParam String code) {
        log.info("Received request to verify code: {}", code);
        boolean isValid = forgotService.verify(code);
        if (isValid) {
            log.info("Verification successful for code: {}", code);
            return ResponseEntity.ok("Verification successful.");
        } else {
            log.warn("Invalid verification code: {}", code);
            return ResponseEntity.badRequest().body("Invalid verification code.");
        }

    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @RequestBody ForgotPasswordRequestDto forgotPasswordRequestDto) {
        String email=forgotPasswordRequestDto.getEmail();
        String newPassword = forgotPasswordRequestDto.getNewPassword();
        String confirmPassword=forgotPasswordRequestDto.getConfirmPassword();

        log.info("Received request to reset password for email: {}", email);

        try {
            if (!forgotService.isEmailRegistered(email)) {
                log.warn("Attempt to reset password for unregistered email: {}", email);
                return ResponseEntity.badRequest().body("Email is not registered.");
            }
            // Check if new passwords match
            if (!newPassword.equals(confirmPassword)) {
                log.warn("Password mismatch for email: {}", email);
                return ResponseEntity.badRequest().body("Passwords do not match.");
            }

            // Attempt to update the password
            boolean isUpdated = forgotService.updatePassword(email, newPassword);
            if (isUpdated) {
                log.info("Password updated successfully for email: {}", email);
                return ResponseEntity.ok("Password has been updated successfully.");
            } else {
                log.error("Failed to update password for email: {}", email);
                return ResponseEntity.status(500).body("Failed to update password.");
            }
        }catch (IllegalArgumentException e) {
            log.error("Invalid argument provided for email: {}", email, e);
            return ResponseEntity.badRequest().body("Invalid input provided.");
        } catch (Exception e) {
            log.error("An unexpected error occurred while resetting password for email: {}", email, e);
            return ResponseEntity.status(500).body("An unexpected error occurred. Please try again later.");
        }
    }

}
