package com.mct.dms.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.ResetPasswordRequestDto;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class ResetPasswordService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResetEmailService emailservice;

    @Autowired
    private PasswordEncoder passwordEncoder; // Inject the PasswordEncoder

    // ------------------------------------------------------------------------
    // Generate OTP and send email
    public String generateOtpForEmail(ResetPasswordRequestDto emailRequest) {
        User user = userRepository.getByEmail(emailRequest.getEmail());
        if (user != null) {
            Long otp = emailservice.sendOtp(emailRequest.getEmail());
            user.setOtp(otp);  // Store the OTP as Long
            userRepository.save(user);
            return "OTP sent successfully to your email.";
        }
        return "Email not found!";
    }

    // ------------------------------------------------------------------------
    // Verify OTP
    public String verifyOtp(String email, Long otp) { // Changed the OTP parameter to Long
        User user = userRepository.getByEmail(email);

        if (user == null) {
            return "Email not found!";
        }

        // Check OTP
        if (!otp.equals(user.getOtp())) { // Compare the Long values
            return "Invalid OTP!";
        }

        return "OTP verified successfully!";
    }

    // -----------------------------------------------------------------------
    // Verify old password and update new password (with encoding)
    @Transactional
    public String verifyOldPasswordAndUpdatePassword(String email, String oldPassword, String newPassword,
                                                     String confirmPassword) {
        User user = userRepository.getByEmail(email);

        if (user == null) {
            return "Email not found!";
        }

        // Check if the old password matches the one stored in the database
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return "Old password is incorrect!";
        }

        // Validate new password and confirm password
        if (!newPassword.equals(confirmPassword)) {
            return "New password and confirm password do not match!";
        }

        // Encode the new password before saving
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword); // Store the new encoded password
        user.setOtp(null); // Clear OTP after successful reset
        userRepository.save(user);

        return "Password reset successfully!";
    }
}
