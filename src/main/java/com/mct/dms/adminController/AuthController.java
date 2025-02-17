package com.mct.dms.adminController;

import java.util.List;
import java.util.Map;
import com.mct.dms.dto.AuthResponseDTO;
import com.mct.dms.entities.AdminRegistration;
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

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRequestDTO UserRequestDTO) {
        try {
            // Check if email is already in use
            if (registrationEmailService.existsByEmail(UserRequestDTO.getEmail())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
            }

            // Register the user
            User response = registrationEmailService.registerUser(UserRequestDTO);

            return ResponseEntity.ok(new MessageResponse("User registered successfully! Please check your email to set the password."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("An error occurred during registration: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("An unknown error occurred during registration."));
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

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            // Create the authentication response
            AuthResponseDTO authResponse =AuthResponseDTO.builder()
                    .id(userDetails.getId())
                    .uid(String.format("uid-%d", userDetails.getId())) // Add UID in format uid-{id}
                    .email(userDetails.getEmail())
                    .displayName(userDetails.getDisplayName())
                    .roles(roles)
                    .token(jwtCookie.getValue())
                    .active(userDetails.isActive())
                    .build();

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
            // Handle unexpected errors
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
