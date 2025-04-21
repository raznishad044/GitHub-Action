package com.mct.dms.AdminServices;

import com.mct.dms.entities.User;
import com.mct.dms.entities.UserPassword;
import com.mct.dms.repositories.UserPasswordRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.services.AuditLogService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.security.SecureRandom;
import java.util.Optional;

@Service
public class ForgotPasswordService {

    private static final Logger log = LoggerFactory.getLogger(ForgotPasswordService.class);

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String storedVerification;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private UserPasswordRepository userPasswordRepository;


    @Value("${email.sender.name}")
    private String senderName;

    @Value("${email.sender.address}")
    private String senderAddress;

    @Value("${email.subject.set-password}")
    private String subject;

    // Method to generate a 6-digit random code
    public String randomCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000); // Generates a number between 100000 and 999999
        storedVerification = String.valueOf(code);
        System.out.println(storedVerification);
        return storedVerification;
    }

    public void sendEmailVerify(String email) throws UnsupportedEncodingException, MessagingException {
        Optional<Optional<User>> userOpt = Optional.ofNullable(userRepository.findByUserEmailIgnoreCase(email)); // Adjust method name based on your repo

        if (!userOpt.isPresent()) {
            throw new IllegalArgumentException("No user found with email: " + email);
        }

        String mailContent = "Dear user,<br>";
        mailContent += "This is your verification code for forgot password: <strong>" + randomCode() + "</strong><br>";
        mailContent += "<p>Thank you,<br>With regards</p>";

        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom(senderAddress, senderName);
        helper.setTo(email);
        helper.setSubject(subject);
        helper.setText(mailContent, true);
        javaMailSender.send(message);

        auditLogService.logAction("SEND_EMAIL_VERIFY", "User", null, email);
    }


    public boolean verify(String verificationCode) {

        return verificationCode.equals(storedVerification);
    }

    public boolean isEmailRegistered(String email) {
        Optional<User> user = userRepository.findByUserEmailIgnoreCase(email);
        return user.isPresent();
    }

    public boolean updatePassword(String email, String newPassword) {
        Optional<User> optionalUser = userRepository.findByUserEmailIgnoreCase(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();

            UserPassword userPassword = user.getPassword();
            if (userPassword == null) {
                userPassword = new UserPassword();
                userPassword.setUser(user); // Associate with the User
            }

            userPassword.setUserPassword(passwordEncoder.encode(newPassword));

            userPasswordRepository.save(userPassword);

            user.setPassword(userPassword);

            // Save the User entity
            userRepository.save(user);

            auditLogService.logAction("PASSWORD_updated", "User", user.getId(), email);
            return true;
        } else {
            log.warn("No user found with email: {}", email);
        }
        return false;
    }
}
