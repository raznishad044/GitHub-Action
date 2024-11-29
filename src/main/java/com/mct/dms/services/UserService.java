package com.mct.dms.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.entities.NormalUsers;
import com.mct.dms.enumerator.ERole;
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

//    public InviteUserDTO inviteUser(String email, String name, ERole role) {
//        // Validate inputs
//        if (email == null || name == null || role == null) {
//            throw new IllegalArgumentException("Email, full name, and role must not be null.");
//        }
//
//        // Check if user already exists
//        if (normalUserRepository.existsByEmail(email)) {
//            throw new IllegalArgumentException("Error: User with this email already exists.");
//        }
//
//        // Create new user
//        NormalUsers user = new NormalUsers();
//        user.setEmail(email);
//        user.setName(name);
//        user.setIsActive(false); // User is inactive until they set their password
//        user.setUserRole(role);
//
//        // Generate token and set expiration (for password reset)
//        String token = UUID.randomUUID().toString(); // Generate a unique token
//        user.setSetPasswordToken(token);
//        user.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7)); // Token expires in 7 days
//
//        // Save user
//        normalUserRepository.save(user);
//
//        // Send email with the link containing the token
//        String resetLink = "https://your-frontend-app.com/set-password?token=" + token;
//        emailService.sendEmail(email, "Set Your Password",
//                "Hello " + name + ",\n\nClick on the following link to set your password:\n" + resetLink);
//
//        // Return the invited user details as DTO
//        return new InviteUserDTO(user.getName(), user.getEmail(), role);
//    }
    public List<InviteUserDTO> inviteMultipleUsers(List<InviteUserDTO> userInvitations) {
        List<InviteUserDTO> invitedUsers = new ArrayList<>();

        for (InviteUserDTO userInvitation : userInvitations) {
            String email = userInvitation.getEmail();
            String fullName = userInvitation.getDisplayName();
            String department = userInvitation.getDepartment();
            Set<ERole> roles = new HashSet<>(); // Create a set for roles
            roles.add(userInvitation.getRole()); // Add the role from DTO

            // Validate inputs
            if (email == null || fullName == null ||roles.isEmpty()) {
                throw new IllegalArgumentException("Email, full name, and role must not be null.");
            }

            // Check if user already exists
            if (normalUserRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Error: User with email " + email + " already exists.");
            }

            NormalUsers user = new NormalUsers();
            user.setEmail(email);
            user.setDisplayName(fullName);
            user.setDepartment(department);
            user.setIsActive(false); // Set inactive until password is set
            user.setUserRole(roles); // Set the role as a Set

            // Generate token and save user
            String token = UUID.randomUUID().toString();
            user.setSetPasswordToken(token);
            user.setSetTokenExpiryDate(LocalDateTime.now().plusDays(7));

            normalUserRepository.save(user);

            // Send email with the token
            String resetLink = "http://192.168.100.167:3000/invite_user_pass?token=" + token;
            emailService.sendEmail(email, "Set Your Password",
                    "Hi " + fullName + ",\n\nClick the following link to set your password: " + resetLink);

            // Convert to InviteUserDTO and add to list
            invitedUsers.add(new InviteUserDTO(user.getDisplayName(), user.getEmail(),user.getDisplayName(),userInvitation.getRole()));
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
    public NormalUsers updateUserById(Long id, String displayName,String department, String email, Boolean isActive, Set<ERole> userRoles) {
        NormalUsers user = normalUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: User Not Found With Id " + id));
                user.setDepartment(department);
        if (displayName != null) user.setDisplayName(displayName);
        if (email != null) user.setEmail(email);
        if (isActive != null) user.setIsActive(isActive); // Use Boolean to allow null checks

        if (userRoles != null && !userRoles.isEmpty()) {
            user.setUserRole(userRoles); // Set the roles directly
        }

        return normalUserRepository.save(user);
    }

    // Get all users
    public List<NormalUsers> getAllUsers() {
        return normalUserRepository.findAll();
    }

    // Update user by Email
    public NormalUsers updateUserByEmail(String email, String displayName,String department, Set<ERole> userRoles, Boolean isActive) {
        NormalUsers user = normalUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: User not found with email: " + email));

                user.setDepartment(department);
        if (displayName != null) user.setDisplayName(displayName);
        if (isActive != null) user.setIsActive(isActive);
       

        if (userRoles != null && !userRoles.isEmpty()) {
            user.setUserRole(userRoles); // Set the roles directly
        }

        return normalUserRepository.save(user);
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
    public void deleteUser(String email) {
        NormalUsers user = normalUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Error: User not found"));
        normalUserRepository.delete(user);
    }



}



