package com.mct.dms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.ResetPasswordRequestDto;
import com.mct.dms.services.ResetPasswordService;

@RestController
@RequestMapping("/reset")
public class ResetPasswordController {

      	
	    @Autowired
	    private ResetPasswordService forgotPasswordService;

//-----------------------------------------------------------------------------------------
// Endpoint to generate OTP and send it to email
	    @PostMapping("/send-otp")
	    public String forgotPassword(@RequestBody ResetPasswordRequestDto emailRequest) {
	        return forgotPasswordService.generateOtpForEmail(emailRequest);
	    }

//----------------------------------------------------------------------------------------
// Endpoint to verify OTP
	    @PostMapping("/verify-otp/{email}")
	    public String verifyOtp(@PathVariable String email, @RequestParam Long otp) { 
	        return forgotPasswordService.verifyOtp(email, otp);
	    }

//----------------------------------------------------------------------------------------
// Endpoint to verify old password and update new password
	    @PostMapping("/reset-password/{email}")
	    public String resetPassword(@PathVariable String email, @RequestParam String oldPassword,
	                                 @RequestParam String newPassword, @RequestParam String confirmPassword) {
	        return forgotPasswordService.verifyOldPasswordAndUpdatePassword(email, oldPassword, newPassword, confirmPassword);
	    }

}
