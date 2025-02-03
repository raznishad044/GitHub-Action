package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.User;

import java.util.Optional;

public interface DocumentEditUserRepo extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);


}
