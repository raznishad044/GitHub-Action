package com.mct.dms.services;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.entities.*;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.*;
import com.mct.dms.util.urlutils.UrlUtils;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
@Transactional
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmailService emailService;
    private final AutomationWorkflowTemplateRepository automationWorkflowTemplateRepository;


    @Autowired
    private PermissionRepo permissionRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private ActiveSessionRepository activeSessionRepository;

    @Value("${email.sender.name}")
    private String senderName;

    @Value("${email.sender.address}")
    private String senderEmail;

    @Autowired
    private UserPasswordRepository userPasswordRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private AuditLogService auditLogService;

    private GroupServices groupServices;

    @Autowired
    private PermissionServices permissionService;

    @Autowired
    private FolderService folderService;

    @Value("${files.storage}") // Base folder path from application.properties
    private String baseFolderPath;

//    @Value("${app.base-url-frontend}")
//    private String baseUrl;

    @Autowired
    private HttpServletRequest request;

    // Use the utility method to get frontend base URL dynamically
    private String getFrontendBaseUrl() {
        return UrlUtils.getFrontendBaseUrl(request);
    }

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private AuditLogService autditLogService;

    public UserService(UserRepository userRepository, DepartmentRepository departmentRepository, EmailService emailService, AutomationWorkflowTemplateRepository automationWorkflowTemplateRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.emailService = emailService;
        this.automationWorkflowTemplateRepository = automationWorkflowTemplateRepository;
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
                user = userRepository.save(user);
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

        user.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
    log.info("Token expiry date set to: {}", user.getSetTokenExpiryDate());
        user.setCreateDate(LocalDateTime.now());
        user.setCreatedBy(getLoggedInUserEmail());
    log.info("User creation details - CreatedBy: {}, CreateDate: {}", user.getCreatedBy(), user.getCreateDate());
        user = userRepository.save(user);

       String rawPassword = invitation.getPassword();
       if (rawPassword == null || rawPassword.isEmpty()) {
           throw new IllegalArgumentException("Password must be provided for user " + invitation.getEmail());
       }
       BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
       String hashedPassword = passwordEncoder.encode(rawPassword);

       UserPassword userPassword = new UserPassword();
       userPassword.setUser(user); // Set the reference to the saved User
       userPassword.setUserPassword(hashedPassword);

       // Save the UserPassword entity
       userPasswordRepository.save(userPassword);

       // Associate the UserPassword with the User
       user.setPassword(userPassword);

       userRepository.save(user);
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
        user.setCreatedBy(getLoggedInUserEmail());
        user.setCreateDate(LocalDateTime.now());
        log.info("Creating user: {}, createdBy: {}, createDate: {}", email, user.getCreatedBy(), user.getCreateDate());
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

    private void sendInvitationEmail(String email, String fullName, String token) {

//        String resetLink = baseUrl + "/invite_user_pass?token=" + token;
        String resetLink = getFrontendBaseUrl() + "/invite_user_pass?token=" + token;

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

        if (inviteUserDTO.getEmail() != null) {
            if (!inviteUserDTO.getEmail().equals(user.getEmail()) &&
                    userRepository.existsByEmail(inviteUserDTO.getEmail())) {
                throw new IllegalArgumentException("Error: Email " + inviteUserDTO.getEmail() + " is already taken.");
            }
            user.setEmail(inviteUserDTO.getEmail());
        }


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

        if (inviteUserDTO.getUserEmail() != null) {
            Optional<User> userWithSameUserEmail = userRepository.findByUserEmailIgnoreCase(inviteUserDTO.getUserEmail());
            if (userWithSameUserEmail.isPresent() && !userWithSameUserEmail.get().getId().equals(user.getId())) {
                throw new IllegalArgumentException("Error: User email " + inviteUserDTO.getUserEmail() + " is already used by another user.");
            }
            user.setUserEmail(inviteUserDTO.getUserEmail());
        }
        // Check for existing adUserPrincipalName
        if (inviteUserDTO.getAdUserPrincipalName() != null) {
            Optional<User> userWithSameAdUserPrincipalName = userRepository.findByAdUserPrincipalName(inviteUserDTO.getAdUserPrincipalName());
            if (userWithSameAdUserPrincipalName.isPresent() && !userWithSameAdUserPrincipalName.get().getId().equals(user.getId())) {
                throw new IllegalArgumentException("Error: AD User Principal Name " + inviteUserDTO.getAdUserPrincipalName() + " is already taken.");
            }
            user.setAdUserPrincipalName(inviteUserDTO.getAdUserPrincipalName());
        }

        user.setModifiedBy(getLoggedInUserEmail());
        user.setModifiedDate(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        auditLogService.logAction("UPDATE_USER", "User", updatedUser.getId(), getLoggedInUserEmail());

        return updatedUser;
    }

    public List<InviteUserDTO> getAllUsers() {
        List<User> users = userRepository.findAllWithPasswordSet(); // Fetch UserEntity from DB
        List<InviteUserDTO> userDTOs = new ArrayList<>();

        for (User user : users) {
            userDTOs.add(convertToDTO(user)); // Convert each UserEntity to InviteUserDTO
        }

        return userDTOs;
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
        dto.setAdUserPrincipalName(user.getAdUserPrincipalName());
        dto.setUserEmail(user.getUserEmail());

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

    public User getByEmail(String email) {
        return userRepository.getByEmail(email);
    }

    @Transactional
    public void deleteUser(String email) {
        // Fetch the user
        User user = userRepository.findByEmailIgnoreCases(email)
                .orElseThrow(() -> new IllegalArgumentException("Error: User not found with email " + email));

        // Handle documents where the user is assignToOwner
        List<DocumentEntity> documentsOwned = documentRepository.findByAssignToOwner(user);
        for (DocumentEntity document : documentsOwned) {
            document.setAssignToOwner(null);
            documentRepository.save(document);
            log.info("Removed user as owner from document ID {}", document.getId());
        }

        log.info("Deleting active session for user id: {}", user.getId());
        activeSessionRepository.deleteByUserId(user.getId());

        // Detach permissions
        List<PermissionForDocument> permissions = permissionRepository.findByUser(user);
        for (PermissionForDocument permission : permissions) {
            permission.setUser(null);
            permissionRepository.save(permission);
        }

        // Handle documents where the user is in notifyUserIds
        List<DocumentEntity> documentsToNotify = documentRepository.findAll();
        for (DocumentEntity document : documentsToNotify) {
            List<Long> notifyUserIds = document.getNotifyUserIds();
            if (notifyUserIds != null && notifyUserIds.contains(user.getId())) {
                notifyUserIds.remove(user.getId());
                document.setNotifyUserIds(notifyUserIds);
                documentRepository.save(document);
                log.info("Removed user from notify list in document ID {}", document.getId());
            }
        }

        // Check and reassign department head if necessary
        List<Department> departments = departmentRepository.findByDepartmentHead(user);
        for (Department department : departments) {
            department.setDepartmentHead(null);
            departmentRepository.save(department);
            log.info("Removed user as department head for department ID {}", department.getId());
        }

        documentRepository.nullifyUserInDocuments(user.getId());
        folderRepository.updateUserIdToNull(user.getId());
        log.info("Removed user association from folders.");

        // 🛠️ Fix: Remove user from workflow templates
        List<AutomationWorkflowTemplate> templates = automationWorkflowTemplateRepository.findAllByUsersContaining(user);
        for (AutomationWorkflowTemplate template : templates) {
            template.getUsers().remove(user);
            automationWorkflowTemplateRepository.save(template);
            log.info("Removed user from workflow template ID {}", template.getId());
        }

        // Now delete the user
        userRepository.delete(user);
        log.info("User with email {} has been successfully deleted.", email);

        // Log the deletion action
        auditLogService.logAction("DELETE_USER", "User", null, getLoggedInUserEmail());
    }



    @Transactional
    public User setActiveFalseByUserEmail(String userEmail) {
        log.info("User deactivation is started for email: " + userEmail);

        // Fetch user by email
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Email " + userEmail));

        log.info("User found: " + user.getEmail() + " | Current active status: " + user.isActive());

        List<Department> departments = departmentRepository.findByDepartmentHead(user);
        if (!departments.isEmpty()) {
            log.info("User is a department head for " + departments.size() + " department(s). Updating departmentHead to null.");

            // Set departmentHead to null for all departments where this user is the head
            for (Department department : departments) {
                department.setDepartmentHead(null);
                departmentRepository.save(department);
            }
        }

        // Set active to false
        user.setPasswordRedirect(false);
        log.info("User successfully deactivated");

        // Force Hibernate to flush changes immediately
        User updatedUser = userRepository.saveAndFlush(user);
        log.info("User status updated in DB | New active status: " + updatedUser.isActive());

        return updatedUser;
    }



    public List<User> findUsersByIds(List<Long> ids) {
        return userRepository.findByIdIn(ids);
    }


    public void resendPasswordToken(String email) {
        // Fetch the user by email
        User user = userRepository.findByEmailIgnoreCase(email)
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
        auditLogService.logAction("RESEND_PASSWORD_TOKEN", "User", user.getId(), getLoggedInUserEmail());
    }

    public Optional<User> findUserByEmail(final String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }


    public Optional<User> findUserById(int i) {
        return     userRepository.findUserById(i);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }
    public Optional<User> findUserById(final Integer id) {

        return userRepository.findById(id);
    }

    public List<InviteUserDTO> getAllUsersWithoutSetPassword() {
        List<User> users = userRepository.findAll(); // Fetch UserEntity from DB
        List<InviteUserDTO> userDTOs = new ArrayList<>();

        for (User user : users) {
            userDTOs.add(convertToDTO(user)); // Convert each UserEntity to InviteUserDTO
        }

        return userDTOs;
    }

//    public InviteUserDTO setPasswordRedirect(Long id) {
//        // Fetch the existing user by ID
//        User user = userRepository.findById(Math.toIntExact(id))
//                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
//
//        // Set activePassword to false
//        user.setActivePassword(false);
//
//        // Save the updated user
//        userRepository.save(user);
//
//        // Create and return InviteUserDTO
//        InviteUserDTO inviteUserDTO = new InviteUserDTO();
//        inviteUserDTO.setId(user.getId()); // Set relevant fields
//        inviteUserDTO.setEmail(user.getEmail());
//
//        return inviteUserDTO;
//    }

    @Transactional
    public Optional<User> setActiveTrueForRedirecting(String userEmail) {
        Optional<User> optionalUser = Optional.ofNullable(userRepository.findByEmail(userEmail));

        optionalUser.ifPresent(user -> {
            user.setActive(true);
            userRepository.saveAndFlush(user);
            log.info("User activated: " + user.getEmail());
        });

        return optionalUser;
    }

    public List<InviteUserDTO> getDeactivatedUsers() {
        List<User> deactivatedUsers = userRepository.findByPasswordRedirectFalse(); // Assuming this method exists in UserRepository
        List<InviteUserDTO> userDTOs = new ArrayList<>();

        for (User user : deactivatedUsers) {
            userDTOs.add(convertToDTO(user)); // Convert each UserEntity to InviteUserDTO
        }

        return userDTOs;
    }

    @Transactional
    public User setActiveTrueByUserEmail(String email) {
        log.info("User activation is started for email: " + email);

        // Fetch user by email
        User user = userRepository.findByEmailIgnoreCases(email)
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Email " + email));

        log.info("User found: " + user.getEmail() + " | Current active status: " + user.isPasswordRedirect());

        // Set active to false
        user.setPasswordRedirect(true);
        log.info("User successfully activated");

        // Force Hibernate to flush changes immediately
        User updatedUser = userRepository.save(user);
        log.info("User status updated in DB | New active status: " + updatedUser.isActive());

        return updatedUser;
    }
}

