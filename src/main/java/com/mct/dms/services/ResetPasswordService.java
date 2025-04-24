package com.mct.dms.services;

import com.mct.dms.dto.ResetPasswordRequestDto;
import com.mct.dms.entities.User;
import com.mct.dms.entities.UserPassword;
import com.mct.dms.repositories.UserPasswordRepository;
import com.mct.dms.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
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

   @Autowired
   private UserPasswordRepository userPasswordRepository;

    public String generateOtpForEmail(ResetPasswordRequestDto emailRequest) {
        User user = userRepository.getByUserEmail(emailRequest.getEmail());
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
        User user = userRepository.getByUserEmail(email);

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
        try {
            User user = userRepository.findByUserEmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));


            UserPassword userPassword = user.getPassword();
            if (userPassword == null) {
                throw new IllegalArgumentException("Password not set for user");
            }
            String storedPasswordHash = userPassword.getUserPassword();

            if (!passwordEncoder.matches(oldPassword, storedPasswordHash)) {
                auditLogService.logAction("Password update failed - Incorrect old password", "User", user.getId(), email);
                return "Old password is incorrect!";
            }
            // Validate new password and confirm password
            if (!newPassword.equals(confirmPassword)) {
                auditLogService.logAction("Password update failed - Passwords do not match", "User", user.getId(), email);
                return "New password and confirm password do not match!";
            }

            String newPasswordHash = passwordEncoder.encode(newPassword);

            userPassword.setUserPassword(newPasswordHash);
            userPasswordRepository.save(userPassword);
            user.setOtp(null); // Clear OTP after successful reset
            userRepository.save(user);
            auditLogService.logAction("Password updated successfully", "User", user.getId(), email);
            return "Password reset successfully!";
        } catch (Exception e) {
            // Log the error and return a message
            log.error("Error occurred during password reset for email {}: {}", email, e.getMessage());
            return "An error occurred during password reset. Please try again.";
        }
    }
}
