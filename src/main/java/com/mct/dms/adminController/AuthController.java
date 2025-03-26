package com.mct.dms.adminController;

import java.util.*;

import com.mct.dms.dto.AuthResponseDTO;
import com.mct.dms.entities.ActiveSession;
import com.mct.dms.entities.AdminRegistration;

import com.mct.dms.repositories.ActiveSessionRepository;
import com.mct.dms.services.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.AdminServices.RegistrationEmailService;
import com.mct.dms.AdminServices.UserDetailsImpl;
import com.mct.dms.dto.LoginRequestDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.dto.UserRequestDTO;
import com.mct.dms.entities.User;
import com.mct.dms.payload.MessageResponse;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.security.JwtUtils;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

//for Angular Client (withCredentials)
// @CrossOrigin(origins = "http://192.168.100.167:3000", maxAge = 3600, allowCredentials="true")
//  @CrossOrigin(origins = "*")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    private RegistrationEmailService registrationEmailService;

    @Autowired
    private UserRepository UserRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private ActiveSessionRepository activeSessionRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Register multiple users.
     * @param userRequests List of user registration details.
     * @return ResponseEntity with registered users.
     */
    @PostMapping("/signup")
    public ResponseEntity<?> registerUsers(@RequestBody List<UserRequestDTO> userRequests) {
        try {
            List<UserRequestDTO> registeredUsers = registrationEmailService.registerUser(userRequests);
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredUsers);
        } catch (IllegalStateException e) {
            // If a specific error occurs (like email already exists), return 400 Bad Request
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Collections.singletonMap("error", e.getMessage()));
        } catch (Exception e) {
            // Catch any unexpected errors and return 500 Internal Server Error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "Something went wrong. Please try again."));
        }
    }





    @PostMapping("/setPassword")
    public ResponseEntity<String> setPassword(@RequestBody SetPasswordDTO passwordDTO) {
        try {
            // Call the service to set the password
            registrationEmailService.setPassword(passwordDTO);
            return ResponseEntity.ok("Password has been set successfully.");
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }


//    @PostMapping("/signin")
//    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequestDTO loginRequest, HttpServletResponse response) {
//        try {
//            // Authenticate using email and password
//            Authentication authentication = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(
//                            loginRequest.getEmail(),
//                            loginRequest.getPassword()
//                    )
//            );
//
//            // Set the security context
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//
//            // Get user details from authentication
//            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//
//            // Generate the JWT token and create a secure cookie
//            ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
//            response.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());
//
//            List<String> roles = userDetails.getAuthorities().stream()
//                    .map(GrantedAuthority::getAuthority)
//                    .toList();
//
//            // Create the authentication response
//            AuthResponseDTO authResponse =AuthResponseDTO.builder()
//                    .id(userDetails.getId())
//                    .uid(String.format("uid-%d", userDetails.getId())) // Add UID in format uid-{id}
//                    .email(userDetails.getEmail())
//                    .displayName(userDetails.getDisplayName())
//                    .roles(roles)
//                    .token(jwtCookie.getValue())
//                    .active(userDetails.isActive())
//                    .build();
//
//            auditLogService.logAction("AUTHENTICATE_USER_SUCCESS", "User", userDetails.getId(), userDetails.getEmail());
//
//            // Return success response
//            return ResponseEntity.ok(Map.of(
//                    "message", "User authenticated successfully",
//                    "data", authResponse
//            ));
//
//        } catch (BadCredentialsException e) {
//            // Handle bad credentials (wrong email or password)
//            boolean userExists = registrationEmailService.existsByEmail(loginRequest.getEmail());
//            String errorMessage = userExists ? "Error: Incorrect password" : "Error: Email not found";
//
//            auditLogService.logAction("AUTHENTICATE_USER_FAILURE", "User", null, loginRequest.getEmail());
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(new MessageResponse(errorMessage));
//        } catch (Exception e) {
//            // Handle unexpected errors
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(new MessageResponse("Error: An unexpected error occurred"));
//        }
//    }


    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequestDTO loginRequest, HttpServletResponse response) {
        try {
            // Authenticate using email and password
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            // Set the security context
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user details from authentication
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

            // Generate the JWT token and create a secure cookie
            ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
            response.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());

            // Create a separate cookie for the UID with only the numeric ID
            ResponseCookie uidCookie = ResponseCookie.from("uid", String.valueOf(userDetails.getId()))
                    .path("/")
                    .maxAge(24 * 60 * 60) // 1 day
                    .httpOnly(true)
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, uidCookie.toString());

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            // Create the authentication response
            AuthResponseDTO authResponse = AuthResponseDTO.builder()
                    .id(userDetails.getId())
                    .uid(String.valueOf(userDetails.getId())) // Use numeric ID for UID
                    .email(userDetails.getEmail())
                    .displayName(userDetails.getDisplayName())
                    .roles(roles)
                    .token(jwtCookie.getValue())
                    .active(userDetails.isActive())
                    .build();


//            // Fetch user entity from the database
//            Optional<User> user = userRepository.findById(Math.toIntExact(userDetails.getId()));
//            if (user.isPresent()) {
//                ActiveSession activeSession = new ActiveSession();
//                activeSession.setUser(user.get()); // Set User entity instead of ID
//                activeSession.setJwtToken(jwtCookie.getValue());
//                activeSession.setCreatedAt(new Date());
//                activeSession.setLastActivityAt(new Date());
//
//                activeSessionRepository.save(activeSession);
//            } else {
//                throw new RuntimeException("User not found with ID: " + userDetails.getId());
//            }
            Optional<User> userOptional = userRepository.findById(Math.toIntExact(userDetails.getId()));

            if (userOptional.isPresent()) {
                User user = userOptional.get(); // Get the user entity

                Optional<ActiveSession> existingSession = activeSessionRepository.findByUserId(user.getId());

                if (existingSession.isPresent()) {
                    ActiveSession session = existingSession.get();
                    session.setJwtToken(jwtCookie.getValue());  // Update token
                    session.setCreatedAt(new Date());          // Update timestamp
                    activeSessionRepository.save(session);     // Save updated session
                } else {
                    ActiveSession newSession = new ActiveSession();
                    newSession.setUser(user);  // Set the user entity correctly
                    newSession.setJwtToken(jwtCookie.getValue());
                    newSession.setCreatedAt(new Date());
                    activeSessionRepository.save(newSession);
                }
            } else {
                throw new RuntimeException("User not found with ID: " + userDetails.getId());
            }

            auditLogService.logAction("AUTHENTICATE_USER_SUCCESS", "User", userDetails.getId(), userDetails.getEmail());


            // Return success response
            return ResponseEntity.ok(Map.of(
                    "message", "User authenticated successfully",
                    "data", authResponse
            ));

        } catch (BadCredentialsException e) {
            // Handle bad credentials (wrong email or password)
            boolean userExists = registrationEmailService.existsByEmail(loginRequest.getEmail());
            String errorMessage = userExists ? "Error: Incorrect password" : "Error: Email not found";

            auditLogService.logAction("AUTHENTICATE_USER_FAILURE", "User", null, loginRequest.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(errorMessage));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: An unexpected error occurred"));
        }
    }

    // User logout
    @PostMapping("/signout")
    public ResponseEntity<?> logoutUser() {
        // Clean the JWT token from the cookie

        // Retrieve the logged-in user's email
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUserEmail = authentication != null ? authentication.getName() : "Anonymous";

        // Log the sign-out action
        auditLogService.logAction("SIGNOUT_USER", "User", null, loggedInUserEmail);

        ResponseCookie cleanCookie = jwtUtils.getCleanJwtCookie();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body(new MessageResponse("You've been signed out!"));
    }
}
