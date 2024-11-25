package com.mct.dms.repositories;

import com.mct.dms.entities.AdminRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AdminRegistrationRepository extends JpaRepository<AdminRegistration, Long> {


    Optional<AdminRegistration> findByEmail(String email);

    Optional<AdminRegistration> findByfullName(@Param("fullName") String fullName);


    Optional<AdminRegistration> findByToken(@Param("token") String token);


    boolean existsByEmail(String email);

}

