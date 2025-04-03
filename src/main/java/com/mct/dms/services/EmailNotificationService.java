package com.mct.dms.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@Service
@Slf4j
public class EmailNotificationService {



    @Autowired
    private JavaMailSender mailSender;

    public boolean sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            return true;  // Email sent successfully
        } catch (Exception e) {
            // Log the exception for debugging purposes
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            return false;  // Email sending failed
        }
    }
}


