package com.mct.dms.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.ResetPasswordRequestDto;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;

import jakarta.transaction.Transactional;

import java.util.Optional;

@Service
public class ResetPasswordService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResetEmailService emailservice;

    @Autowired
    private PasswordEncoder passwordEncoder; // Inject the PasswordEncoder

   @Autowired
   public AuditLogService auditLogService;

    public String generateOtpForEmail(ResetPasswordRequestDto emailRequest) {
        User user = userRepository.getByEmail(emailRequest.getEmail());
        if (user != null) {
            Long otp = emailservice.sendOtp(emailRequest.getEmail());
            user.setOtp(otp);  // Store the OTP as Long
            userRepository.save(user);
            auditLogService.logAction("OTP generated and sent", "User", user.getId(), emailRequest.getEmail());

            return "OTP sent successfully to your email.";
        }
        auditLogService.logAction("OTP generation failed - Email not found", "User", null, emailRequest.getEmail());
        return "Email not found!";
    }

    // ------------------------------------------------------------------------
    // Verify OTP
    public String verifyOtp(String email, Long otp) { // Changed the OTP parameter to Long
        User user = userRepository.getByEmail(email);

        if (user == null) {
            auditLogService.logAction("OTP verification failed - Email not found", "User", null, email);
            return "Email not found!";
        }

        if (!otp.equals(user.getOtp())) { // Compare the Long values
            auditLogService.logAction("OTP verification failed - Invalid OTP", "User", user.getId(), email);
            return "Invalid OTP!";
        }
        auditLogService.logAction("OTP verified successfully", "User", user.getId(), email);
        return "OTP verified successfully!";
    }

    // -----------------------------------------------------------------------
    // Verify old password and update new password (with encoding)
    @Transactional
    public String verifyOldPasswordAndUpdatePassword(String email, String oldPassword, String newPassword,
            String confirmPassword) {
        Optional<User> optionalUser = userRepository.findByUserEmailIgnoreCase(email);
        if (!optionalUser.isPresent()) { // Check if the Optional contains a value
            auditLogService.logAction("Password update failed - Email not found", "User", null, email);
            return "Email not found!";
        }


        User user = optionalUser.get();
        // Check if the old password matches the one stored in the database
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            auditLogService.logAction("Password update failed - Incorrect old password", "User", user.getId(), email);
            return "Old password is incorrect!";
        }

        // Validate new password and confirm password
        if (!newPassword.equals(confirmPassword)) {
            auditLogService.logAction("Password update failed - Passwords do not match", "User", user.getId(), email);
            return "New password and confirm password do not match!";
        }

        // Encode the new password before saving
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword); // Store the new encoded password
        user.setOtp(null); // Clear OTP after successful reset
        userRepository.save(user);
        auditLogService.logAction("Password updated successfully", "User", user.getId(), email);
        return "Password reset successfully!";
    }
}
