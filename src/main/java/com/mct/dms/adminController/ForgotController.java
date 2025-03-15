package com.mct.dms.adminController;

import java.io.UnsupportedEncodingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.AdminServices.ForgotPasswordService;

import jakarta.mail.MessagingException;

// @CrossOrigin(origins = "*", maxAge = 3600)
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
                return ResponseEntity.ok("Verification email sent.");
            } catch (UnsupportedEncodingException | MessagingException e) {
                return ResponseEntity.status(500).body("Failed to send verification email.");
            }
        } else {
            return ResponseEntity.badRequest().body("Email is not registered.");
        }

    }

    @PostMapping("/verifyCode")
    public ResponseEntity<String> verifyCode(@RequestParam String code) {
        boolean isValid = forgotService.verify(code);
        if (isValid) {
            return ResponseEntity.ok("Verification successful.");
        } else {
            return ResponseEntity.badRequest().body("Invalid verification code.");
        }

    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @RequestParam String email,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword) {

        if (!newPassword.equals(confirmPassword)) {
            return ResponseEntity.badRequest().body("Passwords do not match.");
        }

        boolean isUpdated = forgotService.updatePassword(email, newPassword);
        if (isUpdated) {
            return ResponseEntity.ok("Password has been updated successfully.");
        } else {
            return ResponseEntity.status(500).body("Failed to update password.");
        }
    }

}
