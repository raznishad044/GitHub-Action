package com.mct.dms.adminController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.AdminServices.RegistrationEmailService;
import com.mct.dms.AdminServices.UserDetailsImpl;
import com.mct.dms.dto.AdminRegistrationRequestDTO;
import com.mct.dms.dto.LoginRequestDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.payload.MessageResponse;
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

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody AdminRegistrationRequestDTO adminRegistrationRequestDTO) {
        try {
            // Check if email is already in use
            if (registrationEmailService.existsByEmail(adminRegistrationRequestDTO.getEmail())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
            }

            // Register the user
            AdminRegistration response = registrationEmailService.registerUser(adminRegistrationRequestDTO);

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

//    @PostMapping("/signin")
//    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequestDTO loginRequest) {
//        try {
//            // Authenticate using email and password
//            Authentication authentication = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(
//                            loginRequest.getEmail(),  // This should be the email
//                            loginRequest.getPassword()
//                    )
//            );
//
//            // Set the authentication in the security context
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//
//            // Generate the JWT token using the JWTUtils class
//            String jwt = jwtUtils.generateTokenFromUsername(loginRequest.getEmail());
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

        // Return success response
        return ResponseEntity.ok(new MessageResponse("User authenticated successfully"));
    } catch (BadCredentialsException e) {
        // Handle bad credentials (wrong email or password)
        boolean userExists = registrationEmailService.existsByEmail(loginRequest.getEmail());
        String errorMessage = userExists ? "Error: Incorrect password" : "Error: Email not found";
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse(errorMessage));
    } catch (Exception e) {
        // Handle unexpected errors
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MessageResponse("Error: An unexpected error occurred"));
    }
}







//    @PostMapping("/signin")
//    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequestDTO loginRequest) {
//        try {
//            // Retrieve the user by email
//            Optional<AdminRegistration> optionalUser = registrationEmailService.findByEmail(loginRequest.getEmail());
//
//            if (optionalUser.isPresent()) {
//                AdminRegistration user = optionalUser.get();
//
//                // Compare raw password with encoded password
//                if (!encoder.matches(loginRequest.getPassword(), user.getPassword())) {
//                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid password");
//                }
//
//                // If password matches, authenticate the user
//                Authentication authentication = authenticationManager.authenticate(
//                        new UsernamePasswordAuthenticationToken(user.getEmail(), loginRequest.getPassword())
//                );
//
//                // Set the authentication in the security context
//                SecurityContextHolder.getContext().setAuthentication(authentication);
//
//                // Get user details after successful authentication
//                UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//
//                // Generate JWT token as a cookie
//                ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
//
//                // Extract roles from user's granted authorities
//                List<String> roles = userDetails.getAuthorities().stream()
//                        .map(GrantedAuthority::getAuthority)
//                        .collect(Collectors.toList());
//
//                // Return JWT token and user details in the response
//                return ResponseEntity.ok()
//                        .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
//                        .body(new JwtResponse(
//                                userDetails.getId(),
//                                userDetails.getUsername(), // Here the email is used as username
//                                userDetails.getEmail(),
//                                roles)
//                        );
//            } else {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User does not exist");
//            }
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
//        }
//    }


    // User logout
    @PostMapping("/signout")
    public ResponseEntity<?> logoutUser() {
        // Clean the JWT token from the cookie
        ResponseCookie cleanCookie = jwtUtils.getCleanJwtCookie();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body(new MessageResponse("You've been signed out!"));
    }

//    @PostMapping("/signup")
//    public ResponseEntity<?> registerUser(@RequestBody AdminRegistration adminRegistration) {
//        try {
//            if (registrationEmailService.existsByEmail(adminRegistration.getEmail())) {
//                return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
//            }
//
//            AdminRegistration resp = registrationEmailService.registerUser(adminRegistration);
//            return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
//
//        } catch (IllegalArgumentException e) {
//            // Handle specific exceptions
//            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
//        } catch (Exception e) {
//            // Handle general exceptions
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(new MessageResponse("An error occurred during registration."));
//        }
//    }
//
//    @PostMapping("/signin")
//    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
//
//        Authentication authentication = authenticationManager
//                .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
//
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//
//        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//
//        ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
//
//        List<String> roles = userDetails.getAuthorities().stream()
//                .map(item -> item.getAuthority())
//                .collect(Collectors.toList());
//
//        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
//                .body(new JwtResponse(userDetails.getId(),
//                        userDetails.getUsername(),
//                        userDetails.getEmail(),
//                        roles));
//    }
//
//
//
//    @PostMapping("/signout")
//    public ResponseEntity<?> logoutUser() {
//        ResponseCookie cookie = jwtUtils.getCleanJwtCookie();
//        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
//                .body(new MessageResponse("You've been signed out!"));
//    }
}