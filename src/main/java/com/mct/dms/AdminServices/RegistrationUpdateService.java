package com.mct.dms.AdminServices;


import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.repositories.AdminRegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RegistrationUpdateService {


    @Autowired
    private AdminRegistrationRepository registrationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AdminRegistration updateRegisterUser(Long id, AdminRegistration updatedEntity) {
        Optional<AdminRegistration> optionalUser = registrationRepository.findById(id);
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

            return registrationRepository.save(existingUser);

        }
        return null;


    }

    // Get user by ID
    public AdminRegistration getUserById(Long id) {
        return registrationRepository.findById(id).orElse(null);
    }

    // Update password
    public void updatePassword(AdminRegistration user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        registrationRepository.save(user);


    }

}
