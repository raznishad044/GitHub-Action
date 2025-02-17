

package com.mct.dms.services;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.Group;
import com.mct.dms.entities.User;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.*;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.*;
@Slf4j
@Service
public class UserInvitationWithFolders {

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

    @Autowired
    private FolderService folderService;

//    @Value("${dms.base-folder-path}") // Base folder path from application.properties
//    private String baseFolderPath;

    public UserInvitationWithFolders(UserRepository userRepository, DepartmentRepository departmentRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.emailService = emailService;
    }

    @Transactional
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
                boolean folderCreated = folderService.createMyDriveFolder(user).isArchived();
                invitation.setFolderCreated(folderCreated);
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

    private void assignDepartment (User user, String departmentName){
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
        user.setActive(false);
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

    @Transactional
    public User updateUserById(InviteUserDTO inviteUserDTO) {
        User user = userRepository.findById(Math.toIntExact(inviteUserDTO.getId()))
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Id " + inviteUserDTO.getId()));

        if (inviteUserDTO.getFullName() != null) {
            user.setFullName(inviteUserDTO.getFullName());
        }

        if (inviteUserDTO.getEmail() != null && !inviteUserDTO.getEmail().equals(user.getEmail())
                && userRepository.existsByEmail(inviteUserDTO.getEmail())) {
            throw new IllegalArgumentException("Error: Email " + inviteUserDTO.getEmail() + " is already taken.");
        }
        user.setEmail(inviteUserDTO.getEmail());

        if (inviteUserDTO.getRole() != null) {
            user.setRole(inviteUserDTO.getRole());
        }

        // ✅ Handle Group Update
        if (inviteUserDTO.getGroupName() != null) {
            Group group = groupRepository.findGroupByName(inviteUserDTO.getGroupName())
                    .orElseThrow(() -> new IllegalArgumentException("Error: Group " + inviteUserDTO.getGroupName() + " not found."));
            user.setGroup(group);
        }

        // ✅ Handle Department Update
        if (inviteUserDTO.getDepartmentName() != null) {
            Department department = departmentRepository.findByDepartmentName(inviteUserDTO.getDepartmentName())
                    .orElseThrow(() -> new IllegalArgumentException("Department with name " + inviteUserDTO.getDepartmentName() + " not found."));
            user.setDepartment(department);
        }

        user.setModifiedBy(getLoggedInUserEmail());
        user.setModifiedDate(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        auditLogService.logAction("UPDATE_USER", "User", updatedUser.getId(), getLoggedInUserEmail());

        return updatedUser;
    }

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


    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "Anonymous";
    }
}
