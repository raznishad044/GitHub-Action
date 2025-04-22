package com.mct.dms.controller;

import com.mct.dms.dto.ResetPasswordRequestDto;
import com.mct.dms.requestDto.ResetPasswordResponseDto;
import com.mct.dms.services.ResetPasswordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
@Slf4j
@RestController
@RequestMapping("/reset")
public class ResetPasswordController {

    @Autowired
    private ResetPasswordService resetPasswordService;

    @PostMapping("/send-otp")
    public String forgotPassword(@RequestBody ResetPasswordRequestDto emailRequest) {
        try {
            return resetPasswordService.generateOtpForEmail(emailRequest);
        } catch (Exception e) {
            log.error("Error sending OTP for email: {}", emailRequest.getEmail(), e);
            return "An error occurred while sending OTP. Please try again.";
        }
    }


    @PostMapping("/verify-otp/{email}")
    public String verifyOtp(@PathVariable String email, @RequestParam Long otp) {
        try {
            return resetPasswordService.verifyOtp(email, otp);
        } catch (Exception e) {
            log.error("Error verifying OTP for email: {}", email, e);
            return "An error occurred during OTP verification. Please try again.";
        }
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody ResetPasswordResponseDto resetPasswordRequestDto) {

        String email=resetPasswordRequestDto.getEmail();
        String oldPassword=resetPasswordRequestDto.getOldPassword();
        String newPassword=resetPasswordRequestDto.getNewPassword();
        String  confirmPassword=resetPasswordRequestDto.getConfirmPassword();

        log.info("Received password reset request for email: {}", email);

        try {
            return resetPasswordService.verifyOldPasswordAndUpdatePassword(email, oldPassword, newPassword, confirmPassword);
        } catch (Exception e) {
            log.error("Error during password reset for email: {}", email, e);
            return "An error occurred during password reset. Please try again.";
        }    }

}
