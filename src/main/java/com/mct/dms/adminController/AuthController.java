package com.mct.dms.adminController;

import com.mct.dms.AdminServices.RegistrationEmailService;
import com.mct.dms.AdminServices.UserDetailsImpl;
import com.mct.dms.dto.AuthResponseDTO;
import com.mct.dms.dto.LoginRequestDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.dto.UserRequestDTO;
import com.mct.dms.entities.ActiveSession;
import com.mct.dms.entities.User;
import com.mct.dms.entities.UserPassword;
import com.mct.dms.payload.MessageResponse;
import com.mct.dms.repositories.ActiveSessionRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.security.JwtUtils;
import com.mct.dms.services.AuditLogService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
@Slf4j
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    private RegistrationEmailService registrationEmailService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private ActiveSessionRepository activeSessionRepository;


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

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequestDTO loginRequest, HttpServletResponse response) {
        try {
            log.info("🔹 Attempting authentication for user: {}", loginRequest.getEmail());

            User user = null;

            // Step 1: Try AD Authentication
            user = authenticateViaAD(loginRequest);

            // Step 2: If AD Authentication fails, fall back to MySQL
            if (user == null) {
                user = authenticateViaMySQL(loginRequest);
            }

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("Error: Invalid credentials or user not registered in database"));
            }

            auditLogService.logAction("USER_LOGGEDIN SUCCESSFULLY","User",null,user.getEmail());

            // Step 3: Generate JWT token and return response
            return generateResponse(user, response);



        } catch (Exception e) {
            log.error("❌ Authentication error for email: {}", loginRequest.getEmail(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: An unexpected error occurred"));
        }
    }


    private User authenticateViaAD(LoginRequestDTO loginRequest) {
        try {
            log.info("🔹 Attempting to authenticate with AD for user: {}", loginRequest.getEmail());

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            if (authentication.isAuthenticated()) {
                log.info("✅ Authentication successful in AD for user: {}", loginRequest.getEmail());

                // First try matching by adUserPrincipalName
                Optional<User> optionalUser = userRepository.findByAdUserPrincipalName(loginRequest.getEmail());

                // Fallback: Try matching by email if not found in adUserPrincipalName
                if (optionalUser.isEmpty()) {
                    optionalUser = userRepository.findByEmailIgnoreCase(loginRequest.getEmail());
                }

                return optionalUser.orElse(null);
            }

        } catch (BadCredentialsException e) {
            log.warn("❌ Incorrect AD credentials for user: {}", loginRequest.getEmail());
        } catch (Exception e) {
            log.error("🚨 AD server unreachable or unexpected error.", e);
        }

        return null;
    }



    private User authenticateViaMySQL(LoginRequestDTO loginRequest) {
        try {
            Optional<User> userOptional = userRepository.findByEmailIgnoreCase(loginRequest.getEmail());

            if (userOptional.isEmpty()) {
                log.error("❌ User not found in MySQL: {}", loginRequest.getEmail());
                return null;
            }

            User user = userOptional.get();

            UserPassword userPassword = user.getPassword();

            if (userPassword == null) {
                // Handle password not set for user
                return null;
            }

            // Get the actual password string
            String storedPasswordHash = userPassword.getUserPassword();


            log.info("🔹 Attempting to authenticate with MySQL for user: {}", loginRequest.getEmail());

            if (!passwordEncoder.matches(loginRequest.getPassword(), storedPasswordHash)) {
                log.warn("❌ Incorrect password for MySQL user: {}", loginRequest.getEmail());
                return null;
            }

            log.info("✅ Authentication successful via MySQL for user: {}", loginRequest.getEmail());
            return user;

        } catch (Exception e) {
            log.error("🚨 Unexpected error during MySQL authentication: {}", e.getMessage());
            return null;
        }
    }
    private ResponseEntity<?> generateResponse(User user, HttpServletResponse response) {
        UserDetailsImpl userDetails = UserDetailsImpl.build(user);
        log.info("✅ User details fetched: {}", user.getFullName());

        // 🔑 Generate the JWT token
        String jwtToken = jwtUtils.generateTokenFromUserDetails(userDetails);

        //  JWT Cookie
        ResponseCookie jwtCookie = ResponseCookie.from("jwt", jwtToken)
                .path("/")
                .maxAge(24 * 60 * 60)
                .httpOnly(true)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());

        //  UID Cookie
        ResponseCookie uidCookie = ResponseCookie.from("uid", String.valueOf(userDetails.getId()))
                .path("/")
                .maxAge(24 * 60 * 60)
                .httpOnly(true)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, uidCookie.toString());


//        // User Name Cookie (not httpOnly so React can access it)
//        ResponseCookie nameCookie = ResponseCookie.from("uname", user.getFullName())
//                .path("/")
//                .maxAge(24 * 60 * 60)
//                .build();
//        response.addHeader(HttpHeaders.SET_COOKIE, nameCookie.toString());

//          Save to active session
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(userDetails.getId()));

        if (userOptional.isPresent()) {
            User users = userOptional.get(); // Get the user entity

            Optional<ActiveSession> existingSession = activeSessionRepository.findByUserId(user.getId());

            if (existingSession.isPresent()) {
                ActiveSession session = existingSession.get();
                session.setJwtToken(jwtCookie.getValue());
                session.setCreatedAt(new Date()); // Update timestamp
                activeSessionRepository.save(session);     // Save updated session
            }
            else {
                ActiveSession newSession = new ActiveSession();
                newSession.setUser(users);  // Set the user entity correctly
                newSession.setJwtToken(jwtCookie.getValue());
                newSession.setCreatedAt(new Date());
                activeSessionRepository.save(newSession);
            }
        } else {
            throw new RuntimeException("User not found with ID: " + userDetails.getId());
        }
        // 📦 Response DTO
        AuthResponseDTO authResponse = AuthResponseDTO.builder()
                .id(userDetails.getId())
                .email(userDetails.getEmail())
                .uid(String.valueOf(userDetails.getId()))
                .displayName(userDetails.getFullName())
                .roles(userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList()))
                .token(jwtToken)
                .active(userDetails.isActive())
                .adUserPrincipalName(userDetails.getAdUserPrincipalName())
                .build();

        return ResponseEntity.ok(Map.of(
                "message", "User authenticated successfully",
                "data", authResponse
        ));
    }





    // User logout
    @PostMapping("/signout")
    public ResponseEntity<?> logoutUser() {
        String userEmail = "Anonymous";

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() &&
                    !(authentication instanceof AnonymousAuthenticationToken)) {
                String adUserPrincipalName = authentication.getName();

                userEmail = userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                        .map(User::getEmail)
                        .orElse("Unknown");
            }

            auditLogService.logAction("SIGNOUT_USER", "User", null, userEmail);

            ResponseCookie cleanCookie = jwtUtils.getCleanJwtCookie();
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                    .body(new MessageResponse("You've been signed out!"));
        } catch (Exception e) {
            log.error("Error during signout: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: An unexpected error occurred during signout"));
        }
    }


    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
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
//            // Create a separate cookie for the UID with only the numeric ID
//            ResponseCookie uidCookie = ResponseCookie.from("uid", String.valueOf(userDetails.getId()))
//                    .path("/")
//                    .maxAge(24 * 60 * 60) // 1 day
//                    .httpOnly(true)
//                    .build();
//            response.addHeader(HttpHeaders.SET_COOKIE, uidCookie.toString());
//
//            List<String> roles = userDetails.getAuthorities().stream()
//                    .map(GrantedAuthority::getAuthority)
//                    .toList();
//
//            // Create the authentication response
//            AuthResponseDTO authResponse = AuthResponseDTO.builder()
//                    .id(userDetails.getId())
//                    .uid(String.valueOf(userDetails.getId())) // Use numeric ID for UID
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

//    @PostMapping("/signin")
//    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequestDTO loginRequest, HttpServletResponse response) {
//        try {
//            log.info("🔹 Attempting authentication for user: {}", loginRequest.getEmail());
//
//            User user = null;
//
//            // Step 1: Try AD Authentication
//            user = authenticateViaAD(loginRequest);
//
//            // Step 2: If AD Authentication fails, fall back to MySQL
//            if (user == null) {
//                user = authenticateViaMySQL(loginRequest);
//            }
//
//            // If the user is null after both AD and MySQL authentication, return unauthorized
//            if (user == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body(new MessageResponse("Error: Invalid credentials"));
//            }
//
//            // Step 3: Generate JWT token and return response
//            return generateResponse(user, response);
//
//        } catch (Exception e) {
//            log.error("❌ Authentication error for email: {}", loginRequest.getEmail(), e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(new MessageResponse("Error: An unexpected error occurred"));
//        }
//    }
//
//    private User authenticateViaAD(LoginRequestDTO loginRequest) {
//        try {
//            log.info("🔹 Attempting to authenticate with AD for user: {}", loginRequest.getEmail());
//
//            Authentication authentication = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
//            );
//
//            if (authentication.isAuthenticated()) {
//                log.info("✅ Authentication successful in AD for user: {}", loginRequest.getEmail());
//                return userRepository.findByAdUserPrincipalName(loginRequest.getEmail()).orElse(null);
//            } else {
//                log.warn("❌ Authentication failed for user: {}", loginRequest.getEmail());
//                return null;
//            }
//
//        } catch (BadCredentialsException e) {
//            log.warn("❌ Incorrect password for user: {}", loginRequest.getEmail());
//            return null; // Wrong password, so do not fall back to MySQL.
//        } catch (Exception e) {
//            log.error("🚨 AD server is unreachable. Falling back to MySQL authentication.");
//            return null;  // Instead of throwing an exception, return null to allow MySQL authentication.
//        }
//    }
//
//
//
//
//    // Method to handle MySQL authentication
//    private User authenticateViaMySQL(LoginRequestDTO loginRequest) {
//        try {
//            Optional<User> userOptional = userRepository.findByEmailIgnoreCase(loginRequest.getEmail());
//
//            if (userOptional.isEmpty()) {
//                log.error("❌ User not found in MySQL: {}", loginRequest.getEmail());
//                return null;
//            }
//
//            User user = userOptional.get();
//
//            log.info("🔹 Attempting to authenticate with MySQL for user: {}", loginRequest.getEmail());
//
//            // Verify the password manually
//            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
//                log.warn("❌ Incorrect password for MySQL user: {}", loginRequest.getEmail());
//                return null; // Password mismatch, return null
//            }
//
//            log.info("✅ Authentication successful via MySQL for user: {}", loginRequest.getEmail());
//            return user;
//
//        } catch (Exception e) {
//            log.error("🚨 Unexpected error during MySQL authentication: {}", e.getMessage());
//        }
//
//        return null;
//    }
//
//
//    // Method to generate the response after successful authentication
//    private ResponseEntity<?> generateResponse(User user, HttpServletResponse response) {
//        // Build user details
//        UserDetailsImpl userDetails = UserDetailsImpl.build(user);
//        log.info("✅ User details fetched: {}", user.getFullName());
//
//        // Generate JWT token
//        ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
//        response.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());
//
//        // Create a separate cookie for the UID with only the numeric ID
//        ResponseCookie uidCookie = ResponseCookie.from("uid", String.valueOf(userDetails.getId()))
//                .path("/")
//                .maxAge(24 * 60 * 60) // 1 day
//                .httpOnly(true)
//                .build();
//        response.addHeader(HttpHeaders.SET_COOKIE, uidCookie.toString());
//
//
//        // Build AuthResponseDTO
//        AuthResponseDTO authResponse = AuthResponseDTO.builder()
//                .id(userDetails.getId())
//                .email(userDetails.getEmail())
//                .displayName(userDetails.getDisplayName())
//                .roles(userDetails.getAuthorities().stream()
//                        .map(GrantedAuthority::getAuthority)
//                        .collect(Collectors.toList()))
//                .token(jwtCookie.getValue())
//                .active(userDetails.isActive())
//                .build();
//
//        return ResponseEntity.ok(Map.of(
//                "message", "User authenticated successfully",
//                "data", authResponse
//        ));
//    }
}
