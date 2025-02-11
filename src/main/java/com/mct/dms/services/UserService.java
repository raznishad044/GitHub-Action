package com.mct.dms.services;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.entities.*;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.*;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.CacheManager;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmailService emailService;

    @Autowired
    @Qualifier("cacheManager")
    private CacheManager cacheManager;   // For in-memory caching (e.g., usersWithRoles)

    @Autowired
    private PermissionRepo permissionRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private JavaMailSender javaMailSender;


    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private AuditLogService auditLogService;
    private GroupServices groupServices;

    @Autowired
    private PermissionServices permissionService;

    public UserService(UserRepository userRepository, DepartmentRepository departmentRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.emailService = emailService;
    }





        public Optional<User> findUserById(final Integer id) {
            return userRepository.findById(id);
        }

//    public User createUser(final String name, final String email, final List<String> description, final String group,
//                           final List<String> reviewGroups, final List<String> viewGroups, final List<String> editGroups,
//                           final List<String> removeGroups, final List<String> userInfoGroups, final Boolean favoriteDoc,
//                           final Boolean chat, final Boolean protect, final Boolean avatar) {
//
//        if (userRepository.findByEmail(email).isPresent()) {
//            throw new IllegalArgumentException("User with email " + email + " already exists");
//        }
//
//        User newUser = new User();
//        newUser.setName(name);
//        newUser.setEmail(email);
//        newUser.setDescriptions(description);
//        newUser.setFavorite(favoriteDoc);
//        newUser.setAvatar(avatar);
//
//        // Check if the group exists; if not, create it
//        Group userGroup = groupRepository.findGroupByName(group)
//                .orElseGet(() -> groupServices.createGroup(group));
//        newUser.setGroup(userGroup);
//
//        List<Group> groupsReview = groupServices.createGroups(reviewGroups);
//        List<Group> commentGroupsView = groupServices.createGroups(viewGroups);
//        List<Group> commentGroupEdit = groupServices.createGroups(editGroups);
//        List<Group> commentGroupsRemove = groupServices.createGroups(removeGroups);
//        List<Group> usrInfoGroups = groupServices.createGroups(userInfoGroups);
//
//        Permission permission = permissionService.createPermission(
//                groupsReview,
//                commentGroupsView,
//                commentGroupEdit,
//                commentGroupsRemove,
//                usrInfoGroups,
//                chat,
//                protect
//        );
//
//        newUser.setPermissionForEditor(permission);
//
//        userRepository.save(newUser);
//        log.info("User created successfully with ID: {}", newUser.getId());
//        return newUser;
//    }
//
//    // Create permissions
////            Permission permission = permissionService.createPermission(
////                    groupRepository.createGroups(reviewGroups),
////                    groupRepository.createGroups(viewGroups),
////                    groupRepository.createGroups(editGroups),
////                    groupRepository.createGroups(removeGroups),
////                    groupRepository.createGroups(userInfoGroups),
////                    chat, protect
////            );
////            newUser.setPermissions(permission);
//
//            // Save the new user
//
//
//
//    @Transactional
//    public List<InviteUserDTO> inviteUsersWithDepartment(List<InviteUserDTO> userInvitations) {
//        List<InviteUserDTO> invitedUsers = new ArrayList<>();
//        String loggedInUserEmail = getLoggedInUserEmail();
//
//        for (InviteUserDTO invitation : userInvitations) {
//            try {
//                Group userGroup = null;
//                if (invitation.getGroupName() != null && !invitation.getGroupName().trim().isEmpty()) {
//                    userGroup = groupRepository.findGroupByName(invitation.getGroupName())
//                            .orElseGet(() -> {
//                                Group newGroup = new Group();
//                                newGroup.setName(invitation.getGroupName());
//                                return groupRepository.save(newGroup);
//                            });
//                }
//
//                User user = processUserInvitation(invitation, userGroup);
//                invitedUsers.add(convertToDTO(user));
//                auditLogService.logAction("INVITED USERS", "User", user.getId(), loggedInUserEmail);
//            } catch (Exception e) {
//                log.error("Failed to process invitation for user: {} - {}", invitation.getEmail(), e.getMessage());
//            }
//        }
//        return invitedUsers;
//    }
//
//    private User processUserInvitation(InviteUserDTO invitation, Group userGroup) {
//        validateInputs(invitation);
//        User user = createUser(invitation.getFullName(), invitation.getEmail(), Collections.emptyList(),
//                invitation.getGroupName(), Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
//                Collections.emptyList(), Collections.emptyList(), false, false, false, false);
//
//        if (userGroup != null) {
//            user.setGroup(userGroup);
//        }
//        assignDepartment(user, invitation.getDepartmentName());
//        configureUserPermissions(user, invitation.getGroupName());
//
//        user = userRepository.save(user);
//
//        if (user.getToken() != null) {
//            sendInvitationEmail(user.getEmail(), user.getFullName(), user.getToken());
//        } else {
//            log.warn("Token generation failed for user: {}", user.getEmail());
//        }
//
//        return user;
//    }
//
//    private void assignDepartment(User user, String departmentName) {
//        if (departmentName != null && !departmentName.trim().isEmpty()) {
//            Department department = departmentRepository.findByDepartmentName(departmentName)
//                    .orElseThrow(() -> new IllegalArgumentException(String.format("Department '%s' not found", departmentName)));
//            user.setDepartment(department);
//        }
//    }
//
//    private void configureUserPermissions(User user, String groupName) {
//        List<String> descriptions = new ArrayList<>();
//        if (groupName == null || groupName.trim().isEmpty()) {
//            configureDefaultPermissions(user, descriptions);
//            user.setGroup(null);
//            user.setDescriptions(descriptions);
//            return;
//        }
//
//        Optional<Group> existingGroup = groupRepository.findGroupByName(groupName);
//        if (existingGroup.isPresent()) {
//            configureGroupSpecificPermissions(user, groupName, descriptions);
//            user.setGroup(existingGroup.get());
//        } else {
//            log.warn("Group '{}' not found. Using default permissions.", groupName);
//            configureDefaultPermissions(user, descriptions);
//            user.setGroup(null);
//        }
//        user.setDescriptions(descriptions);
//    }
//
//    private void configureDefaultPermissions(User user, List<String> descriptions) {
//        descriptions.addAll(Arrays.asList(
//                "Doesn't belong to any group",
//                "Can review all the changes",
//                "Can perform all actions with comments",
//                "The file favorite state is undefined"
//        ));
//        user.setFavorite(null);
//        user.setAvatar(false);
//    }
//
//    private void configureGroupSpecificPermissions(User user, String groupName, List<String> descriptions) {
//        switch (groupName.toLowerCase()) {
//            case "group-2":
//                setGroup2Permissions(user, descriptions);
//                break;
//            case "group-3":
//                setGroup3Permissions(user, descriptions);
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid group name: " + groupName);
//        }
//    }
//
//    private void setGroup2Permissions(User user, List<String> descriptions) {
//        descriptions.addAll(Arrays.asList(
//                "Belongs to Group2",
//                "Can review own changes and changes by users without groups",
//                "Can view and edit comments from users without groups",
//                "Can create files from editor"
//        ));
//        user.setFavorite(true);
//        user.setAvatar(true);
//    }
//
//    private void setGroup3Permissions(User user, List<String> descriptions) {
//        descriptions.addAll(Arrays.asList(
//                "Belongs to Group3",
//                "Can review changes from Group2",
//                "Can view comments from Group2 and Group3",
//                "Cannot copy, download, or print files"
//        ));
//        user.setFavorite(false);
//        user.setAvatar(true);
//    }
//
//    private void validateInputs(InviteUserDTO invitation) {
//        if (invitation == null || invitation.getEmail() == null || invitation.getFullName() == null) {
//            throw new IllegalArgumentException("Invalid user invitation data");
//        }
//    }
//
//        private void sendInvitationEmail(String email, String fullName, String token) {
//            String resetLink = "http://your-website.com/invite_user_pass?token=" + token;
//            String senderName = "DMS";
//            String senderEmail = "lms@maplecloudtechnologies.com";
//            String emailContent = "<p>Dear " + fullName + ",</p>";
//            emailContent += "<p>To set your password, please click the following link:</p>";
//            emailContent += "<p><a href=\"" + resetLink + "\">Set Password</a></p>";
//            emailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";
//
//            try {
//                MimeMessage message = javaMailSender.createMimeMessage();
//                MimeMessageHelper helper = new MimeMessageHelper(message);
//                helper.setFrom(senderEmail, senderName);
//                helper.setTo(email);
//                helper.setSubject("Set Your Password");
//                helper.setText(emailContent, true);
//                javaMailSender.send(message);
//                log.info("Invitation email sent successfully.");
//            } catch (UnsupportedEncodingException | MessagingException e) {
//                log.error("Failed to send email: " + e.getMessage());
//            }
//        }

//        private String getLoggedInUserEmail() {
//            // Implement logic to retrieve the logged-in user's email
//            return "loggedInUser@example.com";
//        }

//        private InviteUserDTO convertToDTO(User user) {
//            // Implement conversion logic from User to InviteUserDTO
//            return new InviteUserDTO();
//        }



    public List<InviteUserDTO> inviteUsersWithDepartment(List<InviteUserDTO> userInvitations) {
        List<InviteUserDTO> invitedUsers = new ArrayList<>();
        String loggedInUserEmail = getLoggedInUserEmail();


        for (InviteUserDTO invitation : userInvitations) {
            try {
                // Create or get group first if specified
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
                auditLogService.logAction("INVITED USERS", "User", user.getId(), loggedInUserEmail);
            } catch (Exception e) {
                log.error("Failed to process invitation for user: {} - {}",
                        invitation.getEmail(), e.getMessage());
            }
        }
        return invitedUsers;
    }

    private User processUserInvitation(InviteUserDTO invitation, Group userGroup) {
        validateInputs(invitation);

        User user = createUser(invitation.getEmail(),
                invitation.getFullName(),
                invitation.getRole());

        if (userGroup != null) {
            user.setGroup(userGroup);
        }


        assignDepartment(user, invitation.getDepartmentName());
        configureUserPermissions(user, invitation.getGroupName());

        user = userRepository.save(user);
        sendInvitationEmail(user.getEmail(), user.getFullName(), user.getToken());

        return user;
    }

    private void assignDepartment(User user, String departmentName) {
        if (departmentName != null && !departmentName.trim().isEmpty()) {
            Department department = departmentRepository.findByDepartmentName(departmentName)
                    .orElseThrow(() -> new IllegalArgumentException(
                            String.format("Department '%s' not found", departmentName)));
            user.setDepartment(department);
        }
    }

    private void configureUserPermissions(User user, String groupName) {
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

    private User createUser(String email, String fullName, ERole role

                        ) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(true);
        user.setToken(UUID.randomUUID().toString());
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
        if (userRepository.findByEmail(invitation.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with email " + invitation.getEmail() + " already exists");
        }
    }

    private void sendInvitationEmail(String email, String fullName, String token) {
        String resetLink = "http://your-website.com/invite_user_pass?token=" + token;

        String senderName = "DMS";  // Sender's name
        String senderEmail = "lms@maplecloudtechnologies.com";  // Sender's email

        String emailContent = "<p>Dear " + fullName + ",</p>";
        emailContent += "<p>To set your password, please click the following link:</p>";
        emailContent += "<p><a href=\"" + resetLink + "\">Set Password</a></p>";
        emailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";

        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message);
            helper.setFrom(senderEmail, senderName);
            helper.setTo(email);
            helper.setSubject("Set Your Password");
            helper.setText(emailContent, true);

            javaMailSender.send(message);
            log.info("Invitation email sent successfully.");
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("Failed to send email: " + e.getMessage());
        }
    }


    public List<InviteUserDTO> inviteUsers(List<InviteUserDTO> userInvitations) {
        List<InviteUserDTO> invitedUsers = new ArrayList<>();
        String loggedInUserEmail = getLoggedInUserEmail();

        for (InviteUserDTO userInvitation : userInvitations) {
            if (userInvitation.getEmail() == null || userInvitation.getFullName() == null || userInvitation.getRole() == null) {
                throw new IllegalArgumentException("Email, full name, and role must not be null.");
            }
            User user = new User();
            user.setEmail(userInvitation.getEmail());
            user.setFullName(userInvitation.getFullName());
            user.setRole(userInvitation.getRole());
            user.setActive(false); // Default inactive
            user.setCreatedBy(loggedInUserEmail);

            userRepository.save(user);

            auditLogService.logAction("INVITE_USER", "User", user.getId(), loggedInUserEmail);
            invitedUsers.add(userInvitation);
        }

        return invitedUsers;
    }


    @Transactional
    public User updateUserById(InviteUserDTO inviteUserDTO) {
        User user = userRepository.findById(Math.toIntExact(inviteUserDTO.getId()))
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Id " + inviteUserDTO.getId()));

        if (inviteUserDTO.getFullName() != null) {
            user.setFullName(inviteUserDTO.getFullName());
        }

        if (inviteUserDTO.getEmail() != null) {
            if (!inviteUserDTO.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(inviteUserDTO.getEmail())) {
                throw new IllegalArgumentException("Error: Email " + inviteUserDTO.getEmail() + " is already taken.");
            }
            user.setEmail(inviteUserDTO.getEmail());
        }

        if (inviteUserDTO.getRole() != null) {
            user.setRole(inviteUserDTO.getRole());
        }

        if (inviteUserDTO.getDepartmentName() != null) {
            Department department = departmentRepository.findByDepartmentName(inviteUserDTO.getDepartmentName())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Department with name " + inviteUserDTO.getDepartmentName() + " not found."));
            user.setDepartment(department);
        }

        String loggedInUserEmail = getLoggedInUserEmail();

        user.setModifiedBy(loggedInUserEmail);
        user.setModifiedDate(LocalDateTime.now());

        // Save the updated user
        User updatedUser = userRepository.save(user);

        // Log the update action
        auditLogService.logAction("UPDATE_USER", "User", updatedUser.getId(), loggedInUserEmail);

        return updatedUser;
    }


    /**
     * Get all users
     */
    public List<InviteUserDTO> getAllUsers() {
        List<User> users = userRepository.findAll(); // Fetch UserEntity from DB
        List<InviteUserDTO> userDTOs = new ArrayList<>();

        for (User user : users) {
            userDTOs.add(convertToDTO(user)); // Convert each UserEntity to InviteUserDTO
        }

        return userDTOs;
    }

    /**
     * Converts UserEntity to InviteUserDTO
     */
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
        if (user.getDepartment() != null) {
            dto.setDepartmentName(user.getDepartment().getDepartmentName()); // Assuming Department entity has "departmentName" field
        } else {
            dto.setDepartmentName(null);
        }

        System.out.println("Converted user to DTO: " + dto);
        return dto;
    }

    // Method to get users with specific roles (ADMIN, USER, MANAGER)
    //@Cacheable(value = "usersWithRoles")
    public List<InviteUserDTO> getUsersWithRoles() {
        // Define the roles you want to filter by

        log.info("Fetching users from the database...");
        List<ERole> roles = new ArrayList<>();
        roles.add(ERole.ADMIN);
        roles.add(ERole.USER);
        roles.add(ERole.MANAGER);

        // Fetch users with the specified roles
        List<User> users = userRepository.findUsersWithRoles(roles);

        // Convert to DTO and return
        List<InviteUserDTO> userDTOs = new ArrayList<>();
        for (User user : users) {
            userDTOs.add(convertToDTO(user)); // Convert each UserEntity to InviteUserDTO
        }
        return userDTOs;
    }

    // // Converts UserEntity to InviteUserDTO
    // private InviteUserDTO convertToDTOs(User user) {
    //     if (user == null) {
    //         System.out.println("User is null, skipping conversion.");
    //         return null;
    //     }
    //     InviteUserDTO dto = new InviteUserDTO();
    //     dto.setId(user.getId());
    //     dto.setFullName(user.getFullName());
    //     dto.setEmail(user.getEmail());
    //     dto.setRole(user.getRole());
    //     // Set department name if department exists
    //     if (user.getDepartment() != null) {
    //         dto.setDepartmentName(user.getDepartment().getDepartmentName()); // Assuming Department entity has "departmentName" field
    //     } else {
    //         dto.setDepartmentName(null);
    //     }
    //     // Set the active status from the User entity
    //     dto.setActive(user.isActive());  // Correctly use user.active() to get the actual active status
    //     System.out.println("Converted user to DTO: " + dto);
    //     return dto;
    // }
    public User getByEmail(String email) {
        return userRepository.getByEmail(email);
    }

    @Transactional
    public void deleteUser(String email) {
        // Fetch the user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Error: User not found with email " + email));

        // Handle documents where the user is assignToOwner
        List<DocumentEntity> documentsOwned = documentRepository.findByAssignToOwner(user);
        for (DocumentEntity document : documentsOwned) {
            document.setAssignToOwner(null); // Set the owner to null
            documentRepository.save(document);
            log.info("Removed user as owner from document ID {}", document.getId());
        }

        // Detach permissions
        List<PermissionForDocument> permissions = permissionRepository.findByUser(user);
        for (PermissionForDocument permission : permissions) {
            permission.setUser(null); // Set the user field to null
            permissionRepository.save(permission); // Save the updated permission
        }

        // Handle documents where the user is in notifyUserIds
        List<DocumentEntity> documentsToNotify = documentRepository.findAll();
        for (DocumentEntity document : documentsToNotify) {
            List<Long> notifyUserIds = document.getNotifyUserIds();
            if (notifyUserIds != null && notifyUserIds.contains(user.getId())) {
                notifyUserIds.remove(user.getId()); // Remove user ID from notify list
                document.setNotifyUserIds(notifyUserIds);
                documentRepository.save(document);
                log.info("Removed user from notify list in document ID {}", document.getId());
            }
        }

        // Check and reassign department head if necessary
        List<Department> departments = departmentRepository.findByDepartmentHead(user);
        for (Department department : departments) {
            department.setDepartmentHead(null); // Set department head to null
            departmentRepository.save(department);
            log.info("Removed user as department head for department ID {}", department.getId());
        }

        // Delete the user
        userRepository.delete(user);
        log.info("User with email {} has been successfully deleted.", email);
        // Retrieve the logged-in user's email
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUserEmail = authentication != null ? authentication.getName() : "Anonymous";

        // Log the deletion action
        auditLogService.logAction("DELETE_USER", "User", null, loggedInUserEmail);
    }

    @Transactional
    public User setActiveTrueByUserEmail(String userEmail) {
        // Fetch the user by email
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Email " + userEmail));

        // Set the active status to true
        user.setActive(true);

        // Save the updated user and return it
        return userRepository.save(user);
    }
    public List<User> findUsersByIds(List<Long> ids) {
        return userRepository.findByIdIn(ids);
    }

    public void resendPasswordToken(String email) {
        // Fetch the user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Error: User not found with email " + email));

        // Check if the token has expired
        if (user.getToken() == null || user.getSetTokenExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("The user's password token is still valid. Resend not required.");
        }

        // Generate a new token and set a new expiry date
        String newToken = UUID.randomUUID().toString();
        user.setToken(newToken);
        user.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
        userRepository.save(user);

        // Send the new token via email
        sendInvitationEmail(user.getEmail(), user.getFullName(), newToken);
    }

    public Optional<User> findUserByEmail(final String email) {
        return userRepository.findByEmail(email);
    }


    public Optional<User> findUserById(int i) {
    return     userRepository.findUserById(i);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "Anonymous";
    }

}

