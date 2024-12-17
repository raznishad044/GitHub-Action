package com.mct.dms.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.NormalUsers;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.NormalUserRepository;

@Service
public class UserService {


    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
//    @Autowired
//    private AdminRegistrationRepository userRepository;

    @Autowired
    private NormalUserRepository normalUserRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private EmailService emailService;

    @Autowired
    private DepartmentRepository departmentRepository;


public List<InviteUserDTO> inviteMultipleUsers(List<InviteUserDTO> userInvitations) {
    List<InviteUserDTO> invitedUsers = new ArrayList<>();

    for (InviteUserDTO userInvitation : userInvitations) {
        String email = userInvitation.getEmail();
        String fullName = userInvitation.getFullName();
        String departmentName = userInvitation.getDepartment();  // Department name (may be null)
        Set<ERole> roles = new HashSet<>();
        roles.add(userInvitation.getRole());

        if (email == null || fullName == null || roles.isEmpty()) {
            throw new IllegalArgumentException("Email, full name, and role must not be null.");
        }

        if (normalUserRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Error: User with email " + email + " already exists.");
        }

        NormalUsers user = new NormalUsers();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setIsActive(false);  // Default inactive
        user.setUserRole(roles);

        // Set department if provided
        if (departmentName != null && !departmentName.isEmpty()) {
            Department department = departmentRepository.findByDepartmentName(departmentName)
                    .orElseThrow(() -> new IllegalArgumentException("Department with name " + departmentName + " not found."));
            user.setDepartment(department);
        } else {
            user.setDepartment(null);  // Make department optional
        }

        String token = UUID.randomUUID().toString();
        user.setSetPasswordToken(token);
        user.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));

        normalUserRepository.save(user);

        String resetLink = "http://192.168.100.167:3000/invite_user_pass?token=" + token;
        emailService.sendEmail(email, "Set Your Password",
                "Hi " + fullName + ",\n\nClick the following link to set your password: " + resetLink);

        invitedUsers.add(new InviteUserDTO(user.getFullName(), user.getEmail(),
                departmentName != null ? departmentName : "No Department", userInvitation.getRole()));
    }

    return invitedUsers;
}


    // Set password for invited user using token
    public SetPasswordDTO setPassword(SetPasswordDTO setPasswordDTO) {
        String token = setPasswordDTO.getToken();
        String password = setPasswordDTO.getPassword();
        String confirmPassword = setPasswordDTO.getConfirmPassword();

        NormalUsers user = normalUserRepository.findBySetPasswordToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired token."));

        if (user.getSetTokenExpiryDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Error: Token has expired.");
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Error: Password and confirm password do not match.");
        }

        user.setPassword(passwordEncoder.encode(password));
        user.setIsActive(true);
        user.setSetPasswordToken(null);
        user.setSetTokenExpiryDate(null);

        normalUserRepository.save(user);

        // Remove sensitive data (password, token) from response by not resetting it manually
        return new SetPasswordDTO(); // Return an empty DTO object
    }

    // Update user by ID
    public NormalUsers updateUserById(Long id, String fullName, String departmentName, String email, Set<ERole> userRoles) {
        NormalUsers user = normalUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Id " + id));
    
        // Update department by department name
        if (departmentName != null || !departmentName.isEmpty()) {
            Department department = departmentRepository.findByDepartmentName(departmentName)
                    .orElseThrow(() -> new IllegalArgumentException("Error: Department with name " + departmentName + " not found."));
            user.setDepartment(department);
        }
        
        // Update fullName
        if (fullName != null) {
            user.setFullName(fullName);
        }
    
        // Update email
        if (email != null) {
            user.setEmail(email);
        }
    
        // Update roles
        if (userRoles != null && !userRoles.isEmpty()) {
            user.setUserRole(userRoles);
        }
    
        return normalUserRepository.save(user);
    }
    

    // Get all users
    
    // public List<NormalUsers> getAllUsers() {
    //     return normalUserRepository.findAll();
    // }

     public List<InviteUserDTO> getAllUsers() {
        List<NormalUsers> users = normalUserRepository.findAll();
        
        // Convert each NormalUsers to InviteUserDTO
        return users.stream()
                .map(this::convertToDTO) // Call the method to convert NormalUsers to InviteUserDTO
                .collect(Collectors.toList());
    }

    /**
     * Convert NormalUsers entity to InviteUserDTO
     * 
     * @param user NormalUsers entity
     * @return InviteUserDTO
     */
    private InviteUserDTO convertToDTO(NormalUsers user) {
        String departmentName = (user.getDepartment() != null) ? user.getDepartment().getDepartmentName() : "No Department";
        
        // Assuming NormalUsers has only one role in the set
        ERole role = user.getUserRole().stream().findFirst().orElse(null);

        return new InviteUserDTO(
            user.getFullName(),
            user.getEmail(),
            departmentName,
            role
        );
    }


    
   // Get all users by role
    public List<NormalUsers> getUsersByRole(ERole userRole) {
        return normalUserRepository.findByUserRole(userRole); // Use the updated method
    }

    // Get User by Email
    public NormalUsers getUserByEmail(String email) {
        return normalUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Error: User Email Not Found Or Invalid"));
    }

    // Delete user by email
    // public void deleteUser(String email) {
    //     NormalUsers user = normalUserRepository.findByEmail(email)
    //             .orElseThrow(() -> new IllegalArgumentException("Error: User not found"));
    //     normalUserRepository.delete(user);
    // }

    public void deleteUser(String email) {
        // Fetch the user
        NormalUsers user = normalUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Error: User not found with email " + email));
    
        // Check if the user is a department head and reassign
        List<Department> departments = departmentRepository.findByDepartmentHead(user);
        for (Department department : departments) {
            department.setDepartmentHead(null); // Or assign a default user
            departmentRepository.save(department);
        }
    
        
        // Delete the user
        normalUserRepository.delete(user);
    
        logger.info("User with email {} has been successfully deleted.", email);
    }
    




}



