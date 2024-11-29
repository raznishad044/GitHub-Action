package com.mct.dms.controller;


import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.dto.UserResponseDTO1;
import com.mct.dms.entities.NormalUsers;
import com.mct.dms.enumerator.ERole;
import com.mct.dms.repositories.NormalUserRepository;
import com.mct.dms.security.JwtUtils;
import com.mct.dms.services.UserService;


// @CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;


    private final UserService userService;
    private final NormalUserRepository normalUserRepository; // Inject your repository

    public UserController(UserService userService, NormalUserRepository normalUserRepository) {
        this.userService = userService;
        this.normalUserRepository = normalUserRepository;
    }

    @PostMapping("/invite-multiple-users")
    public ResponseEntity<?> inviteMultiUsers(@RequestBody List<InviteUserDTO> userInvitations) {
        try {
            // Call the service method to invite multiple users
            List<InviteUserDTO> invitedUsers = userService.inviteMultipleUsers(userInvitations);

            // Convert the invited users to a response DTO with user IDs and active status
            List<UserResponseDTO1> userResp = invitedUsers.stream()
                    .map(inviteUser -> {
                        // Fetch user details from the database
                        NormalUsers user = normalUserRepository.findByEmail(inviteUser.getEmail())
                                .orElseThrow(() -> new RuntimeException("User not found after saving."));

                        // Assuming userRole is a Set<ERole>, directly use it
                        Set<ERole> roles = user.getUserRole(); // Get the user's roles directly

                        // Create the response DTO with the user's roles
                        return new UserResponseDTO1(user.getId(), user.getDisplayName(), user.getEmail(), user.getIsActive(), roles);
                    })
                    .collect(Collectors.toList());

            // Return the response with the list of invited users
            return ResponseEntity.status(HttpStatus.CREATED).body(userResp);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "An error occurred."));
        }
    }


    @PostMapping("/set-password")
    public ResponseEntity<?> setPassword(@RequestBody SetPasswordDTO setPasswordDTO) {
        try {
            userService.setPassword(setPasswordDTO);
            return ResponseEntity.ok(Map.of("message", "Password set successfully!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


//    @PostMapping("/userLogin")
//    public ResponseEntity<?> loginUser(@RequestBody LoginRequestDTO loginRequestDTO){
//
//        try {
//            // Authenticate using email and password
//            Authentication authentication = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(
//                            loginRequestDTO.getEmail(),  // This should be the email
//                            loginRequestDTO.getPassword()
//                    )
//            );
//
//            // Set the authentication in the security context
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//
//            // Generate the JWT token using the JWTUtils class
//            String jwt = jwtUtils.generateTokenFromUsername(loginRequestDTO.getEmail());
//
//            // Retrieve the authenticated user's details
//            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//
//            // Collect the roles from user authorities
//            List<String> roles = userDetails.getAuthorities().stream()
//                    .map(item -> item.getAuthority())
//                    .collect(Collectors.toList());
//
//            // Create and return a JwtResponse object with the token and user info
//            return ResponseEntity.ok(new JwtResponse(
//                    jwt,                                   // JWT Token
//                    "Bearer",                              // Token type (Bearer)
//                    userDetails.getId(),                   // User ID
//                    userDetails.getUsername(),             // Username (which is the email here)
//                    userDetails.getEmail(),                // Email
//                    roles                                  // List of user roles
//            ));
//        } catch (BadCredentialsException e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(new MessageResponse("Error: Unable to authenticate user"));
//        }
//
//
//    }

    @GetMapping("/all")
    public ResponseEntity<List<NormalUsers>> getAllUsers() {
        List<NormalUsers> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{email}")
    public ResponseEntity<?> getUserByEmail(@PathVariable String email) {
        try {
            NormalUsers user = userService.getUserByEmail(email);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error: " + e.getMessage()));
        }
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<NormalUsers>> getUsersByRole(@PathVariable ERole role) {
        List<NormalUsers> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @RequestParam(required = false) String displayName,
                                        @RequestParam(required = false) String email,
                                        @RequestParam (required=false) String department,
                                        @RequestParam(required = false) Set<ERole> role, // Update to Set<ERole>
                                        @RequestParam(required = false) Boolean isActive) {
        try {
            NormalUsers updatedUser = userService.updateUserById(id, displayName, email,department, isActive, role);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error: " + e.getMessage()));
        }
    }

    @PutMapping("/update-by-email")
    public ResponseEntity<?> updateUserByEmail(@RequestParam String email,
                                               @RequestParam(required = false) String displayName,
                                               @RequestParam(required = false) String deparment,
                                               @RequestParam(required = false) Set<ERole> role, // Update to Set<ERole>
                                               @RequestParam(required = false) Boolean isActive) {
        try {
            NormalUsers updatedUser = userService.updateUserByEmail(email, displayName, deparment,role, isActive);
            
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error: " + e.getMessage()));
        }
    }

    @DeleteMapping("/delete/{email}")
    public ResponseEntity<?> deleteUser(@PathVariable String email) {
        try {
            userService.deleteUser(email);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error: " + e.getMessage()));
        }
    }
}



