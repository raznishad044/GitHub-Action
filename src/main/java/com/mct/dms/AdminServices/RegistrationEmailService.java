package com.mct.dms.AdminServices;

import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.dto.UserRequestDTO;
import com.mct.dms.entities.*;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.AdminRepository;
import com.mct.dms.repositories.GroupRepository;
import com.mct.dms.repositories.UserPasswordRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.services.AuditLogService;
import com.mct.dms.services.FolderService;
import com.mct.dms.services.GroupServices;
import com.mct.dms.services.PermissionServices;
import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class RegistrationEmailService {


    @Value("${app.base-url-frontend}")
    private String baseUrl;


    @Value("${email.sender.name}")
    private String senderName;

    @Value("${email.sender.address}")
    private String senderEmail;

    @Value("${email.subject.set-password}")
    private String setPasswordSubject;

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

    @Autowired
    private GroupServices groupServices;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private PermissionServices permissionService;


    @Autowired
    private FolderService folderService;

    @Autowired
    private UserPasswordRepository userPasswordRepository;

    private static final String DEFAULT_EMAIL= "admin@maplecloudtechnologies.com";


    @PostConstruct
    public void initializeSuperAdmin() {

        if (userRepository.count() ==0) {
            User superAdmin = new User();
            superAdmin.setEmail(DEFAULT_EMAIL);
            superAdmin.setFullName("Admin User");
            superAdmin.setRole(ERole.SUPER_ADMIN);
            superAdmin.setActive(true);
            superAdmin.setPasswordRedirect(true);

            superAdmin = userRepository.save(superAdmin);
            UserPassword userPassword= new UserPassword();
            userPassword.setUserPassword(passwordEncoder.encode("Admin@123"));

            userPassword.setUser(superAdmin);

            userPasswordRepository.save(userPassword);
            superAdmin.setPassword(userPassword);
            // Set default group and permissions for SUPER_ADMIN
            Group superAdminGroup = groupRepository.findGroupByName("SUPPER_ADMIN_G")
                    .orElseGet(() -> {
                        Group newGroup = new Group();
                        newGroup.setName("SUPPER_ADMIN_G");
                        return groupRepository.save(newGroup);
                    });

            superAdmin.setGroup(superAdminGroup);

            // Create default permissions for SUPER_ADMIN
            List<Group> reviewGroups = List.of(superAdminGroup);
            List<Group> commentViewGroups = List.of(superAdminGroup);
            List<Group> commentEditGroups = List.of(superAdminGroup);
            List<Group> commentRemoveGroups = List.of(superAdminGroup);
            List<Group> userInfoGroups = List.of(superAdminGroup);

            Permission permission = permissionService.createPermission(
                    reviewGroups,
                    commentViewGroups,
                    commentEditGroups,
                    commentRemoveGroups,
                    userInfoGroups,
                    true,  // chat enabled
                    true   // protect enabled
            );

            superAdmin.setPermissionForEditor(permission);

            userRepository.save(superAdmin);
            log.info("Default SUPER_ADMIN user created with username 'admin@example.com'");
        }
    }

    @Transactional
    public List<UserRequestDTO> registerUser(List<UserRequestDTO> registrationRequestDTO) {
        List<UserRequestDTO> adminRegistrations = new ArrayList<>();
        String loggedInUserEmail = getLoggedInUserEmail();
        User loggedInUser = userRepository.findByEmailIgnoreCase(loggedInUserEmail)
                .orElseThrow(() -> new IllegalArgumentException("Logged in user not found"));


        for (UserRequestDTO registration : registrationRequestDTO) {
            try {
                if (userRepository.existsByEmail(registration.getEmail())) {
                    throw new IllegalArgumentException("Error: Email is already in use!");
                }

                if (registration.getRole() == ERole.SUPER_ADMIN && loggedInUser.getRole() != ERole.SUPER_ADMIN) {
                    log.warn("Unauthorized attempt to create SUPER_ADMIN by user: {}", loggedInUserEmail);
                    throw new SecurityException("You are not authorized to create a SUPER_ADMIN.");
                }


                Group adminGroup = null;
                if (registration.getGroupName() != null && !registration.getGroupName().trim().isEmpty()) {
                    adminGroup = groupRepository.findGroupByName(registration.getGroupName())
                            .orElseGet(() -> {
                                Group newGroup = new Group();
                                newGroup.setName(registration.getGroupName());
                                return groupRepository.save(newGroup);
                            });
                }

                User adminRegistration = processUserInvitation(registration, adminGroup);
                adminRegistrations.add(convertToDTO(adminRegistration));

                try {
                    sendSetPasswordEmail(adminRegistration);
                } catch (Exception e) {
                    log.error("Email sending failed for {}: {}", registration.getEmail(), e.getMessage());
                }

                AdminRegistration user = new AdminRegistration();
                user.setId(registration.getId());
                user.setEmail(registration.getEmail());
                user.setFullName(registration.getFullName());
                user.setActive(false);
                user.setRole(ERole.SUPER_ADMIN);
                user.setOrganizationSize(registration.getOrganizationSize());
                user.setOrganizationName(registration.getOrganizationName());
                user.setOrganizationDomain(registration.getOrganizationDomain());
                user.setDisplayName(registration.getDisplayName());

                adminRepository.save(user);
                auditLogService.logAction("INVITED USERS", "USER", adminRegistration.getId(), loggedInUserEmail);

            } catch (Exception e) {
                log.error("Failed to process invitation for user: {} - {}", registration.getEmail(), e.getMessage());
            }
        }

        if (adminRegistrations.isEmpty()) {
            throw new IllegalStateException("User registration failed. Registration aborted");
        }

        return adminRegistrations;
    }

    private User processUserInvitation(UserRequestDTO adminRegistrations, Group adminGroup) {
        validateInputs(adminRegistrations);

        User adminRegistration = createUser(
                adminRegistrations.getEmail(),
                adminRegistrations.getFullName(),
                adminRegistrations.getRole(),
                new ArrayList<>(),
                adminRegistrations.getGroupName(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                false,
                false,
                false,
                false
        );

        if (adminGroup != null) {
            adminRegistration.setGroup(adminGroup);
        }

        return adminRegistration;
    }

    private User createUser(String email, String fullName, ERole role,
                            List<String> description, String group, List<String> reviewGroups,
                            List<String> viewGroups, List<String> editGroups, List<String> removeGroups,
                            List<String> userInfoGroups, Boolean favoriteDoc, Boolean chat,
                            Boolean protect, Boolean avatar) {

        if (adminRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("User with email " + email + " already exists");
        }

        User adminRegistration = new User();
        adminRegistration.setEmail(email);
        adminRegistration.setFullName(fullName);
        adminRegistration.setRole(ERole.SUPER_ADMIN);
        adminRegistration.setActive(true);
        adminRegistration.setToken(UUID.randomUUID().toString());
        adminRegistration.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
        adminRegistration.setCreateDate(new Date());
        adminRegistration.setDescriptions(description);
        adminRegistration.setFavorite(favoriteDoc);
        adminRegistration.setAvatar(avatar);

        Group adminGroup = groupRepository.findGroupByName(group)
                .orElseGet(() -> groupServices.createGroup(group));

        adminRegistration.setGroup(adminGroup);

        List<Group> groupsReview = groupServices.createGroups(reviewGroups);
        List<Group> commentGroupsView = groupServices.createGroups(viewGroups);
        List<Group> commentGroupEdit = groupServices.createGroups(editGroups);
        List<Group> commentGroupsRemove = groupServices.createGroups(removeGroups);
        List<Group> usrInfoGroups = groupServices.createGroups(userInfoGroups);

        Permission permission = permissionService.createPermission(
                groupsReview,
                commentGroupsView,
                commentGroupEdit,
                commentGroupsRemove,
                usrInfoGroups,
                chat,
                protect
        );

        adminRegistration.setPermissionForEditor(permission);

        userRepository.save(adminRegistration);

        userRepository.findByEmailIgnoreCase(DEFAULT_EMAIL).ifPresent(userRepository::delete);
        return adminRegistration;
    }


    private void validateInputs(UserRequestDTO invitation) {
        if (invitation == null) {
            throw new IllegalArgumentException("User invitation cannot be null");
        }
        if (invitation.getEmail() == null || invitation.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (invitation.getFullName() == null || invitation.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be null or empty");
        }
        if (invitation.getRole() == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        if (adminRepository.findByEmail(invitation.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with email " + invitation.getEmail() + " already exists");
        }
    }

    public boolean sendSetPasswordEmail(User registrationEntity) {
        try {
            String mailContent = "<p>Dear " + registrationEntity.getFullName() + ",</p>";
            mailContent += "<p>You have been successfully registered with DMS.</p>";
            mailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";

            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message);

            helper.setFrom(senderEmail, senderName);
            helper.setTo(registrationEntity.getEmail());
            helper.setSubject("Registration Confirmation");
            helper.setText(mailContent, true);

            javaMailSender.send(message);
            return true;
        } catch (UnsupportedEncodingException | MessagingException | MailSendException e) {
            log.error("Failed to send registration confirmation email: {}", e.getMessage());
            return false;
        }
    }

    @Transactional
    public void setPassword(SetPasswordDTO passwordDTO) {
        Optional<User> optionalUser = userRepository.findByToken(passwordDTO.getToken());

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();

            if (passwordDTO.getPassword().equals(passwordDTO.getConfirmPassword())) {
                String hashedPassword = hashPassword(passwordDTO.getPassword());

                UserPassword userPassword = new UserPassword();
                userPassword.setUserPassword(hashedPassword);
                userPassword.setUser(user);
                userPasswordRepository.save(userPassword);
                user.setToken(null);
                user.setSetTokenExpiryDate(null);
                userRepository.save(user);
                folderService.createMyDriveFolder(user);
            } else {
                throw new IllegalArgumentException("Passwords do not match.");
            }
        } else {
            throw new IllegalArgumentException("Invalid or expired token.");
        }
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

    private UserRequestDTO convertToDTO(User adminRegistration) {
        if (adminRegistration == null) {
            System.out.println("User is null, skipping conversion.");
            return null;
        }
        UserRequestDTO dto = new UserRequestDTO();
        dto.setId(adminRegistration.getId());
        dto.setFullName(adminRegistration.getFullName());
        dto.setEmail(adminRegistration.getEmail());
        dto.setRole(adminRegistration.getRole());
        dto.setActive(adminRegistration.isActive());
        dto.setToken(adminRegistration.getToken());
        System.out.println("Converted user to DTO: " + dto);
        return dto;
    }

    private String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    public boolean existsByEmail(String email) {

        return userRepository.existsByEmail(email);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    public List<AdminRegistration> findAll() {
        return adminRepository.findAll();
    }

    public Optional<AdminRegistration> findAdminById(Long id) {
        return adminRepository.findById(id);
    }




//    @Transactional
//    public List<UserRequestDTO> registerUser(List<UserRequestDTO> registrationRequestDTO) {
//        List<UserRequestDTO> adminRegistrations = new ArrayList<>();
//        String loggedInUserEmail = getLoggedInUserEmail();
//
//        for (UserRequestDTO registration : registrationRequestDTO) {
//            try {
//                // Check if email already exists
//                if (userRepository.existsByEmail(registration.getEmail())) {
//                    throw new IllegalArgumentException("Error: Email is already in use!");
//                }
//
//                // Process user invitation
//                Group adminGroup = null;
//                if (registration.getGroupName() != null && !registration.getGroupName().trim().isEmpty()) {
//                    adminGroup = groupRepository.findGroupByName(registration.getGroupName())
//                            .orElseGet(() -> {
//                                Group newGroup = new Group();
//                                newGroup.setName(registration.getGroupName());
//                                return groupRepository.save(newGroup);
//                            });
//                }
//
//                User adminRegistration = processUserInvitation(registration, adminGroup);
//                adminRegistrations.add(convertToDTO(adminRegistration));
//
//                // Send email (optional)
//                try {
//                    sendSetPasswordEmail(adminRegistration);
//                } catch (Exception e) {
//                    log.error("Email sending failed for {}: {}", registration.getEmail(), e.getMessage());
//                    // Email failed, but we continue with the registration
//                }
//
//                // Save user in the database
//                AdminRegistration user = new AdminRegistration();
//                user.setEmail(registration.getEmail());
//                user.setFullName(registration.getFullName());
//                user.setActive(false);
//                user.setRole(ERole.SUPER_ADMIN);
//                user.setOrganizationSize(registration.getOrganizationSize());
//                user.setOrganizationName(registration.getOrganizationName());
//                user.setOrganizationDomain(registration.getOrganizationDomain());
//                user.setDisplayName(registration.getDisplayName());
//
//                adminRepository.save(user);
//                auditLogService.logAction("INVITED USERS", "USER", adminRegistration.getId(), loggedInUserEmail);
//
//            } catch (Exception e) {
//                log.error("Failed to process invitation for user: {} - {}", registration.getEmail(), e.getMessage());
//            }
//        }
//
//        if (adminRegistrations.isEmpty()) {
//            throw new IllegalStateException("User registration failed. Registration aborted");
//        }
//
//        return adminRegistrations;
//    }
//
//
//
//    private User processUserInvitation( UserRequestDTO adminRegistrations, Group adminGroup) {
//        validateInputs(adminRegistrations);
//
//        User adminRegistration = createUser(
//                adminRegistrations.getEmail(),
//                adminRegistrations.getFullName(),
//                adminRegistrations.getRole(),
//                new ArrayList<>(), // description
//                adminRegistrations.getGroupName(),
//                new ArrayList<>(), // reviewGroups
//                new ArrayList<>(), // viewGroups
//                new ArrayList<>(), // editGroups
//                new ArrayList<>(), // removeGroups
//                new ArrayList<>(), // userInfoGroups
//                false, // favoriteDoc
//                false, // chat
//                false, // protect
//                false // avatar
//
//        );
//
//        if (adminGroup != null) {
//            adminRegistration.setGroup(adminGroup);
//        }
//
//      //  adminRegistration.setRoles(Collections.singletonList(ERole.SUPER_ADMIN);
//        return adminRegistration;
//    }
//
//    private void configureUserPermissions(User adminRegistration, String groupName) {
//        List<String> descriptions = new ArrayList<>();
//
//        // If no group name provided or empty, use default permissions
//        if (groupName == null || groupName.trim().isEmpty()) {
//            configureDefaultPermissions(adminRegistration, descriptions);
//            adminRegistration.setGroup(null); // Explicitly set group to null
//            adminRegistration.setDescriptions(descriptions);
//            return;
//        }
//
//        Optional<Group> existingGroup = groupRepository.findGroupByName(groupName);
//        if (existingGroup.isPresent()) {
//            // If group exists, configure specific permissions
//            configureGroupSpecificPermissions(adminRegistration, groupName, descriptions);
//            adminRegistration.setGroup(existingGroup.get());
//        } else {
//            // If group doesn't exist, use default permissions
//            log.warn("Group '{}' not found. Using default permissions.", groupName);
//            configureDefaultPermissions(adminRegistration, descriptions);
//            adminRegistration.setGroup(null);
//        }
//
//        adminRegistration.setDescriptions(descriptions);
//    }
//
//    private void configureDefaultPermissions(User adminRegistration, List<String> descriptions) {
//        descriptions.addAll(Arrays.asList(
//                "Doesn't belong to any group",
//                "Can review all the changes",
//                "Can perform all actions with comments",
//                "The file favorite state is undefined"
//        ));
//        adminRegistration.setFavorite(null);
//        adminRegistration.setAvatar(false);
//        log.info("Configured default permissions for user: {}", adminRegistration.getEmail());
//    }
//
//    private void configureGroupSpecificPermissions(User adminRegistration, String groupName, List<String> descriptions) {
//        switch (groupName.toLowerCase()) {
//            case "group-2":
//                setGroup2Permissions(adminRegistration, descriptions);
//                break;
//            case "group-3":
//                setGroup3Permissions(adminRegistration, descriptions);
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid group name: " + groupName);
//        }
//    }
//
//    private void setGroup2Permissions(User adminRegistration, List<String> descriptions) {
//        descriptions.addAll(Arrays.asList(
//                "Belongs to Group2",
//                "Can review own changes and changes by users without groups",
//                "Can view and edit comments from users without groups",
//                "Can create files from editor"
//        ));
//        adminRegistration.setFavorite(true);
//        adminRegistration.setAvatar(true);
//    }
//
//    private void setGroup3Permissions(User adminRegistration, List<String> descriptions) {
//        descriptions.addAll(Arrays.asList(
//                "Belongs to Group3",
//                "Can review changes from Group2",
//                "Can view comments from Group2 and Group3",
//                "Cannot copy, download, or print files"
//        ));
//        adminRegistration.setFavorite(false);
//        adminRegistration.setAvatar(true);
//    }
//
//    private User createUser(String email, String fullName, ERole role,
//                                         List<String> description, String group, List<String> reviewGroups,
//                                         List<String> viewGroups, List<String> editGroups, List<String> removeGroups,
//                                         List<String> userInfoGroups, Boolean favoriteDoc, Boolean chat,
//                                         Boolean protect, Boolean avatar){
//
//        if (adminRepository.findByEmail(email).isPresent()){
//
//            throw new IllegalArgumentException("User with email "+email+"already exists");
//        }
//
//        User adminRegistration = new User();
//        adminRegistration.setEmail(email);
//        adminRegistration.setFullName(fullName);
//        adminRegistration.setRole(ERole.SUPER_ADMIN);
//        adminRegistration.setActive(true);
//        adminRegistration.setToken(UUID.randomUUID().toString());
//        adminRegistration.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
//        adminRegistration.setCreateDate(new Date());
//        adminRegistration.setDescriptions(description);
//        adminRegistration.setFavorite(favoriteDoc);
//        adminRegistration.setAvatar(avatar);
//
//        Group adminGroup = groupRepository.findGroupByName(group)
//                .orElseGet(()-> groupServices.createGroup(group));
//
//        adminRegistration.setGroup(adminGroup);
//
//        List<Group> groupsReview =groupServices.createGroups(reviewGroups);
//        List<Group> commentGroupsView =groupServices.createGroups(viewGroups);
//        List<Group> commentGroupEdit = groupServices.createGroups(editGroups);
//        List<Group> commentGroupsRemove=groupServices.createGroups(removeGroups);
//        List<Group> usrInfoGroups = groupServices.createGroups(userInfoGroups);
//
//        Permission permission = permissionService.createPermission(
//
//                groupsReview,
//                commentGroupsView,
//                commentGroupEdit,
//                commentGroupsRemove,
//                usrInfoGroups,
//                chat,
//                protect
//        );
//
//        adminRegistration.setPermissionForEditor(permission);
//
//        userRepository.save(adminRegistration);
//        return adminRegistration;
//    }
//
//    private void validateInputs(UserRequestDTO invitation) {
//        if (invitation == null) {
//            throw new IllegalArgumentException("User invitation cannot be null");
//        }
//        if (invitation.getEmail() == null || invitation.getEmail().trim().isEmpty()) {
//            throw new IllegalArgumentException("Email cannot be null or empty");
//        }
//        if (invitation.getFullName() == null || invitation.getFullName().trim().isEmpty()) {
//            throw new IllegalArgumentException("Full name cannot be null or empty");
//        }
//        if (invitation.getRole() == null) {
//            throw new IllegalArgumentException("Role cannot be null");
//        }
//        if (adminRepository.findByEmail(invitation.getEmail()).isPresent()) {
//            throw new IllegalArgumentException("User with email " + invitation.getEmail() + " already exists");
//        }
//    }
//
//    public boolean sendSetPasswordEmail(User registrationEntity) {
//        try {
//            // Construct the registration confirmation message
//            String mailContent = "<p>Dear " + registrationEntity.getFullName() + ",</p>";
//            mailContent += "<p>You have been successfully registered with DMS.</p>";
//            mailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";
//
//            // Create and configure the MIME message
//            MimeMessage message = javaMailSender.createMimeMessage();
//            MimeMessageHelper helper = new MimeMessageHelper(message);
//
//            helper.setFrom(senderEmail, senderName); // Sender's email and name
//            helper.setTo(registrationEntity.getEmail()); // Recipient's email
//            helper.setSubject("Registration Confirmation"); // Email subject
//            helper.setText(mailContent, true); // Enable HTML content
//
//            javaMailSender.send(message); // Send the email
//            return true; // Email sent successfully
//        } catch (UnsupportedEncodingException | MessagingException | MailSendException e) {
//            log.error("Failed to send registration confirmation email: {}", e.getMessage());
//            return false; // Email sending failed
//        }
//    }
//
////    public boolean sendSetPasswordEmail(User registrationEntity) {
////        try {
////            // Generate a token for the password reset link
////            String token = UUID.randomUUID().toString();
////            registrationEntity.setToken(token);
////            userRepository.save(registrationEntity); // Save token to the database
////
////            // Construct the set-password link
////            String setPasswordLink = baseUrl + "/set_password?token=" + token;
////            String mailContent = "<p>Dear User,</p>";
////            mailContent += "<p>To set your password, please click the following link:</p>";
////            mailContent += "<p><a href=\"" + setPasswordLink + "\">Set Password</a></p>";
////            mailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";
////
////            // Create and configure the MIME message
////            MimeMessage message = javaMailSender.createMimeMessage();
////            MimeMessageHelper helper = new MimeMessageHelper(message);
////
////            helper.setFrom(senderEmail, senderName); // Sender's email and name
////            helper.setTo(registrationEntity.getEmail()); // Recipient's email
////            helper.setSubject(setPasswordSubject); // Email subject
////            helper.setText(mailContent, true); // Enable HTML content
////
////            javaMailSender.send(message); // Send the email
////            return true; // Email sent successfully
////        } catch (UnsupportedEncodingException | MessagingException | MailSendException e) {
////            System.out.println("Failed to send email: " + e.getMessage());
////            return false; // Email sending failed
////        }
////    }
//
//
//
//    // Find user by email
//    public Optional<User> findUserByEmail(String email) {
//
//        return userRepository.findByEmail(email);
//    }
//
//    // Set the password for the user after email confirmation
////    public void setPassword(SetPasswordDTO passwordDTO) {
////        Optional<User> optionalRegistrationEntity = userRepository.findByToken(passwordDTO.getToken());
////
////        if (optionalRegistrationEntity.isPresent()) {
////            User registrationEntity = optionalRegistrationEntity.get();
////
////            // Check if password and confirmPassword match
////            if (passwordDTO.getPassword().equals(passwordDTO.getConfirmPassword())) {
////                // Hash and set the password
////                registrationEntity.setPassword(hashPassword(passwordDTO.getPassword()));
////
////                // Clear the token after password reset is complete
////                registrationEntity.setToken(null);
////                registrationEntity.setSetTokenExpiryDate(null);
////
////                // Save the updated entity
////                userRepository.save(registrationEntity);
////            } else {
////                throw new IllegalArgumentException("Passwords does not match.");
////            }
////        } else {
////            throw new IllegalArgumentException("Invalid or expired token.");
////        }
////    }
//
//    @Transactional
//    public void setPassword(SetPasswordDTO passwordDTO) {
//        Optional<User> optionalUser = userRepository.findByToken(passwordDTO.getToken());
//
//        if (optionalUser.isPresent()) {
//            User user = optionalUser.get();
//
//            // Check if password and confirmPassword match
//            if (passwordDTO.getPassword().equals(passwordDTO.getConfirmPassword())) {
//                String hashedPassword = hashPassword(passwordDTO.getPassword());
//
//                // Update password in User table
//                user.setPassword(hashedPassword);
//                user.setToken(null); // Clear token
//                user.setSetTokenExpiryDate(null);
//                userRepository.save(user);
//                folderService.createMyDriveFolder(user);
//                // Update password in Admin table if an entry exists
////                Optional<AdminRegistration> optionalAdmin = adminRepository.findByEmail(user.getEmail());
////                if (optionalAdmin.isPresent()) {
////                    AdminRegistration admin = optionalAdmin.get();
////                    admin.setPassword(hashedPassword);
////                    adminRepository.save(admin);
//
//                //}
//            } else {
//                throw new IllegalArgumentException("Passwords do not match.");
//            }
//        } else {
//            throw new IllegalArgumentException("Invalid or expired token.");
//        }
//    }
//
//
//    private String getLoggedInUserEmail() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        return authentication != null ? authentication.getName() : "Anonymous";
//    }
//
//    private UserRequestDTO convertToDTO(User adminRegistration) {
//        if (adminRegistration == null) {
//            System.out.println("User is null, skipping conversion.");
//            return null;
//        }
//        UserRequestDTO dto = new UserRequestDTO();
//        dto.setId(adminRegistration.getId());
//        dto.setFullName(adminRegistration.getFullName());
//        dto.setEmail(adminRegistration.getEmail());
//        dto.setRole(adminRegistration.getRole());
//        dto.setActive(adminRegistration.isActive());
//        dto.setToken(adminRegistration.getToken());
//        System.out.println("Converted user to DTO: " + dto);
//        return dto;
//    }



}

