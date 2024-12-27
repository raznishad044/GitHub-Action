package com.mct.dms.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.User;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.UserRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;


@Service
@Transactional
@Slf4j
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmailService emailService;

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
    public List<InviteUserDTO> inviteUsersWithDepartment(List<InviteUserDTO> userInvitations) {
        List<InviteUserDTO> invitedUsers = new ArrayList<>();
    
        for (InviteUserDTO userInvitation : userInvitations) {
            String email = userInvitation.getEmail();
            String fullName = userInvitation.getFullName();
            String departmentName = userInvitation.getDepartmentName();
            ERole role = userInvitation.getRole();
    
            validateInputs(email, fullName, role);
    
            User user = createUser(email, fullName, role);
    
            if (departmentName != null && !departmentName.isEmpty()) {
                Department department = departmentRepository.findByDepartmentName(departmentName)
                        .orElseThrow(() -> new IllegalArgumentException("Department with name " + departmentName + " not found."));
                user.setDepartment(department);
            }
    
            userRepository.save(user);
            sendInvitationEmail(email, fullName, user.getToken());
    
            invitedUsers.add(convertToDTO(user));
        }
    
        return invitedUsers;
    }
    

    private void validateInputs(String email, String fullName, ERole role) {
        if (email == null || fullName == null || role == null) {
            throw new IllegalArgumentException("Email, full name, and role must not be null.");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Error: User with email " + email + " already exists.");
        }
    }

    // Find User by Id

   public List<User> findUsersByIds(List<Long> ids){
    return userRepository.findAllById(ids);
   }

    private User createUser(String email, String fullName, ERole role) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setActive(false);
        user.setRole(role);
        user.setToken(UUID.randomUUID().toString());
        user.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));
        return user;
    }

    private void sendInvitationEmail(String email, String fullName, String token) {
        String resetLink = "http://192.168.100.167:3000/invite_user_pass?token=" + token;
        emailService.sendEmail(email, "Set Your Password",
                "Hi " + fullName + ",\n\nClick the following link to set your password: " + resetLink);
    }
    

    /**
     * Update an existing user by their ID
     */
    @Transactional
    public User updateUserById(InviteUserDTO inviteUserDTO) {
        // Fetch the user by ID
        User user = userRepository.findById(inviteUserDTO.getId())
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
      //  user.setActive(inviteUserDTO.isActive());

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
        if (user.getDepartment() != null) {
            dto.setDepartmentName(user.getDepartment().getDepartmentName()); // Assuming Department entity has "departmentName" field
        } else {
            dto.setDepartmentName(null);
        }
        dto.setActive(user.isActive());
        System.out.println("Converted user to DTO: " + dto);
        return dto;
    }

    /**
     * Delete a user by ID
     */
    public void deleteUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Id " + id));

        userRepository.delete(user);
    }

    public void deleteUser(String email) {
        // Fetch the user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Error: User not found with email " + email));
    
        // Check if the user is a department head and reassign
        List<Department> departments = departmentRepository.findByDepartmentHead(user);
        for (Department department : departments) {
            department.setDepartmentHead(null); // Or assign a default user
            departmentRepository.save(department);
        }
    
        
        // Delete the user
        userRepository.delete(user);
    
        logger.info("User with email {} has been successfully deleted.", email);
    }


    

    
     // Method to get users with specific roles (ADMIN, USER, MANAGER)
     public List<InviteUserDTO> getUsersWithRoles() {
        // Define the roles you want to filter by
        List<ERole> roles = new ArrayList<>();
        roles.add(ERole.ADMIN);
        roles.add(ERole.USER);
        roles.add(ERole.MANAGER);

        // Fetch users with the specified roles
        List<User> users = userRepository.findUsersWithRoles(roles);

        // Convert to DTO and return
        List<InviteUserDTO> userDTOs = new ArrayList<>();
        for (User user : users) {
            userDTOs.add(convertToDTOs(user)); // Convert each UserEntity to InviteUserDTO
        }
        return userDTOs;
    }

    // Converts UserEntity to InviteUserDTO
    private InviteUserDTO convertToDTOs(User user) {
        if (user == null) {
            System.out.println("User is null, skipping conversion.");
            return null;
        }

        InviteUserDTO dto = new InviteUserDTO();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        
        // Set department name if department exists
        if (user.getDepartment() != null) {
            dto.setDepartmentName(user.getDepartment().getDepartmentName()); // Assuming Department entity has "departmentName" field
        } else {
            dto.setDepartmentName(null);
        }

        // Set the active status from the User entity
        dto.setActive(user.isActive());  // Correctly use user.isActive() to get the actual active status
        
        System.out.println("Converted user to DTO: " + dto);
        return dto;
    }




    public Optional<User> getByEmail(String email)
    {
        return userRepository.findByEmail(email);
    }
   
}




