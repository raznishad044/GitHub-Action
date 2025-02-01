package com.mct.dms.services;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.entities.*;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.PermissionRepo;
import com.mct.dms.repositories.UserRepository;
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
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
@Slf4j
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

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

    public UserService(UserRepository userRepository, DepartmentRepository departmentRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.emailService = emailService;
    }

    public List<InviteUserDTO> inviteUsers(List<InviteUserDTO> userInvitations) {
        List<InviteUserDTO> invitedUsers = new ArrayList<>();

        for (InviteUserDTO userInvitation : userInvitations) {
            if (userInvitation.getEmail() == null || userInvitation.getFullName() == null || userInvitation.getRole() == null) {
                throw new IllegalArgumentException("Email, full name, and role must not be null.");
            }
            User user = new User();
            user.setEmail(userInvitation.getEmail());
            user.setFullName(userInvitation.getFullName());
            user.setRole(userInvitation.getRole());
            user.setActive(false); // Default inactive

            userRepository.save(user);

            invitedUsers.add(userInvitation);
        }

        return invitedUsers;
    }

//    public List<InviteUserDTO> inviteUsersWithDepartment(List<InviteUserDTO> userInvitations) {
//        List<InviteUserDTO> invitedUsers = new ArrayList<>();
//
//        for (InviteUserDTO userInvitation : userInvitations) {
//            String email = userInvitation.getEmail();
//            String fullName = userInvitation.getFullName();
//            String departmentName = userInvitation.getDepartmentName();
//            ERole role = userInvitation.getRole();
//
//            validateInputs(email, fullName, role);
//
//            User user = createUser(email, fullName, role);
//
//            if (departmentName != null && !departmentName.isEmpty()) {
//                Department department = departmentRepository.findByDepartmentName(departmentName)
//                        .orElseThrow(() -> new IllegalArgumentException("Department with name " + departmentName + " not found."));
//                user.setDepartment(department);
//            }
//
//            userRepository.save(user);
//            sendInvitationEmail(email, fullName, user.getToken());
//
//            invitedUsers.add(convertToDTO(user));
//        }
//
//        return invitedUsers;
//    }


    public List<InviteUserDTO> inviteUsersWithDepartment(List<InviteUserDTO> userInvitations) {
        List<InviteUserDTO> invitedUsers = new ArrayList<>();

        for (InviteUserDTO userInvitation : userInvitations) {
            String email = userInvitation.getEmail();
            String fullName = userInvitation.getFullName();
            String departmentName = userInvitation.getDepartmentName();
            ERole role = userInvitation.getRole();
            String groupName = userInvitation.getGroupName();

            validateInputs(email, fullName, role);

            // Create base user
            User user = createUser(email, fullName, role);

            // Set department if provided
            if (departmentName != null && !departmentName.isEmpty()) {
                Department department = departmentRepository.findByDepartmentName(departmentName)
                        .orElseThrow(() -> new IllegalArgumentException("Department with name " + departmentName + " not found."));
                user.setDepartment(department);
            }

            // Set group permissions based on group name
            configureUserPermissions(user, groupName);

            userRepository.save(user);
            sendInvitationEmail(email, fullName, user.getToken());

            invitedUsers.add(convertToDTO(user));
        }

        return invitedUsers;
    }

    private void configureUserPermissions(User user, String groupName) {
        List<String> descriptions = new ArrayList<>();

        if (groupName == null || groupName.isEmpty()) {
            // Default permissions for users without group
            descriptions.addAll(Arrays.asList(
                    "Doesn't belong to any group",
                    "Can review all the changes",
                    "Can perform all actions with comments",
                    "The file favorite state is undefined"
            ));
            user.setFavorite(null);
            user.setAvatar(false);
        } else {
            switch (groupName) {
                case "group-2":
                    descriptions.addAll(Arrays.asList(
                            "Belongs to Group2",
                            "Can review own changes and changes by users without groups",
                            "Can view and edit comments from users without groups",
                            "Can create files from editor"
                    ));
                    user.setFavorite(true);
                    user.setAvatar(true);
                    break;
                case "group-3":
                    descriptions.addAll(Arrays.asList(
                            "Belongs to Group3",
                            "Can review changes from Group2",
                            "Can view comments from Group2 and Group3",
                            "Cannot copy, download, or print files"
                    ));
                    user.setFavorite(false);
                    user.setAvatar(true);
                    break;
            }
        }

        Group group = new Group();
        group.setName(groupName);
        user.setGroup(group);
        user.setDescriptions(descriptions);
    }

    private User createUser(String email, String fullName, ERole role) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(true);
        user.setToken(UUID.randomUUID().toString());
        return user;
    }

    private void validateInputs(String email, String fullName, ERole role) {
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (fullName == null || fullName.isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be null or empty");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
    }

//    private void validateInputs(String email, String fullName, ERole role) {
//        if (email == null || fullName == null || role == null) {
//            throw new IllegalArgumentException("Email, full name, and role must not be null.");
//        }
//
//        if (userRepository.existsByEmail(email)) {
//            throw new IllegalArgumentException("Error: User with email " + email + " already exists.");
//        }
//    }
//
//    // Find User by Id
//    public List<User> findUsersByIds(List<Long> ids) {
//        return userRepository.findAllById(ids);
//    }
//
//    private User createUser(String email, String fullName, ERole role) {
//        User user = new User();
//        user.setEmail(email);
//        user.setFullName(fullName);
//        user.setActive(false);
//        user.setRole(role);
//        user.setToken(UUID.randomUUID().toString());
//        user.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
//        return user;
//    }

    private void sendInvitationEmail(String email, String fullName, String token) {
        String resetLink = "http://192.168.100.167:3000/invite_user_pass?token=" + token;

        // Define the sender's name and email
        String senderName = "DMS";  // Sender's name
        String senderEmail = "lms@maplecloudtechnologies.com";  // Sender's email

        // Prepare the email content
        String emailContent = "<p>Dear " + fullName + ",</p>";
        emailContent += "<p>To set your password, please click the following link:</p>";
        emailContent += "<p><a href=\"" + resetLink + "\">Set Password</a></p>";
        emailContent += "<p>Thank you,<br>With regards,<br>" + senderName + "</p>";

        try {
            // Create and configure the MIME message
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message);
            helper.setFrom(senderEmail, senderName);  // Sender's name and email
            helper.setTo(email);  // Recipient's email
            helper.setSubject("Set Your Password");  // Email subject
            helper.setText(emailContent, true);  // Enable HTML content

            // Send the email
            javaMailSender.send(message);
            System.out.println("Invitation email sent successfully.");
        } catch (UnsupportedEncodingException | MessagingException e) {
            System.out.println("Failed to send email: " + e.getMessage());
        }
    }

    /**
     * Update an existing user by their ID
     */
    @Transactional
    public User updateUserById(InviteUserDTO inviteUserDTO) {
        // Fetch the user by ID
        User user = userRepository.findById(Math.toIntExact(inviteUserDTO.getId()))
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Id " + inviteUserDTO.getId()));

        // Update the full name if provided
        if (inviteUserDTO.getFullName() != null) {
            user.setFullName(inviteUserDTO.getFullName());
        }

        // Update the email if provided
        if (inviteUserDTO.getEmail() != null) {
            if (!inviteUserDTO.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(inviteUserDTO.getEmail())) {
                throw new IllegalArgumentException("Error: Email " + inviteUserDTO.getEmail() + " is already taken.");
            }
            user.setEmail(inviteUserDTO.getEmail());
        }

        // Update the role if provided
        if (inviteUserDTO.getRole() != null) {
            user.setRole(inviteUserDTO.getRole());
        }

        // Update the department if provided
        if (inviteUserDTO.getDepartmentName() != null) {
            Department department = departmentRepository.findByDepartmentName(inviteUserDTO.getDepartmentName())
                    .orElseThrow(() -> new IllegalArgumentException(
                    "Department with name " + inviteUserDTO.getDepartmentName() + " not found."));
            user.setDepartment(department);
        }

        // Update the active status if provided
        //  user.setActive(inviteUserDTO.active());
        // Save and return the updated user
        return userRepository.save(user);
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
            logger.info("Removed user as owner from document ID {}", document.getId());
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
                logger.info("Removed user from notify list in document ID {}", document.getId());
            }
        }

        // Check and reassign department head if necessary
        List<Department> departments = departmentRepository.findByDepartmentHead(user);
        for (Department department : departments) {
            department.setDepartmentHead(null); // Set department head to null
            departmentRepository.save(department);
            logger.info("Removed user as department head for department ID {}", department.getId());
        }

        // Delete the user
        userRepository.delete(user);
        logger.info("User with email {} has been successfully deleted.", email);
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
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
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
}
