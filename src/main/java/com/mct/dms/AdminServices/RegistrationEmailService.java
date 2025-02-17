package com.mct.dms.AdminServices;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.*;

import com.mct.dms.entities.Group;
import com.mct.dms.repositories.GroupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.dto.UserRequestDTO;
import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.entities.User;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.AdminRepository;
import com.mct.dms.repositories.UserRepository;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;

@Service
public class RegistrationEmailService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationEmailService.class);

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JavaMailSender javaMailSender;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private GroupRepository groupRepository;

//    @Transactional
//    public User registerUser(UserRequestDTO registrationRequestDTO) {
//        // Check if the email already exists
//        if (userRepository.existsByEmail(registrationRequestDTO.getEmail())) {
//            throw new IllegalArgumentException("Error: Email is already in use!");
//        }
//
//        AdminRegistration adminEntity = new AdminRegistration();
//        adminEntity.setFullName(registrationRequestDTO.getFullName());
//        adminEntity.setDisplayName(registrationRequestDTO.getDisplayName());
//        adminEntity.setEmail(registrationRequestDTO.getEmail());
//        adminEntity.setOrganizationName(registrationRequestDTO.getOrganizationName());
//        adminEntity.setOrganizationDomain(registrationRequestDTO.getOrganizationDomain());
//        adminEntity.setOrganizationSize(registrationRequestDTO.getOrganizationSize());
//        adminEntity.setToken(""); // Empty token as we are saving directly as an admin
//        adminEntity.setPassword(""); // Initially no password
//        adminEntity.setActive(false); // Admin account inactive by default
//        adminEntity.setRole(ERole.SUPER_ADMIN);  // Set role as Admin for admin table
//
//        // Save to admin table
//        adminRepository.save(adminEntity);
//
//        // Create new User entity based on the DTO
//        User registrationEntity = new User();
//        registrationEntity.setFullName(registrationRequestDTO.getFullName());
//        registrationEntity.setEmail(registrationRequestDTO.getEmail());
//        registrationEntity.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
//        registrationEntity.setActive(false);
//        // Set the user role to SUPER_ADMIN from the backend (since you don't want to provide it dynamically)
//        registrationEntity.setRole(ERole.SUPER_ADMIN);
//
//        // Attempt to send the password-setting email
//        boolean emailSent = sendSetPasswordEmail(registrationEntity);
//
//        if (!emailSent) {
//            throw new IllegalArgumentException("Email sending failed. Registration aborted. Please check if your email is correct.");
//        }
//
//        // Save the user only if the email was sent successfully
//        return userRepository.save(registrationEntity);
//    }


    @Transactional
    public User registerUser(UserRequestDTO registrationRequestDTO) {
        // Check if the email already exists
        if (userRepository.existsByEmail(registrationRequestDTO.getEmail())) {
            throw new IllegalArgumentException("Error: Email is already in use!");
        }

        // Assign or create a group
        Group userGroup = null;
        if (registrationRequestDTO.getGroupName() != null && !registrationRequestDTO.getGroupName().trim().isEmpty()) {
            userGroup = groupRepository.findGroupByName(registrationRequestDTO.getGroupName())
                    .orElseGet(() -> {
                        Group newGroup = new Group();
                        newGroup.setName(registrationRequestDTO.getGroupName());
                        return groupRepository.save(newGroup);
                    });
        }

        // Save admin details in the admin table
        AdminRegistration adminEntity = new AdminRegistration();
        adminEntity.setFullName(registrationRequestDTO.getFullName());
        adminEntity.setDisplayName(registrationRequestDTO.getDisplayName());
        adminEntity.setEmail(registrationRequestDTO.getEmail());
        adminEntity.setOrganizationName(registrationRequestDTO.getOrganizationName());
        adminEntity.setOrganizationDomain(registrationRequestDTO.getOrganizationDomain());
        adminEntity.setOrganizationSize(registrationRequestDTO.getOrganizationSize());
        adminEntity.setToken(""); // Empty token as we are saving directly as an admin
        adminEntity.setPassword(""); // Initially no password
        adminEntity.setActive(false); // Admin account inactive by default
        adminEntity.setRole(ERole.SUPER_ADMIN); // Set role as Admin for admin table

        adminRepository.save(adminEntity);

        // Create and save user details
        User registrationEntity = new User();
        registrationEntity.setFullName(registrationRequestDTO.getFullName());
        registrationEntity.setEmail(registrationRequestDTO.getEmail());
        registrationEntity.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
        registrationEntity.setActive(false);
        registrationEntity.setRole(ERole.SUPER_ADMIN);

        // Assign group to the user
        if (userGroup != null) {
            registrationEntity.setGroup(userGroup);
        }


        // Configure user permissions based on group
        configureUserPermissions(adminEntity, registrationRequestDTO.getGroupName());

        // Attempt to send password setup email
        boolean emailSent = sendSetPasswordEmail(registrationEntity);

        if (!emailSent) {
            throw new IllegalArgumentException("Email sending failed. Registration aborted. Please check if your email is correct.");
        }

        return userRepository.save(registrationEntity);
    }


    private void configureUserPermissions(AdminRegistration adminRegistration, String groupName) {
        List<String> descriptions = new ArrayList<>();

        // If no group name provided or empty, use default permissions
        if (groupName == null || groupName.trim().isEmpty()) {
            configureDefaultPermissions(adminRegistration, descriptions);
            adminRegistration.setGroup(null);  // Explicitly set group to null
            adminRegistration.setDescriptions(descriptions);
            return;
        }

        Optional<Group> existingGroup = groupRepository.findGroupByName(groupName);

        if (existingGroup.isPresent()) {
            // If group exists, configure specific permissions
            configureGroupSpecificPermissions(adminRegistration, groupName, descriptions);
            adminRegistration.setGroup(existingGroup.get());
        } else {
            // If group doesn't exist, use default permissions
            log.warn("Group '{}' not found. Using default permissions.", groupName);
            configureDefaultPermissions(adminRegistration, descriptions);
            adminRegistration.setGroup(null);
        }

        adminRegistration.setDescriptions(descriptions);
    }

    private void configureDefaultPermissions(AdminRegistration adminRegistration, List<String> descriptions) {
        descriptions.addAll(Arrays.asList(
                "Doesn't belong to any group",
                "Can review all the changes",
                "Can perform all actions with comments",
                "The file favorite state is undefined"
        ));
        adminRegistration.setFavorite(null);
        adminRegistration.setAvatar(false);
        log.info("Configured default permissions for user: {}", adminRegistration.getEmail());
    }

    private void configureGroupSpecificPermissions(AdminRegistration adminRegistration, String groupName, List<String> descriptions) {
        switch (groupName.toLowerCase()) {
            case "group-2":
                setGroup2Permissions(adminRegistration, descriptions);
                break;
            case "group-3":
                setGroup3Permissions(adminRegistration, descriptions);
                break;
            default:
                throw new IllegalArgumentException("Invalid group name: " + groupName);
        }
    }

    private void setGroup2Permissions(AdminRegistration adminRegistration, List<String> descriptions) {
        descriptions.addAll(Arrays.asList(
                "Belongs to Group2",
                "Can review own changes and changes by users without groups",
                "Can view and edit comments from users without groups",
                "Can create files from editor"
        ));
        adminRegistration.setFavorite(true);
        adminRegistration.setAvatar(true);
    }

    private void setGroup3Permissions(AdminRegistration adminRegistration, List<String> descriptions) {
        descriptions.addAll(Arrays.asList(
                "Belongs to Group3",
                "Can review changes from Group2",
                "Can view comments from Group2 and Group3",
                "Cannot copy, download, or print files"
        ));
        adminRegistration.setFavorite(false);
        adminRegistration.setAvatar(true);
    }






    public boolean sendSetPasswordEmail(User registrationEntity) {
        try {
            // Generate a token for the password reset link
            String token = UUID.randomUUID().toString();
            registrationEntity.setToken(token);
            userRepository.save(registrationEntity); // Save token to the database

            // Construct the set-password link
            String setPasswordLink = "http://192.168.100.167:3000/set_password?token=" + token;

            // Prepare the email content
            String subject = "Set Your Password";
            String senderName = "DMS";
            String senderEmail = "lms@maplecloudtechnologies.com";

            String mailContent = "<p>Dear User,</p>";
            mailContent += "<p>To set your password, please click the following link:</p>";
            mailContent += "<p><a href=\"" + setPasswordLink + "\">Set Password</a></p>";
            mailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";

            // Create and configure the MIME message
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message);

            helper.setFrom(senderEmail, senderName); // Sender's email and name
            helper.setTo(registrationEntity.getEmail()); // Recipient's email
            helper.setSubject(subject); // Email subject
            helper.setText(mailContent, true); // Enable HTML content

            javaMailSender.send(message); // Send the email
            return true; // Email sent successfully
        } catch (UnsupportedEncodingException | MessagingException | MailSendException e) {
            System.out.println("Failed to send email: " + e.getMessage());
            return false; // Email sending failed
        }
    }



    // Find user by email
    public Optional<User> findUserByEmail(String email) {

        return userRepository.findByEmail(email);
    }

    // Set the password for the user after email confirmation
    public void setPassword(SetPasswordDTO passwordDTO) {
        Optional<User> optionalRegistrationEntity = userRepository.findByToken(passwordDTO.getToken());

        if (optionalRegistrationEntity.isPresent()) {
            User registrationEntity = optionalRegistrationEntity.get();

            // Check if password and confirmPassword match
            if (passwordDTO.getPassword().equals(passwordDTO.getConfirmPassword())) {
                // Hash and set the password
                registrationEntity.setPassword(hashPassword(passwordDTO.getPassword()));

                // Clear the token after password reset is complete
                registrationEntity.setToken(null);
                registrationEntity.setSetTokenExpiryDate(null);

                // Save the updated entity
                userRepository.save(registrationEntity);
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
        return userRepository.existsByEmail(email);
    }

    public Optional<User> findByEmail(String email) {

        return userRepository.findByEmail(email);
    }

    public List<AdminRegistration> findAll() {

        return adminRepository.findAll();
    }

    public Optional<Object> findAdminById(Long i) {
        return Optional.of(adminRepository.findById(i));
    }
}

