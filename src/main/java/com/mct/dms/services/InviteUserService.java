package com.mct.dms.services;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.entities.*;
import com.mct.dms.entities.digitalSignature.KeyPairEntity;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.*;
import com.mct.dms.repositories.digitalSignature.KeyPairRepository;
import com.mct.dms.responseDto.InviteUserResponseDto;
import com.mct.dms.services.loggedInUserResolver.UserResolverService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.*;


@Service
@Transactional
public class InviteUserService {

    private static final Logger log = LoggerFactory.getLogger(InviteUserService.class);


    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmailService emailService;
    private  final AuditLogService auditLogService;

    private  final KeyPairRepository keyPairRepository;
    private final ActiveSessionRepository activeSessionRepository;


    public InviteUserService(UserRepository userRepository, DepartmentRepository departmentRepository, EmailService emailService, AuditLogService auditLogService, KeyPairRepository keyPairRepository, ActiveSessionRepository activeSessionRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.emailService = emailService;
        this.auditLogService = auditLogService;
        this.keyPairRepository = keyPairRepository;

        this.activeSessionRepository = activeSessionRepository;
    }

    @Value("${email.sender.name}")
    private String senderName;

    @Value("${email.sender.address}")
    private String senderEmail;

    @Value("${app.base-url-frontend}")
    private String baseUrlFrontend;
    @Value("${ad.domain}")
    private String  adDomain;


    @Autowired
    private PermissionRepo permissionRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private UserPasswordRepository userPasswordRepository;

    @Autowired
    private GroupRepository groupRepository;


    @Autowired
    private GroupServices groupServices;

    private static final String DEFAULT_EMAIL= "admin@maplecloudtechnologies.com";


//    @Autowired
//    private ActiveSessionRepository activeSessionRepository;

    @Autowired
    private PermissionServices permissionService;

    @Autowired
    private FolderService folderService;

    @Autowired
    private UserResolverService userResolverService;

    @Autowired
    private EmailNotificationService emailNotificationService;

    public Optional<User> findUserById(final Integer id) {
        log.debug("Finding user by ID: {}", id);
        return userRepository.findById(id);
    }

    @Transactional
    public InviteUserResponseDto inviteUsersWithDepartment(List<InviteUserDTO> userInvitations) {
        log.info("Starting user invitation process for {} users", userInvitations.size());
        List<InviteUserDTO> invitedUsers = new ArrayList<>();
        List<String> existingEmails = new ArrayList<>();
        List<String> existingAdUserPrincipalNames = new ArrayList<>();
        List<String> existingUserEmails = new ArrayList<>();

        User currentUser = userResolverService.resolveCurrentUser();
        String senderName = currentUser.getFullName();

        for (InviteUserDTO invitation : userInvitations) {
            try {
                log.debug("Processing invitation for email: {}", invitation.getEmail());

                // Check if the email already exists
                Optional<User> existingUserByEmail = userRepository.findByEmailIgnoreCase(invitation.getEmail());
                if (existingUserByEmail.isPresent()) {
                    log.warn("User with email {} is already registered.", invitation.getEmail());
                    existingEmails.add(invitation.getEmail());
                    continue; // Skip this invitation
                }

                // Check if the adUserPrincipalName already exists
                Optional<User> existingUserByAdUserPrincipalName = userRepository.findByAdUserPrincipalName(invitation.getAdUserPrincipalName());
                if (existingUserByAdUserPrincipalName.isPresent()) {
                    log.warn("User with AD username {} is already registered.", invitation.getAdUserPrincipalName());
                    existingAdUserPrincipalNames.add(invitation.getAdUserPrincipalName());
                    continue; // Skip this invitation
                }

                // Check if the userEmail already exists
                Optional<User> existingUserByUserEmail = userRepository.findByUserEmailIgnoreCase(invitation.getUserEmail());
                if (existingUserByUserEmail.isPresent()) {
                    log.warn("User with userEmail {} is already registered.", invitation.getUserEmail());
                    existingUserEmails.add(invitation.getUserEmail());
                    continue; // Skip this invitation
                }

                // Create or get group if specified
                Group userGroup = null;
                if (invitation.getGroupName() != null && !invitation.getGroupName().trim().isEmpty()) {
                    userGroup = groupRepository.findGroupByName(invitation.getGroupName())
                            .orElseGet(() -> {
                                Group newGroup = new Group();
                                newGroup.setName(invitation.getGroupName());
                                return groupRepository.save(newGroup);
                            });
                }

                User user = processUserInvitation(invitation, userGroup);
                invitedUsers.add(convertToDTO(user));

                // Fetch the department email of the invited user
                String departmentEmail = null;
                if (user.getDepartment() != null) {
                    departmentEmail = user.getDepartment().getDepartmentEmail();
                }

                // Send notification email to the department email
                if (departmentEmail != null && !departmentEmail.isEmpty()) {
                    String subject = "New User Invitation Notification";
                    String departmentNotification = senderName + " has invited " + invitation.getEmail() + " to the DMS.";
                    emailNotificationService.sendEmail(departmentEmail, subject, departmentNotification);
                    log.info("Notification email sent to department: {}", departmentEmail);
                }

                auditLogService.logAction("INVITED USERS", "User", user.getId(), currentUser.getEmail());
            } catch (Exception e) {
                log.error("Failed to process invitation for user: {} - {}", invitation.getEmail(), e.getMessage());
            }
        }

        InviteUserResponseDto responseDTO = new InviteUserResponseDto();
        responseDTO.setSuccessfullyRegisteredUsers(invitedUsers);
        responseDTO.setExistingEmails(existingEmails);
        responseDTO.setExistingAdUserPrincipalNames(existingAdUserPrincipalNames);
        responseDTO.setExistingUserEmails(existingUserEmails);

        log.info("User invitation process completed. Successfully invited: {}, Existing emails: {}, Existing AD usernames: {}, Existing user emails: {}",
                invitedUsers.size(), existingEmails.size(), existingAdUserPrincipalNames.size(), existingUserEmails.size());

        return responseDTO;
    }

    private User processUserInvitation(InviteUserDTO invitation, Group userGroup) {
        log.debug("Processing user invitation for: {}", invitation.getEmail());
        validateInputs(invitation);

        KeyPair keyPair = generateRSAKeyPair();
        String publicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        String privateKey = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

        User user = createUser(
                invitation.getEmail(),
                invitation.getFullName(),
                invitation.getRole(),
                new ArrayList<>(), invitation.getGroupName(),
                new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), false, false,
                false, false,
                invitation.getAdUserPrincipalName(),
                invitation.getUserEmail()
        );

        if (userGroup != null) {
            user.setGroup(userGroup);
        }

        log.debug("Saving user: {}", user.getEmail());
        user = userRepository.save(user);

        String rawPassword = invitation.getPassword();
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password must be provided for user " + invitation.getEmail());
        }

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String hashedPassword = passwordEncoder.encode(rawPassword);

        log.debug("Creating UserPassword entity for user: {}", user.getEmail());
        UserPassword userPassword = new UserPassword();
        userPassword.setUser(user); // Important: now user has ID
        userPassword.setUserPassword(hashedPassword);

        userPassword = userPasswordRepository.save(userPassword);

        user.setPassword(userPassword);

        user = userRepository.save(user);

        assignDepartment(user, invitation.getDepartmentName());
        configureUserPermissions(user, invitation.getGroupName());

        KeyPairEntity keyPairEntity = new KeyPairEntity();
        keyPairEntity.setPrivateKey(privateKey);
        keyPairEntity.setPublicKey(publicKey);
        keyPairEntity.setUserEmail(user.getEmail());
        keyPairEntity.setUser(user);
        user.setKeyPair(keyPairEntity);

        log.debug("Saving user with KeyPair entity: {}", user.getEmail());
        user = userRepository.save(user);

        folderService.createMyDriveFolder(user);
        sendInvitationEmail(user.getUserEmail(), user.getFullName());

//        // If the user is SUPER_ADMIN, then delete the default SUPER_ADMIN if it exists
//        if (invitation.getRole() == ERole.SUPER_ADMIN) {
//            userRepository.findByEmailIgnoreCase(DEFAULT_EMAIL).ifPresent(defaultUser -> {
//                log.info("Attempting to delete default user: {}", defaultUser.getEmail());
//
//                // Delete active sessions linked to this user
//                activeSessionRepository.deleteByUserId(defaultUser.getId());
//
//                // Now delete the user
//                userRepository.delete(defaultUser);
//                log.info("Default user deleted successfully.");
//            });
//        }

        log.info("User invitation processed successfully for: {}", user.getEmail());
        return user;
    }

    private KeyPair generateRSAKeyPair() {
        try {
            log.debug("Generating RSA key pair");
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            return keyPairGenerator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            log.error("Failed to generate RSA key pair", e);
            throw new RuntimeException("Failed to generate RSA key pair", e);
        }
    }


    private void assignDepartment(User user, String departmentName) {
        log.debug("Assigning department '{}' to user: {}", departmentName, user.getEmail());

        if (departmentName != null && !departmentName.trim().isEmpty()) {
            Department department = departmentRepository.findByDepartmentName(departmentName)
                    .orElseThrow(() -> new IllegalArgumentException(
                            String.format("Department '%s' not found", departmentName)));
            user.setDepartment(department);
        }
    }

    private void configureUserPermissions(User user, String groupName) {
        log.debug("Configuring permissions for user: {}", user.getEmail());
        List<String> descriptions = new ArrayList<>();

        // If no group name provided or empty, use default permissions
        if (groupName == null || groupName.trim().isEmpty()) {
            configureDefaultPermissions(user, descriptions);
            user.setGroup(null);  // Explicitly set group to null
            user.setDescriptions(descriptions);
            return;
        }

        Optional<Group> existingGroup = groupRepository.findGroupByName(groupName);

        if (existingGroup.isPresent()) {
            // If group exists, configure specific permissions
            configureGroupSpecificPermissions(user, groupName, descriptions);
            user.setGroup(existingGroup.get());
        } else {
            // If group doesn't exist, use default permissions
            log.warn("Group '{}' not found. Using default permissions.", groupName);
            configureDefaultPermissions(user, descriptions);
            user.setGroup(null);
        }

        user.setDescriptions(descriptions);
    }

    private void configureDefaultPermissions(User user, List<String> descriptions) {
        descriptions.addAll(Arrays.asList(
                "Doesn't belong to any group",
                "Can review all the changes",
                "Can perform all actions with comments",
                "The file favorite state is undefined"
        ));
        user.setFavorite(null);
        user.setAvatar(false);
        log.info("Configured default permissions for user: {}", user.getEmail());
    }

    private void configureGroupSpecificPermissions(User user, String groupName, List<String> descriptions) {
        switch (groupName.toLowerCase()) {
            case "group-2":
                setGroup2Permissions(user, descriptions);
                break;
            case "group-3":
                setGroup3Permissions(user, descriptions);
                break;
            default:
                throw new IllegalArgumentException("Invalid group name: " + groupName);
        }
    }

    private void setGroup2Permissions(User user, List<String> descriptions) {
        descriptions.addAll(Arrays.asList(
                "Belongs to Group2",
                "Can review own changes and changes by users without groups",
                "Can view and edit comments from users without groups",
                "Can create files from editor"
        ));
        user.setFavorite(true);
        user.setAvatar(true);
    }

    private void setGroup3Permissions(User user, List<String> descriptions) {
        descriptions.addAll(Arrays.asList(
                "Belongs to Group3",
                "Can review changes from Group2",
                "Can view comments from Group2 and Group3",
                "Cannot copy, download, or print files"
        ));
        user.setFavorite(false);
        user.setAvatar(true);
    }

    private User createUser(String email, String fullName, ERole role,
                            List<String> description, String group, List<String> reviewGroups,
                            List<String> viewGroups, List<String> editGroups, List<String> removeGroups,
                            List<String> userInfoGroups, Boolean favoriteDoc, Boolean chat,
                            Boolean protect, Boolean avatar, String adUserPrincipalName,String userEmail) {

        log.debug("Creating user with email: {}", email);

        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new IllegalArgumentException("User with email " + email + " already exists");
        }

        User users = userResolverService.resolveCurrentUser();

        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(false);
        user.setPasswordRedirect(true);
        user.setCreateDate(new Date());
        user.setCreatedBy(users.getEmail());
        user.setDescriptions(description);
        user.setFavorite(favoriteDoc);
        user.setAvatar(avatar);
        user.setUserEmail(userEmail);


        // Auto append domain if not already present
        if (adUserPrincipalName != null && !adUserPrincipalName.contains("@")) {
            adUserPrincipalName = adUserPrincipalName + "@" + adDomain;
        }
        user.setAdUserPrincipalName(adUserPrincipalName);  // Setting the new field
        Group userGroup = groupRepository.findGroupByName(group)
                .orElseGet(() -> groupServices.createGroup(group));
        user.setGroup(userGroup);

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

        user.setPermissionForEditor(permission);
        log.debug("Saving user: {}", email);
        userRepository.save(user);
        return user;
    }

    private void validateInputs(InviteUserDTO invitation) {
        log.debug("Validating inputs for invitation: {}", invitation.getEmail());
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
        if (userRepository.findByEmailIgnoreCase(invitation.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with email " + invitation.getEmail() + " already exists");
        }
    }

        private void sendInvitationEmail(String email, String fullName) {
            log.debug("Sending invitation email to: {}", email);
        String emailContent = "<p>Dear " + fullName + ",</p>";
        emailContent += "<p>You have been successfully registered with Maple Doc Stream</p>";
        emailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";

        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message);
            helper.setFrom(senderEmail, senderName);
            helper.setTo(email);
            helper.setSubject("Registration completed");
            helper.setText(emailContent, true);

            javaMailSender.send(message);
            log.info("Invitation email sent successfully to: {}", email);
           // log.info("Invitation email sent successfully.");
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("Failed to send email: " + e.getMessage());
        }
    }

//    private void sendInvitationEmail(String email, String fullName, String token) {
//        String setPasswordLink = baseUrlFrontend + "/invite_user_pass?token=" + token;
//
//        String emailContent = "<p>Dear " + fullName + ",</p>";
//        emailContent += "<p>For set your password, please click the following link:</p>";
//        emailContent += "<p><a href=\"" + setPasswordLink + "\">Set Password</a></p>";
//        emailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";
//
//        try {
//            MimeMessage message = javaMailSender.createMimeMessage();
//            MimeMessageHelper helper = new MimeMessageHelper(message);
//            helper.setFrom(senderEmail, senderName);
//            helper.setTo(email);
//            helper.setSubject("Set Your Password");
//            helper.setText(emailContent, true);
//
//            javaMailSender.send(message);
//            log.info("Invitation email sent successfully.");
//        } catch (UnsupportedEncodingException | MessagingException e) {
//            log.error("Failed to send email: " + e.getMessage());
//        }
//    }

//    private String getLoggedInUserEmail() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        return authentication != null ? authentication.getName() : "Anonymous";
//    }

    private InviteUserDTO convertToDTO(User user) {
        if (user == null) {
            log.warn("User is null, skipping conversion.");
            System.out.println("User is null, skipping conversion.");
            return null;
        }

        InviteUserDTO dto = new InviteUserDTO();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        if (user.getPassword() != null) {
            dto.setPassword(user.getPassword().getUserPassword());
        } else {
            dto.setPassword(null);
        }

        if (user.getDepartment() != null) {
            dto.setDepartmentName(user.getDepartment().getDepartmentName()); // Assuming Department entity has "departmentName" field
        } else {
            dto.setDepartmentName(null);
        }
        System.out.println("Converted user to DTO: " + dto);
        log.debug("Converted user to DTO: {}", dto);
        return dto;
    }
}
