package com.mct.dms.AdminServices;


import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.pulsar.PulsarProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.AdminRepository;
import com.mct.dms.repositories.UserRepository;

@Service
public class RegistrationUpdateService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationUpdateService.class);

    


    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AdminRegistration updateRegisterUser(Long id, AdminRegistration updatedEntity) {
        Optional<AdminRegistration> optionalUser = adminRepository.findById(id);
        if (optionalUser.isPresent()) {
            AdminRegistration existingUser = optionalUser.get();
            if (updatedEntity.getFullName() != null) {
                existingUser.setFullName(updatedEntity.getFullName());
            }
            if (updatedEntity.getDisplayName() != null) {
                existingUser.setDisplayName(updatedEntity.getDisplayName());
            }
            if (updatedEntity.getEmail() != null) {
                existingUser.setEmail(updatedEntity.getEmail());
            }
            if (updatedEntity.getOrganizationName() != null) {
                existingUser.setOrganizationName(updatedEntity.getOrganizationName());
            }
            if (updatedEntity.getOrganizationDomain() != null) {
                existingUser.setOrganizationDomain(updatedEntity.getOrganizationDomain());
            }
            if (updatedEntity.getOrganizationSize() != 0) {
                existingUser.setOrganizationSize(updatedEntity.getOrganizationSize());
            }

            return adminRepository.save(existingUser);

        }
        return null;


    }

    // Get user by ID
    // public User getUserById(Long id) {
    //     return adminRepository.findById(id).orElse(null);
    // }

    // // Update password
    // public void updatePassword(User user, String newPassword) {
    //     user.setPassword(passwordEncoder.encode(newPassword));
    //     adminRepository.save(user);
    //    }

}
