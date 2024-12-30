package com.mct.dms.services;

import java.util.Random;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ResetEmailService {


    private JavaMailSender mailSender;

    public ResetEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public Long sendOtp(String toEmail) {
        // Generate a 6-digit OTP as a Long
        Long otp = (long) (new Random().nextInt(900000) + 100000);

        // Email content
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Password Reset OTP");
        message.setText("Your OTP for password reset is: " + otp);
        mailSender.send(message);

        return otp; // Return the generated OTP as a Long
    }

}
