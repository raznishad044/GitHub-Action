package com.mct.dms.services.loggedInUserResolver;

import com.mct.dms.AdminServices.UserDetailsImpl;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UserResolverService {

    private final UserRepository userRepository;

    @Autowired
    public UserResolverService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User resolveLoggedInUser(String login) {
        return userRepository.findByAdUserPrincipalName(login)
                .or(() -> userRepository.findByEmailIgnoreCase(login))
                .orElseThrow(() -> {
                    throw new EntityNotFoundException("User not found for: " + login);
                });
    }

    // Optional shortcut to include fetching the username from security context
    public User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl userDetails) {
            return userDetails.getUser(); // ⬅️ No DB call
        }

        throw new EntityNotFoundException("No authenticated user found");
    }

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof UserDetailsImpl userDetails) {
                // Get email directly from your custom user details
                return userDetails.getEmail();
            }
        }

        throw new EntityNotFoundException("No authenticated user found");
    }


}