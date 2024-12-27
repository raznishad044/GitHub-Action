package com.mct.dms.controller;


import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.AdminServices.RegistrationEmailService;
import com.mct.dms.dto.ApiResponse;
import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.dto.SetPasswordDTO;
import com.mct.dms.entities.User;
import com.mct.dms.services.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);


    private  final UserService userService;


    @Autowired
    private RegistrationEmailService emailService;

    /**
     * Invite multiple users
     */
     @PostMapping("/invite-multiple-users")
    public ResponseEntity<?> inviteMultipleUsers(@RequestBody List<InviteUserDTO> userInvitations) {
        try {
            List<InviteUserDTO> invitedUsers = userService.inviteUsers(userInvitations);
            return ResponseEntity.ok(invitedUsers);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "An unexpected error occurred: " + e.getMessage()));
        }
    }

    @PostMapping("/invite-with-department")
    public ResponseEntity<?> inviteMultipleUsersWithDepartment(@RequestBody List<InviteUserDTO> userInvitations) {
        try {
            List<InviteUserDTO> invitedUsers = userService.inviteUsersWithDepartment(userInvitations);
            return ResponseEntity.ok(invitedUsers);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "An unexpected error occurred: " + e.getMessage()));
        }
    }
    

    /**
     * Set password for user
     */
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

    /**
     * Get all users
     */
    @GetMapping("/all")
    public ResponseEntity<List<InviteUserDTO>> getAllUsers() {
        List<InviteUserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }


    @PostMapping("/find-by-ids")
    public ResponseEntity<List<User>> findUsersByIds(@RequestBody List<Long> ids) {
    List<User> users = userService.findUsersByIds(ids);
    return ResponseEntity.ok(users);
}





    // @PutMapping("/{id}")
    // public ResponseEntity<?> updateUserById(
    //         @PathVariable Long id,
    //         @RequestParam(required = false) String fullName,
    //         @RequestParam(required = false) String departmentName,
    //         @RequestParam(required = false) String email,
    //         @RequestParam(required = false) ERole role) {
    //     try {
    //         User updatedUser = userService.updateUserById(id, fullName, departmentName, email, role);
    //         return ResponseEntity.ok(updatedUser);
    //     } catch (IllegalArgumentException e) {
    //         log.error("Error updating user: {}", e.getMessage());
    //         return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    //     } catch (Exception e) {
    //         log.error("Unexpected error: {}", e.getMessage());
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "An unexpected error occurred."));
    //     }
    // }

     @PutMapping("/update")
    public ResponseEntity<User> updateUser(@RequestBody InviteUserDTO inviteUserDTO) {
        User updatedUser = userService.updateUserById(inviteUserDTO);
        return ResponseEntity.ok(updatedUser);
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



    @DeleteMapping("/{email}")
       public ResponseEntity<String> deleteUser(@PathVariable String email) {
    try {
        userService.deleteUser(email);
        return ResponseEntity.ok("User with email " + email + " successfully deleted.");
    } catch (IllegalArgumentException | IllegalStateException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    } catch (Exception e) {
        return ResponseEntity.status(500).body("An unexpected error occurred.");
    }
}


@GetMapping("/{email}")
public ResponseEntity<User> getByEmail(@PathVariable String email) {
    return userService.getByEmail(email)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
}

   

    }

