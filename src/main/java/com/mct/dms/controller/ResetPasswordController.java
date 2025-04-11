package com.mct.dms.controller;

import com.mct.dms.dto.ResetPasswordRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.services.ResetPasswordService;
@Slf4j
@RestController
@RequestMapping("/reset")
public class ResetPasswordController {

    @Autowired
    private ResetPasswordService resetPasswordService;
// Endpoint to generate OTP and send it to email
    @PostMapping("/send-otp")
    public String forgotPassword(@RequestBody ResetPasswordRequestDto emailRequest) {
        return resetPasswordService.generateOtpForEmail(emailRequest);
    }

//----------------------------------------------------------------------------------------
// Endpoint to verify OTP
    @PostMapping("/verify-otp/{email}")
    public String verifyOtp(@PathVariable String email, @RequestParam Long otp) {
        return resetPasswordService.verifyOtp(email, otp);
    }

//----------------------------------------------------------------------------------------
// Endpoint to verify old password and update new password
    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody com.mct.dms.requestDto.ResetPasswordRequestDto resetPasswordRequestDto) {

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
