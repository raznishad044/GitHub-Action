package com.mct.dms.controller;

import com.mct.dms.AdminServices.RegistrationEmailService;
import com.mct.dms.dto.ApiResponse;
import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.responseDto.InviteUserResponseDto;
import com.mct.dms.services.InviteUserService;
import com.mct.dms.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

   private final UserService userService;

    @Autowired
    private InviteUserService inviteUserService;

    @Autowired
    private RegistrationEmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/invite-with-department")
    public ResponseEntity<?> inviteMultipleUsersWithDepartment(@RequestBody List<InviteUserDTO> userInvitations) {
        try {
            InviteUserResponseDto invitedUsers = inviteUserService.inviteUsersWithDepartment(userInvitations);
            return ResponseEntity.ok(invitedUsers);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "An unexpected error occurred: " + e.getMessage()));
        }
    }

    @PostMapping("/set-password")
    public ResponseEntity<?> setPassword(@RequestBody SetPasswordDTO setPasswordDTO) {
        try {
            emailService.setPassword(setPasswordDTO);
            return ResponseEntity.ok(Map.of("message", "Password set successfully!"));
        } catch (IllegalArgumentException e) {
            log.error("Error setting password: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "An unexpected error occurred."));
        }
    }


    @GetMapping("/all")
    public ResponseEntity<List<InviteUserDTO>> getAllUsers() {
        try {
            List<InviteUserDTO> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("Error fetching all users: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/getAllWithoutPassword")
    public ResponseEntity<List<InviteUserDTO>> getAllUser() {
        try {
            List<InviteUserDTO> users = userService.getAllUsersWithoutSetPassword();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("Error fetching users without password: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/find-by-ids")
    public ResponseEntity<List<User>> findUsersByIds(@RequestBody List<Long> ids) {
        try {
            List<User> users = userService.findUsersByIds(ids);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("Error finding users by IDs: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<User> updateUser(@RequestBody InviteUserDTO inviteUserDTO) {
        try {
            User updatedUser = userService.updateUserById(inviteUserDTO);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            log.error("Error updating user: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/roles")
    public ResponseEntity<List<InviteUserDTO>> getUsersWithRoles() {
        try {
            // Fetch users based on the roles ADMIN, USER, and MANAGER
            List<InviteUserDTO> users = userService.getUsersWithRoles();

            // If no users found, return 404 Not Found
            if (users.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            // Return the list of users as a successful response
            return new ResponseEntity<>(users, HttpStatus.OK);
        } catch (Exception e) {
            // If there is an error, return 500 Internal Server Error
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//     @DeleteMapping("/{email}")
//        public ResponseEntity<String> deleteUser(@PathVariable String email) {
//     try {
//         userService.deleteUser(email);
//         return ResponseEntity.ok("User with email " + email + " successfully deleted.");
//     } catch (IllegalArgumentException | IllegalStateException e) {
//         return ResponseEntity.badRequest().body(e.getMessage());
//     } catch (Exception e) {
//         return ResponseEntity.status(500).body("An unexpected error occurred.");
//     }
// }
    @DeleteMapping("/{email}")
    public ResponseEntity<String> deleteUser(@PathVariable String email) {
        try {
            userService.deleteUser(email); // Call the service method
            log.info("User with email {} successfully deleted.", email);
            return ResponseEntity.ok("User with email " + email + " successfully deleted.");
        } catch (IllegalArgumentException e) {
            log.warn("Failed to delete user with email {}: {}", email, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while deleting user with email {}: {}", email, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while deleting user with email {}: {}", email, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @GetMapping("/{email}")
    public ResponseEntity<User> getByEmail(@PathVariable String email) {
        try {
            User user = userService.getByEmail(email);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            log.error("Error fetching user by email: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping("/deActivate/{email}")
    public ResponseEntity<User> activateUserByEmail(@PathVariable String email) {
        try {
            User updatedUser = userService.setActiveFalseByUserEmail(email);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PostMapping("/resend-token")
    public ResponseEntity<String> resendPasswordToken(@RequestParam String email) {
        try {
            userService.resendPasswordToken(email);
            return ResponseEntity.ok("Password reset token has been resent to the user.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
//
//    @PutMapping("/{id}/set-password-redirect")
//    public ResponseEntity<InviteUserDTO> setPasswordRedirect(@PathVariable Long id) {
//        InviteUserDTO response = userService.setPasswordRedirect(id);
//        return ResponseEntity.ok(response);
//    }

    @PutMapping("/activate")
    public ResponseEntity<?> activateUser(@RequestParam String email) {
        try {
            Optional<User> updatedUser = userService.setActiveTrueForRedirecting(email);
            return updatedUser
                    .map(user -> ResponseEntity.ok("User activated successfully: " + user.getEmail()))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found with email: " + email));
        } catch (Exception e) {
            log.error("Error activating user: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @GetMapping("/deactivated")
    public ResponseEntity<List<InviteUserDTO>> getDeactivatedUsers() {
        try {
            List<InviteUserDTO> deactivatedUsers = userService.getDeactivatedUsers();
            return ResponseEntity.ok(deactivatedUsers);
        } catch (Exception e) {
            log.error("Error fetching deactivated users: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping("/restore/{email}")
    public ResponseEntity<User> activateUserByEmails(@PathVariable String email) {
        try {
            User updatedUser = userService.setActiveTrueByUserEmail(email);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            log.warn("Error restoring user: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("Unexpected error restoring user: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
