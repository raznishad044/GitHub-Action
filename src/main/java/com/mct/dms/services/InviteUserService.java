package com.mct.dms.services;

import java.io.UnsupportedEncodingException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.*;

import com.mct.dms.entities.digitalSignature.KeyPairEntity;
import com.mct.dms.repositories.*;
import com.mct.dms.repositories.digitalSignature.KeyPairRepository;
import com.mct.dms.responseDto.InviteUserResponseDto;
import com.mct.dms.services.loggedInUserResolver.UserResolverService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.Group;
import com.mct.dms.entities.Permission;
import com.mct.dms.entities.User;
import com.mct.dms.enumerator.ERole;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;


@Service
@Transactional
public class InviteUserService {

    private static final Logger log = LoggerFactory.getLogger(InviteUserService.class);

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmailService emailService;
    private final AuditLogService auditLogService;
    private final KeyPairRepository keyPairRepository;
    private final ActiveSessionRepository activeSessionRepository;

    @Value("${email.sender.name}")
    private String senderName;

    @Value("${email.sender.address}")
    private String senderEmail;

    @Value("${app.base-url-frontend}")
    private String baseUrlFrontend;

    @Value("${ad.domain}")
    private String adDomain;

    private static final String DEFAULT_EMAIL = "admin@maplecloudtechnologies.com";

    @Autowired
    @Qualifier("cacheManager")
    private CacheManager cacheManager;

    @Autowired
    private PermissionRepo permissionRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupServices groupServices;

    @Autowired
    private PermissionServices permissionService;

    @Autowired
    private FolderService folderService;

    @Autowired
    private UserResolverService userResolverService;

    @Autowired
    private EmailNotificationService emailNotificationService;

    public InviteUserService(UserRepository userRepository, DepartmentRepository departmentRepository, EmailService emailService,
                             AuditLogService auditLogService, KeyPairRepository keyPairRepository,
                             ActiveSessionRepository activeSessionRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.emailService = emailService;
        this.auditLogService = auditLogService;
        this.keyPairRepository = keyPairRepository;
        this.activeSessionRepository = activeSessionRepository;
    }

    public InviteUserResponseDto inviteUsersWithDepartment(List<InviteUserDTO> userInvitations) {
        List<InviteUserDTO> invitedUsers = new ArrayList<>();
        List<String> existingEmails = new ArrayList<>();
        List<String> existingAdUserPrincipalNames = new ArrayList<>();
        List<String> existingUserEmails = new ArrayList<>();

        User currentUser = userResolverService.resolveCurrentUser();
        String senderName = currentUser.getFullName();

        for (InviteUserDTO invitation : userInvitations) {
            try {
                if (userRepository.findByEmailIgnoreCase(invitation.getEmail()).isPresent()) {
                    existingEmails.add(invitation.getEmail());
                    continue;
                }

                if (userRepository.findByAdUserPrincipalName(invitation.getAdUserPrincipalName()).isPresent()) {
                    existingAdUserPrincipalNames.add(invitation.getAdUserPrincipalName());
                    continue;
                }

                if (userRepository.findByUserEmailIgnoreCase(invitation.getUserEmail()).isPresent()) {
                    existingUserEmails.add(invitation.getUserEmail());
                    continue;
                }

//                Group userGroup = null;
//                if (invitation.getGroupName() != null && !invitation.getGroupName().isEmpty()) {
//                    userGroup = groupRepository.findGroupByName(invitation.getGroupName())
//                            .orElseGet(() -> groupRepository.save(new Group(invitation.getGroupName())));
//                }

                Group userGroup = null;
                if (invitation.getGroupName() != null && !invitation.getGroupName().isEmpty()) {
                    userGroup = groupRepository.findGroupByName(invitation.getGroupName())
                            .orElseGet(() -> {
                                Group newGroup = new Group();
                                newGroup.setName(invitation.getGroupName());
                                return groupRepository.save(newGroup);
                            });
                }


                User user = processUserInvitation(invitation, userGroup);
                invitedUsers.add(convertToDTO(user));

                if (user.getDepartment() != null && user.getDepartment().getDepartmentEmail() != null) {
                    emailNotificationService.sendEmail(
                            user.getDepartment().getDepartmentEmail(),
                            "New User Invitation Notification",
                            senderName + " has invited " + invitation.getEmail() + " to the DMS.");
                }

                auditLogService.logAction("INVITED USERS", "User", user.getId(), currentUser.getEmail());
            } catch (Exception e) {
                log.error("Error processing invitation for {}: {}", invitation.getEmail(), e.getMessage());
            }
        }

        InviteUserResponseDto response = new InviteUserResponseDto();
        response.setSuccessfullyRegisteredUsers(invitedUsers);
        response.setExistingEmails(existingEmails);
        response.setExistingAdUserPrincipalNames(existingAdUserPrincipalNames);
        response.setExistingUserEmails(existingUserEmails);
        return response;
    }

    private User processUserInvitation(InviteUserDTO dto, Group group) {
        validateInputs(dto);

        KeyPair kp = generateRSAKeyPair();
        String publicKey = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
        String privateKey = Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded());

        User user = createUser(dto.getEmail(), dto.getFullName(), dto.getRole(),
                new ArrayList<>(), dto.getGroupName(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                false, true, true, false,
                dto.getAdUserPrincipalName(), dto.getUserEmail());

        if (dto.getRole() == ERole.SUPER_ADMIN) {
            userRepository.findByEmailIgnoreCase(DEFAULT_EMAIL).ifPresent(defaultUser -> {
                activeSessionRepository.deleteByUserId(defaultUser.getId());
                userRepository.delete(defaultUser);
            });
        }

        if (group != null) {
            user.setGroup(group);
        }

        assignDepartment(user, dto.getDepartmentName());
        configureUserPermissions(user, dto.getGroupName());

        String password = dto.getPassword();
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password must be provided");
        }

        user.setPassword(new BCryptPasswordEncoder().encode(password));

        KeyPairEntity keyEntity = new KeyPairEntity();
        keyEntity.setPrivateKey(privateKey);
        keyEntity.setPublicKey(publicKey);
        keyEntity.setUserEmail(user.getEmail());
        keyEntity.setUser(user);
        user.setKeyPair(keyEntity);

        user = userRepository.save(user);
        folderService.createMyDriveFolder(user);
        sendInvitationEmail(user.getUserEmail(), user.getFullName());
        return user;
    }

    private void assignDepartment(User user, String departmentName) {
        if (departmentName != null && !departmentName.trim().isEmpty()) {
            Department dept = departmentRepository.findByDepartmentName(departmentName)
                    .orElseThrow(() -> new IllegalArgumentException("Department '" + departmentName + "' not found"));
            user.setDepartment(dept);
        }
    }

    private void configureUserPermissions(User user, String groupName) {
        List<String> descriptions = new ArrayList<>();

        if (groupName == null || groupName.trim().isEmpty()) {
            configureDefaultPermissions(user, descriptions);
            user.setGroup(null);
        } else {
            Optional<Group> group = groupRepository.findGroupByName(groupName);
            if (group.isPresent()) {
                configureGroupSpecificPermissions(user, groupName, descriptions);
                user.setGroup(group.get());
            } else {
                configureDefaultPermissions(user, descriptions);
                user.setGroup(null);
            }
        }
        user.setDescriptions(descriptions);
    }

    private void configureDefaultPermissions(User user, List<String> descriptions) {
        descriptions.addAll(List.of(
                "Doesn't belong to any group",
                "Can review all the changes",
                "Can perform all actions with comments",
                "The file favorite state is undefined"
        ));
        user.setFavorite(null);
        user.setAvatar(false);
    }

    private void configureGroupSpecificPermissions(User user, String groupName, List<String> descriptions) {
        switch (groupName.toLowerCase()) {
            case "group-2" -> setGroup2Permissions(user, descriptions);
            case "group-3" -> setGroup3Permissions(user, descriptions);
            default -> throw new IllegalArgumentException("Invalid group name: " + groupName);
        }
    }

    private void setGroup2Permissions(User user, List<String> descriptions) {
        descriptions.addAll(List.of(
                "Belongs to Group2",
                "Can review own changes and changes by users without groups",
                "Can view and edit comments from users without groups",
                "Can create files from editor"
        ));
        user.setFavorite(true);
        user.setAvatar(true);
    }

    private void setGroup3Permissions(User user, List<String> descriptions) {
        descriptions.addAll(List.of(
                "Belongs to Group3",
                "Has restricted document editing",
                "Can only comment on assigned documents",
                "No access to shared folder"
        ));
        user.setFavorite(false);
        user.setAvatar(true);
    }

    private KeyPair generateRSAKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating RSA key", e);
        }
    }

    private User createUser(String email, String fullName, ERole role,
                            List<String> description, String group, List<String> reviewGroups,
                            List<String> viewGroups, List<String> editGroups, List<String> removeGroups,
                            List<String> userInfoGroups, Boolean favoriteDoc, Boolean chat,
                            Boolean protect, Boolean avatar, String adUserPrincipalName,String userEmail) {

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
//        user.setToken(UUID.randomUUID().toString());
//        user.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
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
//      user.setAdUserPrincipalName(adUserPrincipalName);  // Setting the new field if you will pass the domain name manually

        Group userGroup = groupRepository.findGroupByName(group)
                .orElseGet(() -> groupServices.createGroup(group));
        user.setGroup(userGroup);

        List<Group> groupsReview = groupServices.createGroups(reviewGroups);
        List<Group> commentGroupsView = groupServices.createGroups(viewGroups);
        List<Group> commentGroupEdit = groupServices.createGroups(editGroups);
        List<Group> commentGroupsRemove = groupServices.createGroups(removeGroups);
        List<Group> usrInfoGroups = groupServices.createGroups(userInfoGroups);

        Set<Permission>  permission = permissionService.createPermission(
                groupsReview,
                commentGroupsView,
                commentGroupEdit,
                commentGroupsRemove,
                usrInfoGroups,
                chat,
                protect
        );

        user.setPermissionForEditor(permission);

        userRepository.save(user);
        return user;
    }

    private void validateInputs(InviteUserDTO invitation) {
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

        String emailContent = "<p>Dear " + fullName + ",</p>";
        emailContent += "<p>You have been successfully registered with DMS</p>";
        emailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";

        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message);
            helper.setFrom(senderEmail, senderName);
            helper.setTo(email);
            helper.setSubject("Registration completed");
            helper.setText(emailContent, true);

            javaMailSender.send(message);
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
            System.out.println("User is null, skipping conversion.");
            return null;
        }

        InviteUserDTO dto = new InviteUserDTO();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        dto.setPassword(user.getPassword());
        if (user.getDepartment() != null) {
            dto.setDepartmentName(user.getDepartment().getDepartmentName()); // Assuming Department entity has "departmentName" field
        } else {
            dto.setDepartmentName(null);
        }

        System.out.println("Converted user to DTO: " + dto);
        return dto;
    }

}
