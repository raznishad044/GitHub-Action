package com.mct.dms.repositories;

import com.mct.dms.entities.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.AdminRegistration;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<AdminRegistration, Long> {


        Optional<AdminRegistration> findByEmail(String email);

    boolean existsByEmail(@NonNull @Email(message = "Email should be valid") @NotBlank(message = "Email cannot be empty") String email);
}

