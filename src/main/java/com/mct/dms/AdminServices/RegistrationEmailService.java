package com.mct.dms.AdminServices;


import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.AdminRegistrationRequestDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.enumerator.AdminRole;
import com.mct.dms.repositories.AdminRegistrationRepository;

import jakarta.transaction.Transactional;

@Service
public class RegistrationEmailService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationEmailService.class);


    @Autowired
    private AdminRegistrationRepository registrationRepository;
    @Autowired
    private JavaMailSender javaMailSender;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public AdminRegistration registerUser(AdminRegistrationRequestDTO registrationRequestDTO) {
        // Check if the email already exists
        if (registrationRepository.existsByEmail(registrationRequestDTO.getEmail())) {
            throw new IllegalArgumentException("Error: Email is already in use!");
        }

        // Create new AdminRegistration entity based on the DTO
        AdminRegistration registrationEntity = new AdminRegistration();
        registrationEntity.setFullName(registrationRequestDTO.getFullName());
        registrationEntity.setDisplayName(registrationRequestDTO.getDisplayName());
        registrationEntity.setEmail(registrationRequestDTO.getEmail());
        registrationEntity.setOrganizationName(registrationRequestDTO.getOrganizationName());
        registrationEntity.setOrganizationDomain(registrationRequestDTO.getOrganizationDomain());
        registrationEntity.setOrganizationSize(registrationRequestDTO.getOrganizationSize());

        // Set the user role to SUPER_ADMIN from the backend (since you don't want to provide it dynamically)
        registrationEntity.setUserRole(AdminRole.SUPER_ADMIN);

        // Attempt to send the password-setting email
        boolean emailSent = sendSetPasswordEmail(registrationEntity);

        if (!emailSent) {
            throw new IllegalArgumentException("Email sending failed. Registration aborted. Please check if your email is correct.");
        }

        // Save the user only if the email was sent successfully
        return registrationRepository.save(registrationEntity);
    }

    private boolean sendSetPasswordEmail(AdminRegistration registrationEntity) {
        // Generate a token for the password reset link
        String token = UUID.randomUUID().toString();
        registrationEntity.setToken(token);
        registrationRepository.save(registrationEntity);  // Save token to DB

        // Construct the set-password link
        String setPasswordLink = "http://192.168.100.167:3000/set_password?token=" + token;

        // Prepare the email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(registrationEntity.getEmail());
        message.setSubject("Set Your Password");
        message.setText("To set your password, please click the following link: " + setPasswordLink);

        try {
            javaMailSender.send(message);  // Send the email
            return true;  // Email sent successfully
        } catch (MailSendException e) {
            System.out.println("Failed to send email: " + e.getMessage());
            return false;  // Email sending failed
        }
    }

    // Find user by email
    public Optional<AdminRegistration> findUserByEmail(String email) {
        return registrationRepository.findByEmail(email);
    }

    // Set the password for the user after email confirmation
    public void setPassword(SetPasswordDTO passwordDTO) {
        Optional<AdminRegistration> optionalRegistrationEntity = registrationRepository.findByToken(passwordDTO.getToken());

        if (optionalRegistrationEntity.isPresent()) {
            AdminRegistration registrationEntity = optionalRegistrationEntity.get();

            // Check if password and confirmPassword match
            if (passwordDTO.getPassword().equals(passwordDTO.getConfirmPassword())) {
                // Hash and set the password
                registrationEntity.setPassword(hashPassword(passwordDTO.getPassword()));

                // Clear the token after password reset is complete
                registrationEntity.setToken(null);

                // Save the updated entity
                registrationRepository.save(registrationEntity);
            } else {
                throw new IllegalArgumentException("Passwords does not match.");
            }
        } else {
            throw new IllegalArgumentException("Invalid or expired token.");
        }
    }

    // Hashing password using BCrypt
    private String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    public boolean existsByEmail(String email) {
        return registrationRepository.existsByEmail(email);
    }

    public Optional<AdminRegistration> findByEmail(String email) {

        return registrationRepository.findByEmail(email);
    }


//    @Transactional
//    public AdminRegistration registerUser(AdminRegistration registrationEntity) {
//
//
//        // Check if the email already exists
//        Optional<AdminRegistration> existingUser = registrationRepository.findByEmail(registrationEntity.getEmail());
//        if (existingUser.isPresent()) {
//            throw new IllegalArgumentException("Email already exists. Please use a different email.");
//        }
//
//        // Attempt to send the password-setting email
//        boolean emailSent = sendSetPasswordEmail(registrationEntity);
//
//        if (!emailSent) {
//            throw new IllegalArgumentException("Email sending failed. Registration aborted. Please check if your email is correct.");
//        }
//
//        // Save the user only if the email was sent successfully
//        return registrationRepository.save(registrationEntity);
//    }
//
//
//
//    private boolean sendSetPasswordEmail(AdminRegistration registrationEntity) {
//
//        String token= UUID.randomUUID().toString();
//        registrationEntity.setToken(token);
//        registrationRepository.save(registrationEntity);
//
//        String setPasswordLink = "http://localhost:8080/set-password?token=" +token;
//
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(registrationEntity.getEmail());
//        message.setSubject("Set Your Password");
//        message.setText("To set your password, please click the following link: " + setPasswordLink);
//
//        try {
//            javaMailSender.send(message);
//            return true; // Email sent successfully
//        } catch (MailSendException e) {
//            System.out.println("Failed to send email: " + e.getMessage());
//            return false; // Email sending failed
//        }
//    }
//
//
//    // Find user by email
//    public Optional<AdminRegistration> findUserByEmail(String email) {
//        return registrationRepository.findByEmail(email);
//    }
//
//
//
//    // Set the password for the user after email confirmation
//    public void setPassword(String token, String password, String confirmPassword) {
//        Optional<AdminRegistration> optionalRegistrationEntity = registrationRepository.findByToken(token);
//
//        if (optionalRegistrationEntity.isPresent()) {
//
//            AdminRegistration registrationEntity=optionalRegistrationEntity.get();
//            // Check if password and confirmPassword match
//            if (password.equals(confirmPassword)) {
//                // Hash and set the password
//                registrationEntity.setPassword(hashPassword(password));
//                registrationEntity.setConfirmPassword(hashPassword(confirmPassword));
//
//                // Save the updated entity
//                registrationRepository.save(registrationEntity);
//            } else {
//                throw new IllegalArgumentException("Passwords do not match.");
//            }
//        } else {
//            throw new IllegalArgumentException("User not found.");
//        }
//    }
//
//    // Hashing password using BCrypt
//    private String hashPassword(String password) {
//        return passwordEncoder.encode(password);
//    }
//
//
//    public boolean existsByEmail(String email) {
//        return registrationRepository.existsByEmail(email);
//    }
}
