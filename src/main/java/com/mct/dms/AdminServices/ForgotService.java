package com.mct.dms.AdminServices;


import java.io.UnsupportedEncodingException;
import java.security.SecureRandom;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.repositories.AdminRegistrationRepository;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class ForgotService {
    private static final Logger log = LoggerFactory.getLogger(ForgotService.class);

    @Autowired
    private AdminRegistrationRepository registrationRepository;
    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String storedVerification;

    // Method to generate a 6-digit random code
    public String randomCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000); // Generates a number between 100000 and 999999
        storedVerification = String.valueOf(code);
        System.out.println(storedVerification);
        return storedVerification;
    }



    public void sendEmailVerify(String email)
            throws UnsupportedEncodingException, MessagingException {

        String subject = "Set your password";
        String senderName = "DMS";

        String mailContent = "Dear user";

        mailContent = "This is your verification  code for forgot password <br>" + randomCode();
        mailContent += "<p>thankYou <br> with </p>";

        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom("LMS@maplecloudtechnologies.com", senderName);
        helper.setTo(email);
        helper.setSubject(subject);
        helper.setText(mailContent, true);
        javaMailSender.send(message);
    }


    public boolean verify(String verificationCode) {
        return verificationCode.equals(storedVerification);
    }

    public boolean isEmailRegistered(String inputEmail)
    {

        Optional<AdminRegistration> user=registrationRepository.findByEmail(inputEmail);
        if(user != null)
        {
            return true;
        }
        else {
            return false;
        }

    }
    public boolean updatePassword(String email, String newPassword) {
        Optional<AdminRegistration> optionalUser = registrationRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            AdminRegistration user=optionalUser.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            registrationRepository.save(user);
            return true;
        }
        return false;
    }

}

