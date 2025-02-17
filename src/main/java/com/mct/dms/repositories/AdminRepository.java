package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.AdminRegistration;

public interface AdminRepository extends JpaRepository<AdminRegistration, Long> {



}
